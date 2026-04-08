package com.aicrafthub.common.adapter.config

import com.zaxxer.hikari.HikariDataSource
import org.flywaydb.core.Flyway
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty
import org.springframework.boot.context.properties.ConfigurationProperties
import org.springframework.boot.flyway.autoconfigure.FlywayProperties
import org.springframework.boot.jdbc.autoconfigure.DataSourceProperties
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.context.annotation.DependsOn
import org.springframework.context.annotation.Primary
import org.springframework.jdbc.datasource.LazyConnectionDataSourceProxy
import javax.sql.DataSource

/**
 * CQRS Read Replica DataSource 라우팅 설정.
 *
 * - readOnly=true 트랜잭션 → Replica
 * - readOnly=false 트랜잭션 → Primary
 *
 * LazyConnectionDataSourceProxy를 사용하여 트랜잭션이 실제로 시작될 때까지
 * 커넥션 획득을 지연한다. 이를 통해 readOnly 여부를 결정한 후 올바른
 * DataSource에서 커넥션을 가져온다.
 *
 * Flyway는 반드시 Primary DataSource에서만 실행된다.
 *
 * spring.datasource.primary.url이 설정된 경우에만 활성화된다.
 * 단위 테스트(DataSourceAutoConfiguration exclude 환경)에서는 로드되지 않는다.
 */
@Configuration
@ConditionalOnProperty(name = ["spring.datasource.primary.url"])
class DataSourceConfig {
    @Bean
    @ConfigurationProperties(prefix = "spring.datasource.primary")
    fun primaryDataSourceProperties(): DataSourceProperties = DataSourceProperties()

    @Bean
    @ConfigurationProperties(prefix = "spring.datasource.primary.hikari")
    fun primaryDataSource(primaryDataSourceProperties: DataSourceProperties): HikariDataSource =
        primaryDataSourceProperties
            .initializeDataSourceBuilder()
            .type(HikariDataSource::class.java)
            .build()

    @Bean
    @ConfigurationProperties(prefix = "spring.datasource.replica")
    fun replicaDataSourceProperties(): DataSourceProperties = DataSourceProperties()

    @Bean
    @ConfigurationProperties(prefix = "spring.datasource.replica.hikari")
    fun replicaDataSource(replicaDataSourceProperties: DataSourceProperties): HikariDataSource =
        replicaDataSourceProperties
            .initializeDataSourceBuilder()
            .type(HikariDataSource::class.java)
            .build()

    /**
     * RoutingDataSource: readOnly 여부에 따라 Primary/Replica로 분기한다.
     * Spring Boot의 DataSource 자동 구성을 대체한다.
     */
    @Bean
    fun routingDataSource(
        primaryDataSource: HikariDataSource,
        replicaDataSource: HikariDataSource,
    ): ReadReplicaRoutingDataSource {
        val routing = ReadReplicaRoutingDataSource()
        routing.setTargetDataSources(
            mapOf(
                DataSourceType.PRIMARY to primaryDataSource,
                DataSourceType.REPLICA to replicaDataSource,
            ),
        )
        routing.setDefaultTargetDataSource(primaryDataSource)
        routing.afterPropertiesSet()
        return routing
    }

    /**
     * LazyConnectionDataSourceProxy: 실제 커넥션 획득을 트랜잭션 시작 시점까지 지연한다.
     * readOnly 플래그가 설정된 후에 라우팅이 결정되므로 올바른 DataSource를 사용한다.
     *
     * @Primary로 등록하여 Spring Boot의 모든 컴포넌트(JPA, Flyway 제외)가 이 Bean을 사용하도록 한다.
     */
    @Bean
    @Primary
    fun dataSource(routingDataSource: ReadReplicaRoutingDataSource): DataSource =
        LazyConnectionDataSourceProxy(routingDataSource)

    /**
     * Flyway는 DDL 변경을 수행하므로 반드시 Primary DataSource에서만 실행한다.
     * LazyConnectionDataSourceProxy가 아닌 Primary를 직접 주입받는다.
     *
     * Spring Boot의 FlywayAutoConfiguration이 이 Bean을 감지하면 자동 구성을 건너뛴다.
     * flyway.enabled=true는 application.yml에서 유지하되, 여기서 직접 실행을 제어한다.
     */
    @Bean(initMethod = "migrate")
    @DependsOn("primaryDataSource")
    fun flyway(
        primaryDataSource: HikariDataSource,
        flywayProperties: FlywayProperties,
    ): Flyway =
        Flyway
            .configure()
            .dataSource(primaryDataSource)
            .locations(*flywayProperties.locations.toTypedArray())
            .baselineOnMigrate(flywayProperties.isBaselineOnMigrate)
            .validateOnMigrate(flywayProperties.isValidateOnMigrate)
            .outOfOrder(flywayProperties.isOutOfOrder)
            .load()

    @Bean
    @ConfigurationProperties(prefix = "spring.flyway")
    fun flywayProperties(): FlywayProperties = FlywayProperties()
}
