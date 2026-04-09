plugins {
    id("org.springframework.boot") version "4.0.5"
    id("io.spring.dependency-management") version "1.1.7"
    kotlin("jvm") version "2.3.20"
    kotlin("plugin.spring") version "2.3.20"
    kotlin("plugin.jpa") version "2.3.20"
    id("com.google.devtools.ksp") version "2.3.6"
    id("org.jlleitschuh.gradle.ktlint") version "14.2.0"
    // detekt 1.23.8 is incompatible with Kotlin 2.3.20 (compiled against 2.0.21)
    // Enable when detekt 2.0 stable is released
    // id("io.gitlab.arturbosch.detekt") version "2.0.0-alpha.2"
    jacoco
}

group = "com.aicrafthub"
version = "0.0.1-SNAPSHOT"

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(25)
    }
}

repositories {
    mavenCentral()
}

dependencies {
    // Spring Boot
    implementation("org.springframework.boot:spring-boot-starter-web")
    implementation("org.springframework.boot:spring-boot-starter-data-jpa")
    implementation("org.springframework.boot:spring-boot-starter-security")
    implementation("org.springframework.boot:spring-boot-starter-oauth2-client")
    implementation("org.springframework.boot:spring-boot-starter-validation")
    implementation("org.springframework.boot:spring-boot-starter-actuator")

    // Kotlin
    implementation("com.fasterxml.jackson.module:jackson-module-kotlin")
    implementation("org.jetbrains.kotlin:kotlin-reflect")

    // JWT
    implementation("io.jsonwebtoken:jjwt-api:0.13.0")
    runtimeOnly("io.jsonwebtoken:jjwt-impl:0.13.0")
    runtimeOnly("io.jsonwebtoken:jjwt-jackson:0.13.0")

    // Flyway (DB 마이그레이션)
    implementation("org.springframework.boot:spring-boot-starter-flyway")
    implementation("org.flywaydb:flyway-database-postgresql")

    // Redis
    implementation("org.springframework.boot:spring-boot-starter-data-redis")

    // Mail (이메일 발송)
    implementation("org.springframework.boot:spring-boot-starter-mail")

    // Thymeleaf (이메일 템플릿 렌더링)
    implementation("org.springframework.boot:spring-boot-starter-thymeleaf")

    // OpenAPI
    implementation("org.springdoc:springdoc-openapi-starter-webmvc-ui:3.0.1")

    // Observability
    runtimeOnly("io.micrometer:micrometer-registry-prometheus")

    // Structured Logging
    implementation("net.logstash.logback:logstash-logback-encoder:9.0")

    // WebClient (ai-service 비동기 HTTP 통신, MVC 유지)
    implementation("org.springframework.boot:spring-boot-starter-webflux")

    // Resilience4j (Circuit Breaker — ai-service 장애 격리)
    implementation("io.github.resilience4j:resilience4j-spring-boot3:2.3.0")

    // S3 (파일 업로드 — presigned URL)
    implementation(platform("software.amazon.awssdk:bom:2.31.51"))
    implementation("software.amazon.awssdk:s3")

    // Rate Limiting (Bucket4j in-memory token bucket)
    implementation("com.bucket4j:bucket4j_jdk17-core:8.14.0")

    // Caffeine Cache (RateLimitFilter LRU eviction)
    implementation("com.github.ben-manes.caffeine:caffeine:3.2.0")

    // PGVector (embedding 컬럼 JDBC 지원)
    implementation("com.pgvector:pgvector:0.1.6")

    // OpenSearch (검색 엔진 클라이언트)
    implementation("org.opensearch.client:opensearch-java:2.20.0")
    implementation("org.opensearch.client:opensearch-rest-client:2.19.1")

    // Database
    runtimeOnly("org.postgresql:postgresql")

    // Test
    testImplementation("org.springframework.boot:spring-boot-starter-test")
    testImplementation("org.springframework.security:spring-security-test")
    testImplementation("io.mockk:mockk:1.13.16")
    testImplementation("com.tngtech.archunit:archunit-junit5:1.4.1")

    // Testcontainers
    testImplementation("org.springframework.boot:spring-boot-testcontainers")
    testImplementation("org.testcontainers:testcontainers-postgresql:2.0.4")
    testImplementation("org.testcontainers:testcontainers-junit-jupiter:2.0.4")
    testImplementation("com.redis:testcontainers-redis:2.2.4")
}

kotlin {
    compilerOptions {
        freeCompilerArgs.addAll("-Xjsr305=strict")
    }
}

// ktlint
ktlint {
    version.set("1.6.0")
}

// detekt - disabled until 2.0 stable (Kotlin 2.3.20 incompatible with 1.x)
// detekt {
//     config.setFrom(files("$projectDir/config/detekt/detekt.yml"))
//     buildUponDefaultConfig = true
//     parallel = true
// }

// JaCoCo
jacoco {
    toolVersion = "0.8.14"
}

tasks.jacocoTestReport {
    dependsOn(tasks.test)
    reports {
        xml.required.set(true)
        html.required.set(true)
    }
    classDirectories.setFrom(
        files(
            classDirectories.files.map {
                fileTree(it) {
                    exclude(
                        "**/config/**",
                        "**/dto/**",
                        "**/entity/**",
                        "**/exception/**",
                        "**/*Application*",
                        "**/*Config*",
                        "**/*Request*",
                        "**/*Response*",
                    )
                }
            },
        ),
    )
}

tasks.jacocoTestCoverageVerification {
    violationRules {
        rule {
            limit {
                minimum = "0.60".toBigDecimal()
            }
        }
    }
}

tasks.withType<Test> {
    useJUnitPlatform()
    finalizedBy(tasks.jacocoTestReport)
}
