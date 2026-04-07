package com.aicrafthub.market.adapter.config

import org.apache.http.HttpHost
import org.opensearch.client.RestClient
import org.opensearch.client.json.jackson.JacksonJsonpMapper
import org.opensearch.client.opensearch.OpenSearchClient
import org.opensearch.client.transport.rest_client.RestClientTransport
import org.springframework.beans.factory.annotation.Value
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

/**
 * OpenSearch 클라이언트 설정.
 * app.opensearch.enabled=true일 때만 활성화.
 */
@Configuration
@ConditionalOnProperty(name = ["app.opensearch.enabled"], havingValue = "true")
class OpenSearchConfig {
    @Bean
    fun openSearchRestClient(
        @Value("\${app.opensearch.host}") host: String,
        @Value("\${app.opensearch.port}") port: Int,
    ): RestClient =
        RestClient
            .builder(HttpHost(host, port, "http"))
            .setRequestConfigCallback { config ->
                config
                    .setConnectTimeout(CONNECT_TIMEOUT_MS)
                    .setSocketTimeout(SOCKET_TIMEOUT_MS)
            }.build()

    companion object {
        private const val CONNECT_TIMEOUT_MS = 3000
        private const val SOCKET_TIMEOUT_MS = 5000
    }

    @Bean
    fun openSearchClient(restClient: RestClient): OpenSearchClient {
        val transport = RestClientTransport(restClient, JacksonJsonpMapper())
        return OpenSearchClient(transport)
    }
}
