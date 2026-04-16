package com.aicrafthub.auth.integration

import com.redis.testcontainers.RedisContainer
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.test.context.DynamicPropertyRegistry
import org.springframework.test.context.DynamicPropertySource
import org.testcontainers.containers.PostgreSQLContainer
import org.testcontainers.containers.wait.strategy.Wait
import java.time.Duration

/**
 * Testcontainers 기반 통합 테스트 베이스 클래스.
 * singleton 컨테이너 패턴: 클래스 로딩 시 1회 시작, JVM 종료 시 자동 정리.
 * @Container 대신 직접 start()를 호출하여 모든 테스트 클래스에서 동일 컨테이너를 재사용한다.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
abstract class IntegrationTestBase {
    companion object {
        private val postgres: PostgreSQLContainer<*> =
            PostgreSQLContainer("pgvector/pgvector:pg18")
                .withDatabaseName("aicrafthub_test")
                .withUsername("test")
                .withPassword("test")
                .waitingFor(Wait.forListeningPort().withStartupTimeout(Duration.ofSeconds(60)))
                .apply { start() }

        private val redis: RedisContainer =
            RedisContainer("redis:8")
                .waitingFor(
                    Wait
                        .forLogMessage(".*Ready to accept connections.*", 1)
                        .withStartupTimeout(Duration.ofSeconds(30)),
                ).apply { start() }

        @DynamicPropertySource
        @JvmStatic
        fun configureProperties(registry: DynamicPropertyRegistry) {
            // DataSourceConfig의 primary/replica 구조에 맞게 동일 컨테이너 URL을 양쪽에 주입
            registry.add("spring.datasource.primary.url") { postgres.jdbcUrl }
            registry.add("spring.datasource.primary.username") { postgres.username }
            registry.add("spring.datasource.primary.password") { postgres.password }
            registry.add("spring.datasource.replica.url") { postgres.jdbcUrl }
            registry.add("spring.datasource.replica.username") { postgres.username }
            registry.add("spring.datasource.replica.password") { postgres.password }
            registry.add("spring.data.redis.host") { redis.host }
            registry.add("spring.data.redis.port") { redis.getMappedPort(6379) }
            registry.add("spring.flyway.enabled") { true }
            registry.add("spring.jpa.hibernate.ddl-auto") { "validate" }
            // OAuth2 더미 설정
            registry.add("spring.security.oauth2.client.registration.kakao.client-id") { "test" }
            registry.add("spring.security.oauth2.client.registration.kakao.client-secret") { "test" }
            registry.add(
                "spring.security.oauth2.client.registration.kakao.authorization-grant-type",
            ) { "authorization_code" }
            registry.add("spring.security.oauth2.client.provider.kakao.authorization-uri") {
                "https://kauth.kakao.com/oauth/authorize"
            }
            registry.add(
                "spring.security.oauth2.client.provider.kakao.token-uri",
            ) { "https://kauth.kakao.com/oauth/token" }
            registry.add(
                "spring.security.oauth2.client.provider.kakao.user-info-uri",
            ) { "https://kapi.kakao.com/v2/user/me" }
            registry.add("spring.security.oauth2.client.provider.kakao.user-name-attribute") { "id" }
            registry.add("spring.security.oauth2.client.registration.google.client-id") { "test" }
            registry.add("spring.security.oauth2.client.registration.google.client-secret") { "test" }
            // 통합 테스트에서 Rate Limiting 완화
            registry.add("app.rate-limit.auth.capacity") { 1000 }
            registry.add("app.rate-limit.auth.refill-tokens") { 1000 }
            registry.add("app.rate-limit.api.capacity") { 1000 }
            registry.add("app.rate-limit.api.refill-tokens") { 1000 }
        }
    }
}
