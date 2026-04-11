package com.aicrafthub.payment.domain.model.shared

import java.math.BigDecimal
import java.math.RoundingMode

/**
 * 금액을 나타내는 값 객체.
 * 음수 금액은 허용하지 않으며, 산술 연산을 지원한다.
 */
@JvmInline
value class Money(
    val value: BigDecimal,
) {
    init {
        require(value >= BigDecimal.ZERO) { "금액은 0 이상이어야 합니다: $value" }
    }

    /**
     * 두 금액을 더한다.
     */
    operator fun plus(other: Money): Money = Money(value.add(other.value))

    /**
     * 금액을 뺀다. 결과가 음수이면 예외가 발생한다.
     */
    operator fun minus(other: Money): Money = Money(value.subtract(other.value))

    /**
     * 금액에 비율을 곱한다. 소수점 이하 반올림 처리.
     */
    operator fun times(rate: BigDecimal): Money {
        val result = value.multiply(rate).setScale(0, RoundingMode.HALF_UP)
        return Money(result)
    }

    /**
     * 양수 금액인지 확인한다.
     */
    fun isPositive(): Boolean = value > BigDecimal.ZERO

    override fun toString(): String = value.toPlainString()

    companion object {
        val ZERO: Money = Money(BigDecimal.ZERO)

        fun of(value: Long): Money = Money(BigDecimal.valueOf(value))

        fun of(value: BigDecimal): Money = Money(value)
    }
}
