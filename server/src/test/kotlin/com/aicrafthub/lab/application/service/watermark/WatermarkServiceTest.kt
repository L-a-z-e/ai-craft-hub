package com.aicrafthub.lab.application.service.watermark

import com.aicrafthub.common.domain.model.BusinessException
import com.aicrafthub.common.domain.model.CommonErrorCode
import com.aicrafthub.lab.application.port.outbound.LabPurchaseInfo
import com.aicrafthub.lab.application.port.outbound.LabPurchaseInfoPort
import com.aicrafthub.lab.application.port.outbound.LabUserInfoPort
import com.aicrafthub.lab.application.port.outbound.watermark.WatermarkExtractResult
import com.aicrafthub.lab.application.port.outbound.watermark.WatermarkInsertResult
import com.aicrafthub.lab.application.port.outbound.watermark.WatermarkPort
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import java.time.Instant
import java.util.UUID

@DisplayName("WatermarkService — 워터마크 삽입/검증")
class WatermarkServiceTest {
    private val watermarkPort = mockk<WatermarkPort>()
    private val purchaseInfoPort = mockk<LabPurchaseInfoPort>()
    private val userInfoPort = mockk<LabUserInfoPort>()
    private lateinit var service: WatermarkService

    private val buyerId: UUID = UUID.randomUUID()
    private val purchaseId: UUID = UUID.randomUUID()
    private val skillId: UUID = UUID.randomUUID()

    private fun fakePurchase(watermarkHash: String? = null) =
        LabPurchaseInfo(
            id = purchaseId,
            buyerId = buyerId,
            skillId = skillId,
            watermarkHash = watermarkHash,
            purchasedAt = Instant.now(),
        )

    @BeforeEach
    fun setUp() {
        service =
            WatermarkService(
                watermarkPort = watermarkPort,
                purchaseInfoPort = purchaseInfoPort,
                userInfoPort = userInfoPort,
            )
    }

    // --- applyWatermark ---

    @Nested
    @DisplayName("applyWatermark()")
    inner class ApplyWatermark {
        @Test
        fun `should_returnWatermarkedContent_when_validPurchase`() {
            val originalContent = "원본 콘텐츠"
            val watermarkedContent = "워터마크된 콘텐츠"
            val hash = "abc123hash"

            every { purchaseInfoPort.findById(purchaseId) } returns fakePurchase()
            every { watermarkPort.insertWatermark(any()) } returns WatermarkInsertResult(watermarkedContent, hash)
            every { purchaseInfoPort.updateWatermarkHash(purchaseId, hash) } returns Unit

            val result = service.applyWatermark(purchaseId, originalContent, buyerId)

            assertEquals(purchaseId, result.purchaseId)
            assertEquals(watermarkedContent, result.watermarkedContent)
            assertEquals(hash, result.watermarkHash)
            verify(exactly = 1) { purchaseInfoPort.updateWatermarkHash(purchaseId, hash) }
        }

        @Test
        fun `should_throwResourceNotFound_when_purchaseDoesNotExist`() {
            every { purchaseInfoPort.findById(purchaseId) } returns null

            val ex =
                assertThrows<BusinessException> {
                    service.applyWatermark(purchaseId, "콘텐츠", buyerId)
                }
            assertEquals(CommonErrorCode.RESOURCE_NOT_FOUND, ex.errorCode)
        }

        @Test
        fun `should_throwAccessDenied_when_buyerMismatch`() {
            val otherBuyerId = UUID.randomUUID()
            every { purchaseInfoPort.findById(purchaseId) } returns fakePurchase()

            val ex =
                assertThrows<BusinessException> {
                    service.applyWatermark(purchaseId, "콘텐츠", otherBuyerId)
                }
            assertEquals(CommonErrorCode.ACCESS_DENIED, ex.errorCode)
        }
    }

    // --- verifyWatermark ---

    @Nested
    @DisplayName("verifyWatermark()")
    inner class VerifyWatermark {
        @Test
        fun `should_returnFoundResult_when_watermarkExists`() {
            val watermarkHash = "hash123"
            val extractResult =
                WatermarkExtractResult(
                    found = true,
                    buyerId = buyerId.toString(),
                    watermarkHash = watermarkHash,
                    confidence = 0.95,
                )
            every { watermarkPort.extractWatermark(any()) } returns extractResult
            every { userInfoPort.getNickname(buyerId) } returns "구매자닉네임"
            every { purchaseInfoPort.findByWatermarkHash(watermarkHash) } returns fakePurchase(watermarkHash)

            val result = service.verifyWatermark("워터마크된 콘텐츠")

            assertTrue(result.found)
            assertEquals(buyerId, result.buyerId)
            assertEquals("구매자닉네임", result.buyerNickname)
            assertEquals(skillId, result.skillId)
            assertEquals(0.95, result.confidence)
        }

        @Test
        fun `should_returnNotFoundResult_when_noWatermarkDetected`() {
            every { watermarkPort.extractWatermark(any()) } returns
                WatermarkExtractResult(
                    found = false,
                    buyerId = null,
                    watermarkHash = null,
                    confidence = 0.0,
                )

            val result = service.verifyWatermark("워터마크 없는 콘텐츠")

            assertFalse(result.found)
            assertNull(result.buyerId)
            assertNull(result.buyerNickname)
            assertNull(result.skillId)
        }
    }
}
