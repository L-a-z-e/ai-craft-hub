package com.aicrafthub.lab.application.port.outbound

import java.time.Instant
import java.util.UUID

/** 구매 정보 ACL Port (purchases 테이블 직접 조회) */
interface LabPurchaseInfoPort {
    fun findById(purchaseId: UUID): LabPurchaseInfo?

    fun findByBuyerAndSkill(
        buyerId: UUID,
        skillId: UUID,
    ): LabPurchaseInfo?

    fun updateWatermarkHash(
        purchaseId: UUID,
        watermarkHash: String,
    )

    fun findByWatermarkHash(watermarkHash: String): LabPurchaseInfo?

    fun countBySkillId(skillId: UUID): Long

    fun countBySkillIdInPeriod(
        skillId: UUID,
        startAt: Instant,
        endAt: Instant,
    ): Long
}

data class LabPurchaseInfo(
    val id: UUID,
    val buyerId: UUID,
    val skillId: UUID,
    val watermarkHash: String?,
    val purchasedAt: Instant,
)
