package com.aicrafthub.notification.adapter.outbound.push.devicetoken

import org.springframework.boot.context.properties.ConfigurationProperties

/**
 * Expo Push API 연동 설정.
 */
@ConfigurationProperties(prefix = "app.expo-push")
data class ExpoPushProperties(
    val apiUrl: String = "https://exp.host/--/api/v2/push/send",
    val accessToken: String? = null,
)
