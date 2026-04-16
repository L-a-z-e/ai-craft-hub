package com.aicrafthub.market.adapter.outbound.search

import com.aicrafthub.market.application.port.outbound.search.AutocompleteSuggestion
import com.aicrafthub.market.application.port.outbound.search.MarketSkillDetail
import com.aicrafthub.market.application.port.outbound.search.QualityScoreData
import com.aicrafthub.market.application.port.outbound.search.SearchPort
import com.aicrafthub.market.application.port.outbound.search.SearchResult
import com.aicrafthub.market.domain.model.search.MarketSkillSummary
import com.aicrafthub.market.domain.model.search.SearchCriteria
import com.aicrafthub.market.domain.model.search.SortOption
import org.springframework.jdbc.core.JdbcTemplate
import org.springframework.stereotype.Repository
import java.sql.ResultSet
import java.util.UUID

/**
 * PostgreSQL pg_trgm + ILIKE 기반 마켓 검색 어댑터.
 * V35 이후 skills.id = BIGINT, skills.public_id = UUID 구조 적용.
 * V38 이후 users.nickname = user_profiles.nickname.
 * V39 이후 avg_rating/review_count/download_count = skill_stats 테이블 참조.
 * Phase 2에서 OpenSearch 어댑터로 교체 가능.
 */
@Repository
class PgSearchAdapter(
    private val jdbcTemplate: JdbcTemplate,
) : SearchPort {
    override fun search(criteria: SearchCriteria): SearchResult {
        val (whereSql, whereParams) = buildWhereClause(criteria)
        val (havingSql, havingParams) = buildHavingClause(criteria)
        val orderBy = buildOrderByClause(criteria.sort)
        val baseParams = whereParams + havingParams

        val countSql =
            """
            SELECT COUNT(*) FROM (
                SELECT s.id
                FROM skills s
                LEFT JOIN skill_tags st ON st.skill_id = s.id
                $whereSql
                GROUP BY s.id
                $havingSql
            ) sub
            """.trimIndent()
        val totalElements = jdbcTemplate.queryForObject(countSql, Long::class.java, *baseParams.toTypedArray()) ?: 0L

        val totalPages = if (criteria.size > 0) ((totalElements + criteria.size - 1) / criteria.size).toInt() else 0
        if (totalElements == 0L) {
            return SearchResult(items = emptyList(), totalElements = 0, totalPages = 0)
        }

        val dataSql =
            """
            SELECT s.public_id AS id, s.title, s.description,
                   u.public_id AS author_id, up.nickname AS author_nickname,
                   c.public_id AS category_id, c.name AS category_name,
                   s.version, s.license,
                   COALESCE(ss.avg_rating, 0.0) AS avg_rating,
                   COALESCE(ss.review_count, 0) AS review_count,
                   COALESCE(ss.download_count, 0) AS download_count,
                   s.thumbnail_url, s.created_at,
                   ARRAY_AGG(DISTINCT st.tag) FILTER (WHERE st.tag IS NOT NULL) AS tags
            FROM skills s
            LEFT JOIN users u ON u.id = s.author_id
            LEFT JOIN user_profiles up ON up.user_id = s.author_id
            LEFT JOIN categories c ON c.id = s.category_id
            LEFT JOIN skill_tags st ON st.skill_id = s.id
            LEFT JOIN skill_stats ss ON ss.skill_id = s.id
            $whereSql
            GROUP BY s.id, s.public_id, u.public_id, up.nickname, c.public_id, c.name,
                     ss.avg_rating, ss.review_count, ss.download_count
            $havingSql
            $orderBy
            LIMIT ? OFFSET ?
            """.trimIndent()
        val dataParams = baseParams + listOf(criteria.size, criteria.page * criteria.size)

        val items = jdbcTemplate.query(dataSql, { rs, _ -> mapToSummary(rs) }, *dataParams.toTypedArray())
        return SearchResult(items = items, totalElements = totalElements, totalPages = totalPages)
    }

    override fun findPublishedById(skillId: UUID): MarketSkillDetail? {
        val sql =
            """
            SELECT s.public_id AS id, s.title, s.description,
                   u.public_id AS author_id, up.nickname AS author_nickname,
                   c.public_id AS category_id, c.name AS category_name,
                   s.version, s.license, s.skill_md,
                   sqc.overall_score AS quality_score_value,
                   sqc.completeness, sqc.structure, sqc.clarity,
                   COALESCE(ss.avg_rating, 0.0) AS avg_rating,
                   COALESCE(ss.review_count, 0) AS review_count,
                   COALESCE(ss.download_count, 0) AS download_count,
                   s.thumbnail_url,
                   s.created_at, s.updated_at,
                   ARRAY_AGG(DISTINCT st.tag) FILTER (WHERE st.tag IS NOT NULL) AS tags
            FROM skills s
            LEFT JOIN users u ON u.id = s.author_id
            LEFT JOIN user_profiles up ON up.user_id = s.author_id
            LEFT JOIN categories c ON c.id = s.category_id
            LEFT JOIN skill_tags st ON st.skill_id = s.id
            LEFT JOIN skill_stats ss ON ss.skill_id = s.id
            LEFT JOIN skill_quality_scores sqc ON sqc.skill_id = s.id
            WHERE s.public_id = ? AND s.status = 'PUBLISHED'
            GROUP BY s.id, s.public_id, u.public_id, up.nickname, c.public_id, c.name,
                     ss.avg_rating, ss.review_count, ss.download_count,
                     sqc.overall_score, sqc.completeness, sqc.structure, sqc.clarity
            """.trimIndent()
        return jdbcTemplate.query(sql, { rs, _ -> mapToDetail(rs) }, skillId).firstOrNull()
    }

    override fun autocomplete(
        query: String,
        limit: Int,
    ): List<AutocompleteSuggestion> {
        if (query.isBlank()) return emptyList()

        val (pattern, needsEscape) = escapeLikePattern(query)
        val escapeSuffix = if (needsEscape) " ESCAPE '\\'" else ""
        val sql =
            """
            SELECT s.public_id AS id, s.title
            FROM skills s
            LEFT JOIN skill_stats ss ON ss.skill_id = s.id
            WHERE s.status = 'PUBLISHED' AND s.title ILIKE ?$escapeSuffix
            ORDER BY COALESCE(ss.download_count, 0) DESC, s.created_at DESC
            LIMIT ?
            """.trimIndent()
        return jdbcTemplate.query(sql, { rs, _ ->
            AutocompleteSuggestion(
                title = rs.getString("title"),
                skillId = rs.getObject("id", UUID::class.java),
            )
        }, pattern, limit)
    }

    // --- SQL 빌더: 각각 (sql, params) 쌍을 반환. 사이드 이펙트 없음 ---

    private fun buildWhereClause(criteria: SearchCriteria): Pair<String, List<Any>> {
        val conditions = mutableListOf("s.status = 'PUBLISHED'")
        val params = mutableListOf<Any>()

        if (!criteria.query.isNullOrBlank()) {
            val (pattern, needsEscape) = escapeLikePattern(criteria.query)
            val escapeSuffix = if (needsEscape) " ESCAPE '\\'" else ""
            conditions.add("(s.title ILIKE ?$escapeSuffix OR s.description ILIKE ?$escapeSuffix)")
            params.add(pattern)
            params.add(pattern)
        }
        if (criteria.categoryId != null) {
            conditions.add("c.public_id = ?")
            params.add(criteria.categoryId)
        }
        if (!criteria.license.isNullOrBlank()) {
            conditions.add("s.license = ?")
            params.add(criteria.license)
        }
        return "WHERE " + conditions.joinToString(" AND ") to params
    }

    private fun buildHavingClause(criteria: SearchCriteria): Pair<String, List<Any>> {
        if (criteria.tags.isEmpty()) return "" to emptyList()
        val placeholders = criteria.tags.joinToString(", ") { "?" }
        val sql =
            "HAVING ARRAY_AGG(DISTINCT st.tag) FILTER (WHERE st.tag IS NOT NULL) " +
                "@> ARRAY[$placeholders]::VARCHAR[]"
        return sql to criteria.tags
    }

    private fun buildOrderByClause(sort: SortOption): String =
        when (sort) {
            SortOption.NEWEST -> "ORDER BY s.created_at DESC"
            SortOption.POPULAR -> "ORDER BY COALESCE(ss.download_count, 0) DESC, s.created_at DESC"
            SortOption.TOP_RATED ->
                "ORDER BY COALESCE(ss.avg_rating, 0.0) DESC, COALESCE(ss.review_count, 0) DESC, s.created_at DESC"
        }

    /**
     * ILIKE 메타문자(%, _, \) 이스케이프.
     * 메타문자가 없으면 ESCAPE 절 불필요 → GIN 인덱스 활용 보장.
     * @return (이스케이프된 패턴, ESCAPE 절 필요 여부)
     */
    private fun escapeLikePattern(query: String): Pair<String, Boolean> {
        val hasMetaChars = query.any { it == '%' || it == '_' || it == '\\' }
        if (!hasMetaChars) {
            return "%$query%" to false
        }
        val escaped =
            query
                .replace("\\", "\\\\")
                .replace("%", "\\%")
                .replace("_", "\\_")
        return "%$escaped%" to true
    }

    // --- ResultSet 매퍼 ---

    private fun parseTagsArray(rs: ResultSet): List<String> {
        val tagsArray = rs.getArray("tags") ?: return emptyList()
        @Suppress("UNCHECKED_CAST")
        return (tagsArray.array as? Array<String>)?.toList() ?: emptyList()
    }

    @Suppress("kotlin:S6518")
    private fun mapToSummary(rs: ResultSet): MarketSkillSummary =
        MarketSkillSummary(
            id = rs.getObject("id", UUID::class.java),
            title = rs.getString("title"),
            description = rs.getString("description"),
            authorId = rs.getObject("author_id", UUID::class.java),
            authorNickname = rs.getString("author_nickname"),
            categoryId = rs.getObject("category_id", UUID::class.java),
            categoryName = rs.getString("category_name"),
            tags = parseTagsArray(rs),
            version = rs.getString("version"),
            license = rs.getString("license"),
            avgRating = rs.getDouble("avg_rating"),
            reviewCount = rs.getInt("review_count"),
            downloadCount = rs.getInt("download_count"),
            thumbnailUrl = rs.getString("thumbnail_url"),
            createdAt = rs.getTimestamp("created_at").toInstant(),
        )

    @Suppress("kotlin:S6518")
    private fun mapToDetail(rs: ResultSet): MarketSkillDetail =
        MarketSkillDetail(
            id = rs.getObject("id", UUID::class.java),
            title = rs.getString("title"),
            description = rs.getString("description"),
            authorId = rs.getObject("author_id", UUID::class.java),
            authorNickname = rs.getString("author_nickname"),
            categoryId = rs.getObject("category_id", UUID::class.java),
            categoryName = rs.getString("category_name"),
            tags = parseTagsArray(rs),
            version = rs.getString("version"),
            license = rs.getString("license"),
            skillMd = rs.getString("skill_md"),
            qualityScore = parseQualityScoreFromColumns(rs),
            avgRating = rs.getDouble("avg_rating"),
            reviewCount = rs.getInt("review_count"),
            downloadCount = rs.getInt("download_count"),
            thumbnailUrl = rs.getString("thumbnail_url"),
            createdAt = rs.getTimestamp("created_at").toInstant(),
            updatedAt = rs.getTimestamp("updated_at").toInstant(),
        )

    /** V39 분리 이후: skill_quality_scores 정규 컬럼에서 QualityScoreData 조립 */
    private fun parseQualityScoreFromColumns(rs: ResultSet): QualityScoreData? {
        val overallScore = rs.getObject("quality_score_value") as? Number ?: return null
        val breakdown =
            buildMap {
                rs.getObject("completeness")?.let { put("completeness", (it as Number).toDouble()) }
                rs.getObject("structure")?.let { put("structure", (it as Number).toDouble()) }
                rs.getObject("clarity")?.let { put("clarity", (it as Number).toDouble()) }
            }
        return QualityScoreData(score = overallScore.toDouble(), breakdown = breakdown)
    }
}
