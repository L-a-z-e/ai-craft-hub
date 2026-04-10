package com.aicrafthub.auth.application.port.outbound.session

import java.time.Duration

interface TokenBlacklist {
    fun blacklist(
        jti: String,
        ttl: Duration,
    )

    fun isBlacklisted(jti: String): Boolean
}
