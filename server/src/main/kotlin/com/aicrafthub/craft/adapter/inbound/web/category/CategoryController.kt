package com.aicrafthub.craft.adapter.inbound.web.category

import com.aicrafthub.common.adapter.inbound.web.dto.ApiResponse
import com.aicrafthub.craft.adapter.inbound.web.skill.CategoryResponse
import com.aicrafthub.craft.application.port.outbound.category.CategoryRepository
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.tags.Tag
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import io.swagger.v3.oas.annotations.responses.ApiResponse as SwaggerApiResponse

/**
 * 카테고리 조회 API.
 */
@Tag(name = "Categories", description = "카테고리 API")
@RestController
@RequestMapping("/api/v1/categories")
class CategoryController(
    private val categoryRepository: CategoryRepository,
) {
    @Operation(summary = "카테고리 목록 조회", description = "모든 카테고리를 조회한다. 인증 불필요.")
    @SwaggerApiResponse(responseCode = "200", description = "조회 성공")
    @GetMapping
    fun getAllCategories(): ApiResponse<List<CategoryResponse>> {
        val categories =
            categoryRepository
                .findAll()
                .map { CategoryResponse.from(it) }
        return ApiResponse.success(categories)
    }
}
