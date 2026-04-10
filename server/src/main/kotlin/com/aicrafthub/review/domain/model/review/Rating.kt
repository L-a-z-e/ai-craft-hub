package com.aicrafthub.review.domain.model.review

/** 평점 Value Object (1~5) */
@JvmInline
value class Rating(
    val value: Int,
) {
    init {
        require(value in 1..5) { "Rating must be between 1 and 5" }
    }
}
