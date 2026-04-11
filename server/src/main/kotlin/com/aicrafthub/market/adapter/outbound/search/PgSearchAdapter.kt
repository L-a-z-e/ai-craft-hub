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
import tools.jackson.databind.json.JsonMapper
import java.sql.ResultSet
import java.util.UUID

/**
 * PostgreSQL pg_trgm + ILIKE 기반 마켓 검색 어댑터.
 * Phase 2에서 OpenSearch 어댑터로 교체 가능.
 */
@Repository
class PgSearchAdapter(
    private val jdbcTemplate: JdbcTemplate,
) : SearchPort {
    companion object {
        private val jsonMapper: JsonMapper = JsonMapper.builder().build()
    }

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
            SELECT s.id, s.title, s.description, s.author_id, u.nickname AS author_nickname,
                   s.category_id, c.name AS category_name, s.version, s.license,
                   s.avg_rating, s.review_count, s.download_count, s.thumbnail_url, s.created_at,
                   ARRAY_AGG(DISTINCT st.tag) FILTER (WHERE st.tag IS NOT NULL) AS tags
            FROM skills s
            LEFT JOIN users u ON u.id = s.author_id
            LEFT JOIN categories c ON c.id = s.category_id
            LEFT JOIN skill_tags st ON st.skill_id = s.id
            $whereSql
            GROUP BY s.id, u.nickname, c.name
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
            SELECT s.id, s.title, s.description, s.author_id, u.nickname AS author_nickname,
                   s.category_id, c.name AS category_name, s.version, s.license, s.skill_md,
                   s.quality_score,
                   s.avg_rating, s.review_count, s.download_count, s.thumbnail_url,
                   s.created_at, s.updated_at,
                   ARRAY_AGG(DISTINCT st.tag) FILTER (WHERE st.tag IS NOT NULL) AS tags
            FROM skills s
            LEFT JOIN users u ON u.id = s.author_id
            LEFT JOIN categories c ON c.id = s.category_id
            LEFT JOIN skill_tags st ON st.skill_id = s.id
            WHERE s.id = ? AND s.status = 'PUBLISHED'
            GROUP BY s.id, u.nickname, c.name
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
            SELECT s.id, s.title
            FROM skills s
            WHERE s.status = 'PUBLISHED' AND s.title ILIKE ?$escapeSuffix
            ORDER BY s.download_count DESC, s.created_at DESC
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
            conditions.add("s.category_id = ?")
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
            SortOption.POPULAR -> "ORDER BY s.download_count DESC, s.created_at DESC"
            SortOption.TOP_RATED -> "ORDER BY s.avg_rating DESC, s.review_count DESC, s.created_at DESC"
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
            qualityScore = parseQualityScore(rs.getString("quality_score")),
            avgRating = rs.getDouble("avg_rating"),
            reviewCount = rs.getInt("review_count"),
            downloadCount = rs.getInt("download_count"),
            thumbnailUrl = rs.getString("thumbnail_url"),
            createdAt = rs.getTimestamp("created_at").toInstant(),
            updatedAt = rs.getTimestamp("updated_at").toInstant(),
        )

    private fun parseQualityScore(json: String?): QualityScoreData? {
        if (json == null) return null
        return try {
            val typeRef = object : tools.jackson.core.type.TypeReference<Map<String, Any>>() {}
            val map: Map<String, Any> = jsonMapper.readValue(json, typeRef)
            val score = (map["score"] as? Number)?.toDouble() ?: 0.0
            val breakdownRaw = (map["breakdown"] as? Map<*, *>) ?: emptyMap<String, Any>()
            val breakdown =
                breakdownRaw.entries.associate { (k, v) ->
                    k.toString() to ((v as? Number)?.toDouble() ?: 0.0)
                }
            QualityScoreData(score = score, breakdown = breakdown)
        } catch (_: Exception) {
            null
        }
    }
}
