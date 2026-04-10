package com.aicrafthub.market.adapter.inbound.web

import com.aicrafthub.common.adapter.inbound.web.dto.ApiResponse
import com.aicrafthub.common.adapter.inbound.web.dto.PageResponse
import com.aicrafthub.market.application.dto.search.AutocompleteResult
import com.aicrafthub.market.application.dto.search.MarketSkillDetailResult
import com.aicrafthub.market.application.dto.search.SearchSkillCommand
import com.aicrafthub.market.application.dto.search.SearchSkillItemResult
import com.aicrafthub.market.application.dto.similar.SimilarSkillItemResult
import com.aicrafthub.market.application.port.inbound.search.SearchSkillUseCase
import com.aicrafthub.market.application.port.inbound.similar.GetSimilarSkillsUseCase
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.Parameter
import io.swagger.v3.oas.annotations.tags.Tag
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController
import java.util.UUID
import io.swagger.v3.oas.annotations.responses.ApiResponse as SwaggerApiResponse

/**
 * 마켓 검색/탐색 API. 인증 불필요.
 */
@Tag(name = "Market", description = "마켓플레이스 검색/탐색 API")
@RestController
@RequestMapping("/api/v1/market/skills")
class MarketController(
    private val searchSkillUseCase: SearchSkillUseCase,
    private val getSimilarSkillsUseCase: GetSimilarSkillsUseCase,
) {
    @Operation(summary = "마켓 스킬 검색", description = "게시된 스킬을 검색/필터/정렬한다. 인증 불필요.")
    @SwaggerApiResponse(responseCode = "200", description = "검색 성공")
    @GetMapping
    fun search(
        @Parameter(description = "검색어 (제목/설명)") @RequestParam(required = false) q: String?,
        @Parameter(description = "카테고리 ID") @RequestParam(required = false) categoryId: UUID?,
        @Parameter(description = "태그 (쉼표 구분)") @RequestParam(required = false) tags: String?,
        @Parameter(description = "라이선스 필터") @RequestParam(required = false) license: String?,
        @Parameter(description = "정렬: newest, popular, top_rated") @RequestParam(defaultValue = "newest") sort: String,
        @Parameter(description = "페이지 (0부터)") @RequestParam(defaultValue = "0") page: Int,
        @Parameter(description = "페이지 크기 (1~100)") @RequestParam(defaultValue = "20") size: Int,
    ): ApiResponse<PageResponse<SearchSkillItemResult>> {
        val command =
            SearchSkillCommand(
                query = q,
                categoryId = categoryId,
                tags = tags?.split(",")?.map { it.trim() }?.filter { it.isNotBlank() } ?: emptyList(),
                license = license,
                sort = sort,
                page = page,
                size = size,
            )
        val result = searchSkillUseCase.search(command)
        return ApiResponse.success(
            PageResponse(
                items = result.items,
                page = result.page,
                size = result.size,
                totalElements = result.totalElements,
                totalPages = result.totalPages,
            ),
        )
    }

    @Operation(summary = "검색 자동완성", description = "스킬 제목 자동완성 제안을 반환한다. 인증 불필요.")
    @SwaggerApiResponse(responseCode = "200", description = "자동완성 성공")
    @GetMapping("/autocomplete")
    fun autocomplete(
        @Parameter(description = "검색어") @RequestParam q: String,
        @Parameter(description = "최대 제안 수 (1~10)") @RequestParam(defaultValue = "5") limit: Int,
    ): ApiResponse<List<AutocompleteResult>> {
        val results = searchSkillUseCase.autocomplete(q, limit)
        return ApiResponse.success(results)
    }

    @Operation(summary = "마켓 스킬 상세", description = "게시된 스킬의 상세 정보를 조회한다. 인증 불필요.")
    @SwaggerApiResponse(responseCode = "200", description = "조회 성공")
    @SwaggerApiResponse(responseCode = "404", description = "게시된 스킬 아님")
    @GetMapping("/{skillId}")
    fun getDetail(
        @PathVariable skillId: UUID,
    ): ApiResponse<MarketSkillDetailResult> {
        val result = searchSkillUseCase.getDetail(skillId)
        return ApiResponse.success(result)
    }

    @Operation(summary = "유사 스킬 추천", description = "PGVector 기반 유사 스킬을 추천한다. 인증 불필요.")
    @SwaggerApiResponse(responseCode = "200", description = "추천 성공")
    @GetMapping("/{skillId}/similar")
    fun getSimilarSkills(
        @PathVariable skillId: UUID,
        @Parameter(description = "추천 개수 (1~20)") @RequestParam(defaultValue = "5") limit: Int,
    ): ApiResponse<List<SimilarSkillItemResult>> {
        val results = getSimilarSkillsUseCase.getSimilarSkills(skillId, limit.coerceIn(1, 20))
        return ApiResponse.success(results)
    }
}
