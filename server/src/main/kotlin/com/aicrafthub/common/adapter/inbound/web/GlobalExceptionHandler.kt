package com.aicrafthub.common.adapter.inbound.web

import com.aicrafthub.common.adapter.inbound.web.dto.ApiResponse
import com.aicrafthub.common.adapter.inbound.web.dto.ErrorResponse
import com.aicrafthub.common.adapter.inbound.web.dto.FieldError
import com.aicrafthub.common.domain.model.BusinessException
import com.aicrafthub.common.domain.model.CommonErrorCode
import com.aicrafthub.common.domain.model.ErrorCode
import jakarta.servlet.http.HttpServletRequest
import jakarta.validation.ConstraintViolationException
import org.slf4j.LoggerFactory
import org.springframework.context.MessageSource
import org.springframework.context.i18n.LocaleContextHolder
import org.springframework.http.ResponseEntity
import org.springframework.web.HttpRequestMethodNotSupportedException
import org.springframework.web.bind.MethodArgumentNotValidException
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice
import org.springframework.web.servlet.resource.NoResourceFoundException

/**
 * 전역 예외 처리기. 일관된 에러 응답 포맷을 보장한다.
 * MessageSource를 통해 i18n 에러 메시지를 지원한다.
 */
@RestControllerAdvice
class GlobalExceptionHandler(
    private val messageSource: MessageSource,
) {
    private val log = LoggerFactory.getLogger(javaClass)

    @ExceptionHandler(BusinessException::class)
    fun handleBusinessException(
        ex: BusinessException,
        request: HttpServletRequest,
    ): ResponseEntity<ApiResponse<Nothing>> {
        log.warn("Business exception: code={}, message={}", ex.errorCode.code, ex.message)
        return buildResponse(ex.errorCode, request.requestURI)
    }

    @ExceptionHandler(MethodArgumentNotValidException::class)
    fun handleValidationException(
        ex: MethodArgumentNotValidException,
        request: HttpServletRequest,
    ): ResponseEntity<ApiResponse<Nothing>> {
        val details =
            ex.bindingResult.fieldErrors.map { error ->
                FieldError(
                    field = error.field,
                    message = error.defaultMessage ?: "Invalid value",
                    rejectedValue = error.rejectedValue,
                )
            }
        log.warn("Validation failed: {}", details)
        return ResponseEntity.status(CommonErrorCode.INVALID_INPUT.httpStatus).body(
            ApiResponse.error(
                ErrorResponse(
                    code = CommonErrorCode.INVALID_INPUT.code,
                    message = CommonErrorCode.INVALID_INPUT.message,
                    path = request.requestURI,
                    details = details,
                ),
            ),
        )
    }

    @ExceptionHandler(ConstraintViolationException::class)
    fun handleConstraintViolation(
        ex: ConstraintViolationException,
        request: HttpServletRequest,
    ): ResponseEntity<ApiResponse<Nothing>> {
        val details =
            ex.constraintViolations.map { violation ->
                FieldError(
                    field = violation.propertyPath.toString(),
                    message = violation.message,
                    rejectedValue = violation.invalidValue,
                )
            }
        log.warn("Constraint violation: {}", details)
        return ResponseEntity.status(CommonErrorCode.INVALID_INPUT.httpStatus).body(
            ApiResponse.error(
                ErrorResponse(
                    code = CommonErrorCode.INVALID_INPUT.code,
                    message = CommonErrorCode.INVALID_INPUT.message,
                    path = request.requestURI,
                    details = details,
                ),
            ),
        )
    }

    @ExceptionHandler(NoResourceFoundException::class)
    fun handleNoResourceFound(
        ex: NoResourceFoundException,
        request: HttpServletRequest,
    ): ResponseEntity<ApiResponse<Nothing>> = buildResponse(CommonErrorCode.RESOURCE_NOT_FOUND, request.requestURI)

    @ExceptionHandler(HttpRequestMethodNotSupportedException::class)
    fun handleMethodNotAllowed(
        ex: HttpRequestMethodNotSupportedException,
        request: HttpServletRequest,
    ): ResponseEntity<ApiResponse<Nothing>> = buildResponse(CommonErrorCode.METHOD_NOT_ALLOWED, request.requestURI)

    @ExceptionHandler(Exception::class)
    fun handleException(
        ex: Exception,
        request: HttpServletRequest,
    ): ResponseEntity<ApiResponse<Nothing>> {
        log.error("Unhandled exception at {}", request.requestURI, ex)
        return buildResponse(CommonErrorCode.INTERNAL_ERROR, request.requestURI)
    }

    private fun buildResponse(
        errorCode: ErrorCode,
        path: String,
    ): ResponseEntity<ApiResponse<Nothing>> {
        val locale = LocaleContextHolder.getLocale()
        val message =
            messageSource.getMessage(errorCode.code, null, errorCode.message, locale)
                ?: errorCode.message
        return ResponseEntity.status(errorCode.httpStatus).body(
            ApiResponse.error(
                ErrorResponse(
                    code = errorCode.code,
                    message = message,
                    path = path,
                ),
            ),
        )
    }
}
