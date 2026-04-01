package com.aicrafthub.common.adapter.inbound.web

import io.swagger.v3.oas.models.OpenAPI
import io.swagger.v3.oas.models.info.Contact
import io.swagger.v3.oas.models.info.Info
import io.swagger.v3.oas.models.servers.Server
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

/**
 * SpringDoc OpenAPI 설정.
 */
@Configuration
class OpenApiConfig {
    @Bean
    fun openApi(): OpenAPI =
        OpenAPI()
            .info(
                Info()
                    .title("AI Craft Hub API")
                    .description("AI Craft Hub - Domain expert AI harness marketplace")
                    .version("0.1.0")
                    .contact(Contact().name("AI Craft Hub Team")),
            ).servers(listOf(Server().url("http://localhost:8080").description("Local")))
}
