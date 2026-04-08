package com.aicrafthub

import com.aicrafthub.common.adapter.config.DataSourceConfig
import org.junit.jupiter.api.Test
import org.springframework.boot.autoconfigure.EnableAutoConfiguration
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.context.annotation.ComponentScan
import org.springframework.context.annotation.Configuration
import org.springframework.context.annotation.FilterType
import org.springframework.test.context.ActiveProfiles
import org.springframework.test.context.TestPropertySource

/**
 * 애플리케이션 컨텍스트 로딩 테스트.
 * DB/Redis/OAuth2 없이 common 레이어만 로드한다.
 */
@SpringBootTest(
    webEnvironment = SpringBootTest.WebEnvironment.MOCK,
    classes = [AiCraftHubApplicationTest.SlimTestConfig::class],
)
@ActiveProfiles("slim")
@TestPropertySource(
    properties = [
        "spring.datasource.primary.url=",
        "spring.autoconfigure.exclude=" +
            "org.springframework.boot.jdbc.autoconfigure.DataSourceAutoConfiguration," +
            "org.springframework.boot.hibernate.autoconfigure.HibernateJpaAutoConfiguration," +
            "org.springframework.boot.data.jpa.autoconfigure.DataJpaRepositoriesAutoConfiguration," +
            "org.springframework.boot.security.oauth2.client.autoconfigure.OAuth2ClientAutoConfiguration," +
            "org.springframework.boot.data.redis.autoconfigure.RedisAutoConfiguration," +
            "org.springframework.boot.data.redis.autoconfigure.RedisRepositoriesAutoConfiguration," +
            "org.springframework.boot.flyway.autoconfigure.FlywayAutoConfiguration",
    ],
)
class AiCraftHubApplicationTest {
    @Configuration
    @EnableAutoConfiguration
    @ComponentScan(
        basePackages = ["com.aicrafthub.common"],
        excludeFilters = [ComponentScan.Filter(type = FilterType.ASSIGNABLE_TYPE, classes = [DataSourceConfig::class])],
    )
    class SlimTestConfig

    @Test
    fun contextLoads() {
    }
}
