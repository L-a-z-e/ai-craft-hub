package com.aicrafthub.notification.adapter.outbound.email

import com.aicrafthub.notification.application.port.outbound.EmailSenderPort
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker
import jakarta.mail.internet.MimeMessage
import org.slf4j.LoggerFactory
import org.springframework.beans.factory.annotation.Value
import org.springframework.mail.javamail.JavaMailSender
import org.springframework.mail.javamail.MimeMessageHelper
import org.springframework.stereotype.Component
import org.thymeleaf.TemplateEngine
import org.thymeleaf.context.Context
import java.math.BigDecimal

/**
 * Spring Mail + Thymeleaf 기반 이메일 발송 어댑터.
 */
@Component
class SpringMailAdapter(
    private val mailSender: JavaMailSender,
    private val templateEngine: TemplateEngine,
    @Value("\${app.notification.from-email}")
    private val fromEmail: String,
    @Value("\${app.notification.from-name}")
    private val fromName: String,
) : EmailSenderPort {
    private val log = LoggerFactory.getLogger(javaClass)

    override fun sendVerificationEmail(
        to: String,
        nickname: String,
        verificationLink: String,
    ) {
        val context =
            Context().apply {
                setVariable("nickname", nickname)
                setVariable("verificationLink", verificationLink)
            }
        sendHtmlEmail(to, "이메일 인증 - AI Craft Hub", "email/verification", context)
    }

    override fun sendPurchaseConfirmation(
        to: String,
        nickname: String,
        skillTitle: String,
        amount: BigDecimal,
    ) {
        val context =
            Context().apply {
                setVariable("nickname", nickname)
                setVariable("skillTitle", skillTitle)
                setVariable("amount", amount)
            }
        sendHtmlEmail(to, "구매 완료 - $skillTitle", "email/purchase-confirmation", context)
    }

    override fun sendReviewNotification(
        to: String,
        nickname: String,
        skillTitle: String,
        reviewerName: String,
        rating: Int,
    ) {
        val context =
            Context().apply {
                setVariable("nickname", nickname)
                setVariable("skillTitle", skillTitle)
                setVariable("reviewerName", reviewerName)
                setVariable("rating", rating)
            }
        sendHtmlEmail(to, "새 리뷰 - $skillTitle", "email/review-notification", context)
    }

    override fun sendSettlementNotification(
        to: String,
        nickname: String,
        amount: BigDecimal,
    ) {
        val context =
            Context().apply {
                setVariable("nickname", nickname)
                setVariable("amount", amount)
            }
        sendHtmlEmail(to, "정산 완료 - AI Craft Hub", "email/settlement-notification", context)
    }

    @CircuitBreaker(name = "emailService", fallbackMethod = "emailFallback")
    private fun sendHtmlEmail(
        to: String,
        subject: String,
        templateName: String,
        context: Context,
    ) {
        val htmlBody = templateEngine.process(templateName, context)
        val message: MimeMessage = mailSender.createMimeMessage()
        val helper = MimeMessageHelper(message, true, "UTF-8")
        helper.setFrom(fromEmail, fromName)
        helper.setTo(to)
        helper.setSubject(subject)
        helper.setText(htmlBody, true)
        mailSender.send(message)
        log.info("action=email_sent, to={}, subject={}", to, subject)
    }

    @Suppress("unused")
    private fun emailFallback(
        to: String,
        subject: String,
        templateName: String,
        context: Context,
        e: Throwable,
    ) {
        log.error("action=email_circuit_open, to={}, subject={}, error={}", to, subject, e.message)
    }
}
