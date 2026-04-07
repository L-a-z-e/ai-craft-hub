package com.aicrafthub.market.adapter.outbound.search

import com.aicrafthub.common.domain.event.SkillIndexEvent
import org.opensearch.client.opensearch.OpenSearchClient
import org.opensearch.client.opensearch.core.DeleteRequest
import org.slf4j.LoggerFactory
import org.springframework.beans.factory.annotation.Value
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty
import org.springframework.jdbc.core.JdbcTemplate
import org.springframework.scheduling.annotation.Async
import org.springframework.stereotype.Component
import org.springframework.transaction.event.TransactionalEventListener
import java.util.UUID

/**
 * SkillIndexEvent 수신 → OpenSearch 인덱스 갱신.
 * @TransactionalEventListener로 커밋 후 비동기 실행.
 */
@Component
@ConditionalOnProperty(name = ["app.opensearch.enabled"], havingValue = "true")
class OpenSearchIndexListener(
    private val client: OpenSearchClient,
    private val jdbcTemplate: JdbcTemplate,
    @Value("\${app.opensearch.index-prefix}") private val indexPrefix: String,
) {
    private val log = LoggerFactory.getLogger(javaClass)
    private val indexName: String get() = "$indexPrefix-skills"

    @Async
    @TransactionalEventListener
    fun handle(event: SkillIndexEvent) {
        try {
            when (event.action) {
                SkillIndexEvent.Action.INDEX -> indexSkill(event.skillId)
                SkillIndexEvent.Action.DELETE -> deleteSkill(event.skillId)
            }
        } catch (ex: Exception) {
            log.error(
                "action=openSearchIndexFailed, skillId={}, action={}, error={}",
                event.skillId,
                event.action,
                ex.message,
            )
        }
    }

    private fun indexSkill(skillId: UUID) {
        val doc = fetchSkillDocument(skillId) ?: return
        client.index { req ->
            req
                .index(indexName)
                .id(skillId.toString())
                .document(doc)
        }
        log.info("action=openSearchIndexed, skillId={}", skillId)
    }

    private fun deleteSkill(skillId: UUID) {
        client.delete(
            DeleteRequest
                .Builder()
                .index(indexName)
                .id(skillId.toString())
                .build(),
        )
        log.info("action=openSearchDeleted, skillId={}", skillId)
    }

    private fun fetchSkillDocument(skillId: UUID): Map<String, Any?>? {
        val sql =
            """
            SELECT s.id, s.title, s.description, s.author_id, u.nickname AS author_nickname,
                   s.category_id, c.name AS category_name, s.version, s.license,
                   s.avg_rating, s.review_count, s.download_count, s.price,
                   s.thumbnail_url, s.status, s.created_at, s.updated_at,
                   ARRAY_AGG(DISTINCT st.tag) FILTER (WHERE st.tag IS NOT NULL) AS tags
            FROM skills s
            LEFT JOIN users u ON u.id = s.author_id
            LEFT JOIN categories c ON c.id = s.category_id
            LEFT JOIN skill_tags st ON st.skill_id = s.id
            WHERE s.id = ?
            GROUP BY s.id, u.nickname, c.name
            """.trimIndent()

        return jdbcTemplate
            .query(sql, { rs, _ ->
                val tagsArray = rs.getArray("tags")

                @Suppress("UNCHECKED_CAST")
                val tags = (tagsArray?.array as? Array<String>)?.toList() ?: emptyList()

                mapOf<String, Any?>(
                    "id" to rs.getObject("id", UUID::class.java).toString(),
                    "title" to rs.getString("title"),
                    "description" to rs.getString("description"),
                    "authorId" to rs.getObject("author_id", UUID::class.java).toString(),
                    "authorNickname" to rs.getString("author_nickname"),
                    "categoryId" to rs.getObject("category_id", UUID::class.java)?.toString(),
                    "categoryName" to rs.getString("category_name"),
                    "tags" to tags,
                    "version" to rs.getString("version"),
                    "license" to rs.getString("license"),
                    "avgRating" to rs.getDouble("avg_rating"),
                    "reviewCount" to rs.getInt("review_count"),
                    "downloadCount" to rs.getInt("download_count"),
                    "price" to rs.getBigDecimal("price"),
                    "thumbnailUrl" to rs.getString("thumbnail_url"),
                    "status" to rs.getString("status"),
                    "createdAt" to rs.getTimestamp("created_at").toInstant().toEpochMilli(),
                    "updatedAt" to rs.getTimestamp("updated_at").toInstant().toEpochMilli(),
                )
            }, skillId)
            .firstOrNull()
    }
}
