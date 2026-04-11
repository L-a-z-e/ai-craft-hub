package com.aicrafthub.payment.adapter.outbound.external.payment

import org.springframework.boot.context.properties.ConfigurationProperties

/**
 * TossPayments 연동 설정.
 */
@ConfigurationProperties(prefix = "app.toss-payments")
data class TossPaymentsProperties(
    val baseUrl: String = "https://api.tosspayments.com",
    val secretKey: String = "",
    val clientKey: String = "",
    val timeoutSeconds: Long = 15,
    val mock: Boolean = true,
)
