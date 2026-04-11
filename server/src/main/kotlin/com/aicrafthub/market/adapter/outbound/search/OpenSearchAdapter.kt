package com.aicrafthub.market.adapter.outbound.search

import com.aicrafthub.market.application.port.outbound.search.AutocompleteSuggestion
import com.aicrafthub.market.application.port.outbound.search.MarketSkillDetail
import com.aicrafthub.market.application.port.outbound.search.SearchPort
import com.aicrafthub.market.application.port.outbound.search.SearchResult
import com.aicrafthub.market.domain.model.search.MarketSkillSummary
import com.aicrafthub.market.domain.model.search.SearchCriteria
import com.aicrafthub.market.domain.model.search.SortOption
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker
import org.opensearch.client.opensearch.OpenSearchClient
import org.opensearch.client.opensearch._types.FieldValue
import org.opensearch.client.opensearch._types.SortOrder
import org.opensearch.client.opensearch._types.query_dsl.BoolQuery
import org.opensearch.client.opensearch._types.query_dsl.FunctionBoostMode
import org.opensearch.client.opensearch._types.query_dsl.FunctionScoreMode
import org.opensearch.client.opensearch._types.query_dsl.FunctionScoreQuery
import org.opensearch.client.opensearch._types.query_dsl.MatchQuery
import org.opensearch.client.opensearch._types.query_dsl.Query
import org.opensearch.client.opensearch._types.query_dsl.TermQuery
import org.opensearch.client.opensearch.core.SearchRequest
import org.slf4j.LoggerFactory
import org.springframework.beans.factory.annotation.Value
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty
import org.springframework.context.annotation.Primary
import org.springframework.stereotype.Repository
import java.time.Instant
import java.util.UUID

/**
 * OpenSearch 기반 마켓 검색 어댑터.
 * nori 한국어 분석기 + edge_ngram 자동완성 + function_score 랭킹.
 * CircuitBreaker 장애 시 PgSearchAdapter로 fallback.
 */
@Repository
@Primary
@ConditionalOnProperty(name = ["app.opensearch.enabled"], havingValue = "true")
class OpenSearchAdapter(
    private val client: OpenSearchClient,
    private val pgSearchAdapter: PgSearchAdapter,
    @Value("\${app.opensearch.index-prefix}") private val indexPrefix: String,
) : SearchPort {
    private val log = LoggerFactory.getLogger(javaClass)
    private val indexName: String get() = "$indexPrefix-skills"

    @CircuitBreaker(name = "openSearch", fallbackMethod = "fallbackSearch")
    override fun search(criteria: SearchCriteria): SearchResult {
        val boolBuilder = BoolQuery.Builder()
        boolBuilder.must(
            Query
                .Builder()
                .term(
                    TermQuery
                        .Builder()
                        .field("status")
                        .value(FieldValue.of("PUBLISHED"))
                        .build(),
                ).build(),
        )

        if (!criteria.query.isNullOrBlank()) {
            boolBuilder.must(buildTextQuery(criteria.query))
        }
        if (criteria.categoryId != null) {
            boolBuilder.filter(
                Query
                    .Builder()
                    .term(
                        TermQuery
                            .Builder()
                            .field(
                                "categoryId",
                            ).value(FieldValue.of(criteria.categoryId.toString()))
                            .build(),
                    ).build(),
            )
        }
        if (!criteria.license.isNullOrBlank()) {
            boolBuilder.filter(
                Query
                    .Builder()
                    .term(
                        TermQuery
                            .Builder()
                            .field("license")
                            .value(FieldValue.of(criteria.license))
                            .build(),
                    ).build(),
            )
        }
        if (criteria.tags.isNotEmpty()) {
            val tagValues = criteria.tags.map { FieldValue.of(it) }
            for (tagValue in tagValues) {
                boolBuilder.filter(
                    Query
                        .Builder()
                        .term(
                            TermQuery
                                .Builder()
                                .field("tags")
                                .value(tagValue)
                                .build(),
                        ).build(),
                )
            }
        }

        val boolQuery = boolBuilder.build()

        val searchRequestBuilder =
            SearchRequest
                .Builder()
                .index(indexName)
                .from(criteria.page * criteria.size)
                .size(criteria.size)
                .trackTotalHits { it.enabled(true) }

        if (!criteria.query.isNullOrBlank()) {
            val fsQuery =
                FunctionScoreQuery
                    .Builder()
                    .query(Query.Builder().bool(boolQuery).build())
                    .scoreMode(FunctionScoreMode.Sum)
                    .boostMode(FunctionBoostMode.Multiply)
                    .build()
            searchRequestBuilder.query(
                Query.Builder().functionScore(fsQuery).build(),
            )
        } else {
            searchRequestBuilder.query(Query.Builder().bool(boolQuery).build())
        }

        applySorting(searchRequestBuilder, criteria.sort)

        val response = client.search(searchRequestBuilder.build(), Map::class.java)
        val totalHits = response.hits().total()?.value() ?: 0L
        val totalPages = if (criteria.size > 0) ((totalHits + criteria.size - 1) / criteria.size).toInt() else 0

        val items =
            response.hits().hits().mapNotNull { hit ->
                @Suppress("UNCHECKED_CAST")
                val source = hit.source() as? Map<String, Any?> ?: return@mapNotNull null
                mapToSummary(source)
            }

        return SearchResult(items = items, totalElements = totalHits, totalPages = totalPages)
    }

    /** 상세 조회는 JOIN이 필요하므로 PostgreSQL에 위임 */
    @CircuitBreaker(name = "openSearch", fallbackMethod = "fallbackFindPublishedById")
    override fun findPublishedById(skillId: UUID): MarketSkillDetail? = pgSearchAdapter.findPublishedById(skillId)

    @CircuitBreaker(name = "openSearch", fallbackMethod = "fallbackAutocomplete")
    override fun autocomplete(
        query: String,
        limit: Int,
    ): List<AutocompleteSuggestion> {
        if (query.isBlank()) return emptyList()

        val request =
            SearchRequest
                .Builder()
                .index(indexName)
                .size(limit)
                .query(
                    Query
                        .Builder()
                        .bool(
                            BoolQuery
                                .Builder()
                                .must(
                                    Query
                                        .Builder()
                                        .term(
                                            TermQuery
                                                .Builder()
                                                .field("status")
                                                .value(FieldValue.of("PUBLISHED"))
                                                .build(),
                                        ).build(),
                                ).must(
                                    Query
                                        .Builder()
                                        .match(
                                            MatchQuery
                                                .Builder()
                                                .field("title.autocomplete")
                                                .query(FieldValue.of(query))
                                                .build(),
                                        ).build(),
                                ).build(),
                        ).build(),
                ).source { s -> s.filter { f -> f.includes("id", "title") } }
                .build()

        val response = client.search(request, Map::class.java)
        return response.hits().hits().mapNotNull { hit ->
            @Suppress("UNCHECKED_CAST")
            val source = hit.source() as? Map<String, Any?> ?: return@mapNotNull null
            AutocompleteSuggestion(
                title = source["title"]?.toString() ?: return@mapNotNull null,
                skillId = UUID.fromString(source["id"]?.toString() ?: return@mapNotNull null),
            )
        }
    }

    // --- Fallback methods ---

    @Suppress("unused")
    private fun fallbackSearch(
        criteria: SearchCriteria,
        ex: Throwable,
    ): SearchResult {
        log.warn("action=openSearchFallback, method=search, error={}", ex.message)
        return pgSearchAdapter.search(criteria)
    }

    @Suppress("unused")
    private fun fallbackFindPublishedById(
        skillId: UUID,
        ex: Throwable,
    ): MarketSkillDetail? {
        log.warn("action=openSearchFallback, method=findPublishedById, error={}", ex.message)
        return pgSearchAdapter.findPublishedById(skillId)
    }

    @Suppress("unused")
    private fun fallbackAutocomplete(
        query: String,
        limit: Int,
        ex: Throwable,
    ): List<AutocompleteSuggestion> {
        log.warn("action=openSearchFallback, method=autocomplete, error={}", ex.message)
        return pgSearchAdapter.autocomplete(query, limit)
    }

    // --- Private helpers ---

    private fun buildTextQuery(query: String): Query {
        val shouldBuilder = BoolQuery.Builder()
        shouldBuilder.should(
            Query
                .Builder()
                .match(
                    MatchQuery
                        .Builder()
                        .field("title")
                        .query(FieldValue.of(query))
                        .boost(3.0f)
                        .build(),
                ).build(),
        )
        shouldBuilder.should(
            Query
                .Builder()
                .match(
                    MatchQuery
                        .Builder()
                        .field("title.autocomplete")
                        .query(FieldValue.of(query))
                        .boost(1.5f)
                        .build(),
                ).build(),
        )
        shouldBuilder.should(
            Query
                .Builder()
                .match(
                    MatchQuery
                        .Builder()
                        .field("description")
                        .query(FieldValue.of(query))
                        .boost(1.0f)
                        .build(),
                ).build(),
        )
        shouldBuilder.minimumShouldMatch("1")
        return Query.Builder().bool(shouldBuilder.build()).build()
    }

    private fun applySorting(
        builder: SearchRequest.Builder,
        sort: SortOption,
    ) {
        when (sort) {
            SortOption.NEWEST -> builder.sort { s -> s.field { f -> f.field("createdAt").order(SortOrder.Desc) } }
            SortOption.POPULAR -> {
                builder.sort { s -> s.field { f -> f.field("downloadCount").order(SortOrder.Desc) } }
                builder.sort { s -> s.field { f -> f.field("createdAt").order(SortOrder.Desc) } }
            }
            SortOption.TOP_RATED -> {
                builder.sort { s -> s.field { f -> f.field("avgRating").order(SortOrder.Desc) } }
                builder.sort { s -> s.field { f -> f.field("reviewCount").order(SortOrder.Desc) } }
                builder.sort { s -> s.field { f -> f.field("createdAt").order(SortOrder.Desc) } }
            }
        }
    }

    @Suppress("UNCHECKED_CAST")
    private fun mapToSummary(source: Map<String, Any?>): MarketSkillSummary {
        val tags = (source["tags"] as? List<*>)?.mapNotNull { it?.toString() } ?: emptyList()
        return MarketSkillSummary(
            id = UUID.fromString(source["id"].toString()),
            title = source["title"]?.toString() ?: "",
            description = source["description"]?.toString() ?: "",
            authorId = UUID.fromString(source["authorId"].toString()),
            authorNickname = source["authorNickname"]?.toString(),
            categoryId = source["categoryId"]?.toString()?.let { runCatching { UUID.fromString(it) }.getOrNull() },
            categoryName = source["categoryName"]?.toString(),
            tags = tags,
            version = source["version"]?.toString() ?: "0.0.0",
            license = source["license"]?.toString() ?: "FREE_OPEN",
            avgRating = (source["avgRating"] as? Number)?.toDouble() ?: 0.0,
            reviewCount = (source["reviewCount"] as? Number)?.toInt() ?: 0,
            downloadCount = (source["downloadCount"] as? Number)?.toInt() ?: 0,
            thumbnailUrl = source["thumbnailUrl"]?.toString(),
            createdAt = parseInstant(source["createdAt"]),
        )
    }

    private fun parseInstant(value: Any?): Instant =
        when (value) {
            is Number -> Instant.ofEpochMilli(value.toLong())
            is String -> runCatching { Instant.parse(value) }.getOrDefault(Instant.now())
            else -> Instant.now()
        }
}
