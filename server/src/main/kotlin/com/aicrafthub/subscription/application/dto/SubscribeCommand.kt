package com.aicrafthub.subscription.application.dto

data class SubscribeCommand(
    val authKey: String,
    val customerKey: String,
)
