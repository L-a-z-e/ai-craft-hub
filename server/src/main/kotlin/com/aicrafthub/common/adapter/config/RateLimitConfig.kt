package com.aicrafthub.common.adapter.config

import org.springframework.boot.context.properties.ConfigurationProperties

/**
 * Rate limit 설정. 엔드포인트 카테고리별 요청 제한을 정의한다.
 *
 * - auth: 인증 관련 (login, register) — IP 기반, 분당 10회
 * - api: 일반 API — 인증 사용자 기반, 분당 100회
 * - search: 검색 API — IP 기반, 분당 60회
 * - write: 생성/수정 API — 인증 사용자 기반, 분당 30회
 * - sseStream: SSE 연결 (/notifications/stream) — 사용자당 최대 3 동시 연결
 * - upload: 파일 업로드 URL 발급 — 분당 10회
 * - aiAnalyze: AI 분석 — 시간당 5회
 * - passwordReset: 비밀번호 리셋 이메일 — 시간당 3회 (이메일 폭탄 방지)
 */
@ConfigurationProperties(prefix = "app.rate-limit")
data class RateLimitConfig(
    val auth: LimitRule = LimitRule(capacity = 10, refillTokens = 10, refillSeconds = 60),
    val api: LimitRule = LimitRule(capacity = 100, refillTokens = 100, refillSeconds = 60),
    val search: LimitRule = LimitRule(capacity = 60, refillTokens = 60, refillSeconds = 60),
    val write: LimitRule = LimitRule(capacity = 30, refillTokens = 30, refillSeconds = 60),
    val sseStream: LimitRule = LimitRule(capacity = 3, refillTokens = 3, refillSeconds = 60),
    val upload: LimitRule = LimitRule(capacity = 10, refillTokens = 10, refillSeconds = 60),
    val aiAnalyze: LimitRule = LimitRule(capacity = 5, refillTokens = 5, refillSeconds = 3600),
    val passwordReset: LimitRule = LimitRule(capacity = 3, refillTokens = 3, refillSeconds = 3600),
) {
    /**
     * 단일 rate limit 규칙. Token bucket 알고리즘 파라미터.
     *
     * @param capacity 버킷 최대 토큰 수
     * @param refillTokens 리필 주기당 충전 토큰 수
     * @param refillSeconds 리필 주기 (초)
     */
    data class LimitRule(
        val capacity: Long = 100,
        val refillTokens: Long = 100,
        val refillSeconds: Long = 60,
    )
}
