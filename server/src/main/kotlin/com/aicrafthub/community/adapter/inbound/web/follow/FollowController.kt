package com.aicrafthub.community.adapter.inbound.web.follow

import com.aicrafthub.common.adapter.inbound.web.dto.ApiResponse
import com.aicrafthub.common.adapter.inbound.web.dto.PageResponse
import com.aicrafthub.community.application.dto.feed.FeedSkillResult
import com.aicrafthub.community.application.dto.shared.FollowStatusResult
import com.aicrafthub.community.application.dto.shared.FollowUserResult
import com.aicrafthub.community.application.port.inbound.feed.GetFollowFeedUseCase
import com.aicrafthub.community.application.port.inbound.follow.FollowUseCase
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.Parameter
import io.swagger.v3.oas.annotations.tags.Tag
import org.springframework.http.HttpStatus
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestController
import java.util.UUID
import io.swagger.v3.oas.annotations.responses.ApiResponse as SwaggerApiResponse

@Tag(name = "Community", description = "커뮤니티 팔로우/피드 API")
@RestController
@RequestMapping("/api/v1/community")
class FollowController(
    private val followUseCase: FollowUseCase,
    private val feedUseCase: GetFollowFeedUseCase,
) {
    @Operation(summary = "팔로우", description = "사용자를 팔로우한다.")
    @SwaggerApiResponse(responseCode = "201", description = "팔로우 성공")
    @PostMapping("/follows/{userId}")
    @ResponseStatus(HttpStatus.CREATED)
    fun follow(
        @AuthenticationPrincipal currentUserId: UUID,
        @PathVariable userId: UUID,
    ): ApiResponse<Nothing> {
        followUseCase.follow(currentUserId, userId)
        return ApiResponse.success()
    }

    @Operation(summary = "언팔로우", description = "사용자를 언팔로우한다.")
    @SwaggerApiResponse(responseCode = "204", description = "언팔로우 성공")
    @DeleteMapping("/follows/{userId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    fun unfollow(
        @AuthenticationPrincipal currentUserId: UUID,
        @PathVariable userId: UUID,
    ) {
        followUseCase.unfollow(currentUserId, userId)
    }

    @Operation(summary = "팔로우 상태 조회", description = "대상 사용자에 대한 팔로우 상태를 조회한다.")
    @SwaggerApiResponse(responseCode = "200", description = "조회 성공")
    @GetMapping("/follows/{userId}/status")
    fun getFollowStatus(
        @AuthenticationPrincipal currentUserId: UUID,
        @PathVariable userId: UUID,
    ): ApiResponse<FollowStatusResult> {
        val status = followUseCase.getStatus(currentUserId, userId)
        return ApiResponse.success(status)
    }

    @Operation(summary = "내가 팔로우하는 사용자 목록", description = "현재 사용자가 팔로우하는 사용자 목록을 반환한다.")
    @SwaggerApiResponse(responseCode = "200", description = "조회 성공")
    @GetMapping("/follows/following")
    fun getFollowing(
        @AuthenticationPrincipal currentUserId: UUID,
        @Parameter(description = "페이지") @RequestParam(defaultValue = "0") page: Int,
        @Parameter(description = "페이지 크기") @RequestParam(defaultValue = "20") size: Int,
    ): ApiResponse<PageResponse<FollowUserResult>> {
        val result = followUseCase.getFollowingPage(currentUserId, page, size)
        return ApiResponse.success(
            PageResponse(
                items = result.items,
                page = page,
                size = size,
                totalElements = result.totalElements,
                totalPages = result.totalPages,
            ),
        )
    }

    @Operation(summary = "내 팔로워 목록", description = "현재 사용자의 팔로워 목록을 반환한다.")
    @SwaggerApiResponse(responseCode = "200", description = "조회 성공")
    @GetMapping("/follows/followers")
    fun getFollowers(
        @AuthenticationPrincipal currentUserId: UUID,
        @Parameter(description = "페이지") @RequestParam(defaultValue = "0") page: Int,
        @Parameter(description = "페이지 크기") @RequestParam(defaultValue = "20") size: Int,
    ): ApiResponse<PageResponse<FollowUserResult>> {
        val result = followUseCase.getFollowersPage(currentUserId, page, size)
        return ApiResponse.success(
            PageResponse(
                items = result.items,
                page = page,
                size = size,
                totalElements = result.totalElements,
                totalPages = result.totalPages,
            ),
        )
    }

    @Operation(summary = "팔로우 피드", description = "팔로우한 창작자의 최신 스킬을 반환한다.")
    @SwaggerApiResponse(responseCode = "200", description = "조회 성공")
    @GetMapping("/feed")
    fun getFeed(
        @AuthenticationPrincipal currentUserId: UUID,
        @Parameter(description = "페이지") @RequestParam(defaultValue = "0") page: Int,
        @Parameter(description = "페이지 크기") @RequestParam(defaultValue = "20") size: Int,
    ): ApiResponse<PageResponse<FeedSkillResult>> {
        val result = feedUseCase.getFeed(currentUserId, page, size)
        return ApiResponse.success(
            PageResponse(
                items = result.items,
                page = page,
                size = size,
                totalElements = result.totalElements,
                totalPages = result.totalPages,
            ),
        )
    }
}
