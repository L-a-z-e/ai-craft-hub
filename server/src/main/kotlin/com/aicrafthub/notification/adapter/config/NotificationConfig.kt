package com.aicrafthub.notification.adapter.config

import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor
import java.util.concurrent.Executor

/**
 * 알림 모듈 설정.
 */
@Configuration
class NotificationConfig {
    @Bean("notificationTaskExecutor")
    fun notificationTaskExecutor(): Executor {
        val executor = ThreadPoolTaskExecutor()
        executor.corePoolSize = 2
        executor.maxPoolSize = 5
        executor.queueCapacity = 100
        executor.setThreadNamePrefix("notification-")
        executor.initialize()
        return executor
    }
}
