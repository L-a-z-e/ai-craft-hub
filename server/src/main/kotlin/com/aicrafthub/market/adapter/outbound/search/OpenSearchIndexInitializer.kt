package com.aicrafthub.market.adapter.outbound.search

import org.apache.http.entity.ContentType
import org.apache.http.entity.StringEntity
import org.opensearch.client.Request
import org.opensearch.client.RestClient
import org.opensearch.client.opensearch.OpenSearchClient
import org.slf4j.LoggerFactory
import org.springframework.beans.factory.annotation.Value
import org.springframework.boot.ApplicationArguments
import org.springframework.boot.ApplicationRunner
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty
import org.springframework.stereotype.Component

/**
 * OpenSearch 인덱스 초기화.
 * 앱 시작 시 인덱스가 없으면 nori 분석기 + edge_ngram 자동완성 매핑으로 생성한다.
 */
@Component
@ConditionalOnProperty(name = ["app.opensearch.enabled"], havingValue = "true")
class OpenSearchIndexInitializer(
    private val client: OpenSearchClient,
    private val restClient: RestClient,
    @Value("\${app.opensearch.index-prefix}") private val indexPrefix: String,
) : ApplicationRunner {
    private val log = LoggerFactory.getLogger(javaClass)

    override fun run(args: ApplicationArguments) {
        val indexName = "$indexPrefix-skills"
        val exists = client.indices().exists { it.index(indexName) }.value()
        if (exists) {
            log.info("action=openSearchIndexExists, index={}", indexName)
            return
        }

        val indexBody =
            """
            {
              "settings": {
                "analysis": {
                  "analyzer": {
                    "korean": {
                      "type": "custom",
                      "tokenizer": "nori_tokenizer",
                      "filter": ["nori_readingform", "lowercase"]
                    },
                    "autocomplete": {
                      "type": "custom",
                      "tokenizer": "autocomplete_tokenizer",
                      "filter": ["lowercase"]
                    },
                    "autocomplete_search": {
                      "type": "custom",
                      "tokenizer": "standard",
                      "filter": ["lowercase"]
                    }
                  },
                  "tokenizer": {
                    "nori_tokenizer": {
                      "type": "nori_tokenizer",
                      "decompound_mode": "mixed"
                    },
                    "autocomplete_tokenizer": {
                      "type": "edge_ngram",
                      "min_gram": 1,
                      "max_gram": 20,
                      "token_chars": ["letter", "digit"]
                    }
                  }
                }
              },
              "mappings": {
                "properties": {
                  "id":              { "type": "keyword" },
                  "title":           { "type": "text", "analyzer": "korean", "fields": {
                      "autocomplete": { "type": "text", "analyzer": "autocomplete", "search_analyzer": "autocomplete_search" },
                      "keyword":      { "type": "keyword" }
                  }},
                  "description":     { "type": "text", "analyzer": "korean" },
                  "authorId":        { "type": "keyword" },
                  "authorNickname":  { "type": "text", "analyzer": "korean", "fields": { "keyword": { "type": "keyword" } } },
                  "categoryId":      { "type": "keyword" },
                  "categoryName":    { "type": "keyword" },
                  "tags":            { "type": "keyword" },
                  "version":         { "type": "keyword" },
                  "license":         { "type": "keyword" },
                  "avgRating":       { "type": "float" },
                  "reviewCount":     { "type": "integer" },
                  "downloadCount":   { "type": "integer" },
                  "price":           { "type": "float" },
                  "thumbnailUrl":    { "type": "keyword", "index": false },
                  "status":          { "type": "keyword" },
                  "createdAt":       { "type": "date" },
                  "updatedAt":       { "type": "date" }
                }
              }
            }
            """.trimIndent()

        val request = Request("PUT", "/$indexName")
        request.entity = StringEntity(indexBody, ContentType.APPLICATION_JSON)
        restClient.performRequest(request)

        log.info("action=openSearchIndexCreated, index={}", indexName)
    }
}
