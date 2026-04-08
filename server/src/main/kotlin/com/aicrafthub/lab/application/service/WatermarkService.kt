package com.aicrafthub.lab.application.service

import com.aicrafthub.common.domain.model.BusinessException
import com.aicrafthub.common.domain.model.CommonErrorCode
import com.aicrafthub.lab.application.dto.WatermarkVerifyResult
import com.aicrafthub.lab.application.dto.WatermarkedContentResult
import com.aicrafthub.lab.application.port.inbound.WatermarkUseCase
import com.aicrafthub.lab.application.port.outbound.LabPurchaseInfoPort
import com.aicrafthub.lab.application.port.outbound.LabUserInfoPort
import com.aicrafthub.lab.application.port.outbound.WatermarkExtractRequest
import com.aicrafthub.lab.application.port.outbound.WatermarkInsertRequest
import com.aicrafthub.lab.application.port.outbound.WatermarkPort
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.util.UUID

@Service
@Transactional
class WatermarkService(
    private val watermarkPort: WatermarkPort,
    private val purchaseInfoPort: LabPurchaseInfoPort,
    private val userInfoPort: LabUserInfoPort,
) : WatermarkUseCase {
    override fun applyWatermark(
        purchaseId: UUID,
        content: String,
        buyerId: UUID,
    ): WatermarkedContentResult {
        val purchase =
            purchaseInfoPort.findById(purchaseId)
                ?: throw BusinessException(CommonErrorCode.RESOURCE_NOT_FOUND)

        if (purchase.buyerId != buyerId) {
            throw BusinessException(CommonErrorCode.ACCESS_DENIED)
        }

        val result =
            watermarkPort.insertWatermark(
                WatermarkInsertRequest(content = content, buyerId = buyerId.toString()),
            )

        if (purchase.watermarkHash == null) {
            purchaseInfoPort.updateWatermarkHash(purchase.id, result.watermarkHash)
        }

        return WatermarkedContentResult(
            purchaseId = purchase.id,
            watermarkedContent = result.watermarkedContent,
            watermarkHash = result.watermarkHash,
        )
    }

    @Transactional(readOnly = true)
    override fun verifyWatermark(content: String): WatermarkVerifyResult {
        val extractResult =
            watermarkPort.extractWatermark(
                WatermarkExtractRequest(content = content),
            )

        if (!extractResult.found || extractResult.buyerId == null) {
            return WatermarkVerifyResult(
                found = false,
                buyerId = null,
                buyerNickname = null,
                skillId = null,
                purchasedAt = null,
                confidence = extractResult.confidence,
            )
        }

        val buyerUUID = UUID.fromString(extractResult.buyerId)
        val nickname = userInfoPort.getNickname(buyerUUID)

        // 워터마크 해시로 구매 기록 확인
        val purchase =
            if (extractResult.watermarkHash != null) {
                purchaseInfoPort.findByWatermarkHash(extractResult.watermarkHash)
            } else {
                null
            }

        return WatermarkVerifyResult(
            found = true,
            buyerId = buyerUUID,
            buyerNickname = nickname,
            skillId = purchase?.skillId,
            purchasedAt = purchase?.purchasedAt,
            confidence = extractResult.confidence,
        )
    }
}
