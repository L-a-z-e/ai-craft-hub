package com.aicrafthub.market.adapter.outbound.search

import org.opensearch.client.opensearch.OpenSearchClient
import org.opensearch.client.opensearch.core.BulkRequest
import org.opensearch.client.opensearch.core.bulk.BulkOperation
import org.opensearch.client.opensearch.core.bulk.IndexOperation
import org.slf4j.LoggerFactory
import org.springframework.beans.factory.annotation.Value
import org.springframework.boot.ApplicationArguments
import org.springframework.boot.ApplicationRunner
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty
import org.springframework.core.annotation.Order
import org.springframework.jdbc.core.JdbcTemplate
import org.springframework.stereotype.Component
import java.util.UUID

/**
 * 앱 시작 시 PUBLISHED 스킬을 OpenSearch에 bulk 인덱싱.
 * OpenSearchIndexInitializer(Order 기본) 이후 실행.
 */
@Component
@Order(10)
@ConditionalOnProperty(name = ["app.opensearch.enabled"], havingValue = "true")
class OpenSearchReindexService(
    private val client: OpenSearchClient,
    private val jdbcTemplate: JdbcTemplate,
    @Value("\${app.opensearch.index-prefix}") private val indexPrefix: String,
) : ApplicationRunner {
    private val log = LoggerFactory.getLogger(javaClass)
    private val indexName: String get() = "$indexPrefix-skills"

    override fun run(args: ApplicationArguments) {
        val docCount = client.count { it.index(indexName) }.count()
        if (docCount > 0) {
            log.info("action=openSearchReindex, skipped=true, existingDocs={}", docCount)
            return
        }

        val docs = fetchAllPublishedSkills()
        if (docs.isEmpty()) {
            log.info("action=openSearchReindex, count=0, message=no published skills")
            return
        }

        val operations =
            docs.map { doc ->
                BulkOperation
                    .Builder()
                    .index(
                        IndexOperation
                            .Builder<Map<String, Any?>>()
                            .index(indexName)
                            .id(doc["id"].toString())
                            .document(doc)
                            .build(),
                    ).build()
            }

        val batchSize = 100
        var indexed = 0
        operations.chunked(batchSize).forEach { batch ->
            val request =
                BulkRequest
                    .Builder()
                    .operations(batch)
                    .build()
            val response = client.bulk(request)
            if (response.errors()) {
                val errorItems = response.items().filter { it.error() != null }
                log.warn("action=openSearchReindexBatchError, errors={}", errorItems.size)
            }
            indexed += batch.size
        }

        log.info("action=openSearchReindex, count={}", indexed)
    }

    @Suppress("UNCHECKED_CAST")
    private fun fetchAllPublishedSkills(): List<Map<String, Any?>> {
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
            WHERE s.status = 'PUBLISHED'
            GROUP BY s.id, u.nickname, c.name
            """.trimIndent()

        return jdbcTemplate.query(sql) { rs, _ ->
            val tagsArray = rs.getArray("tags")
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
        }
    }
}
