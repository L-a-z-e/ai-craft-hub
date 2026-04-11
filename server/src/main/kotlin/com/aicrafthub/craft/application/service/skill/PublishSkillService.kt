package com.aicrafthub.craft.application.service.skill

import com.aicrafthub.common.adapter.config.CacheConfig
import com.aicrafthub.common.domain.event.SkillIndexEvent
import com.aicrafthub.craft.application.dto.skill.PublishSkillCommand
import com.aicrafthub.craft.application.dto.skill.SkillResult
import com.aicrafthub.craft.application.port.inbound.skill.PublishSkillUseCase
import com.aicrafthub.craft.application.port.outbound.component.SkillComponentRepository
import com.aicrafthub.craft.application.port.outbound.skill.SkillRepository
import com.aicrafthub.craft.application.port.outbound.version.SkillVersionRepository
import com.aicrafthub.craft.domain.event.EventComponentData
import com.aicrafthub.craft.domain.event.SkillPublishedEvent
import com.aicrafthub.craft.domain.exception.SkillNotFoundException
import com.aicrafthub.craft.domain.exception.SkillPermissionDeniedException
import com.aicrafthub.craft.domain.model.shared.BumpType
import com.aicrafthub.craft.domain.model.shared.SkillId
import com.aicrafthub.craft.domain.model.shared.SkillStatus
import com.aicrafthub.craft.domain.model.version.SkillVersion
import com.aicrafthub.craft.domain.service.QualityValidationService
import com.aicrafthub.craft.domain.service.SkillDomainService
import org.springframework.cache.annotation.CacheEvict
import org.springframework.cache.annotation.Caching
import org.springframework.context.ApplicationEventPublisher
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.util.UUID

/**
 * 스킬 게시 서비스.
 *
 * 상태 전이, 게시 요구사항, 품질 검증 후 게시한다.
 * 첫 게시 시 1.0.0, 이후 게시 시 patch 자동 증가.
 */
@Service
@Transactional
class PublishSkillService(
    private val skillRepository: SkillRepository,
    private val skillComponentRepository: SkillComponentRepository,
    private val skillVersionRepository: SkillVersionRepository,
    private val skillDomainService: SkillDomainService,
    private val qualityValidationService: QualityValidationService,
    private val eventPublisher: ApplicationEventPublisher,
) : PublishSkillUseCase {
    @Caching(
        evict = [
            CacheEvict(cacheNames = [CacheConfig.SKILL_DETAIL], key = "#command.skillId"),
            CacheEvict(cacheNames = [CacheConfig.SIMILAR_SKILLS], allEntries = true),
        ],
    )
    override fun publish(
        command: PublishSkillCommand,
        authorId: UUID,
    ): SkillResult {
        val skillId = SkillId(command.skillId)
        val skill =
            skillRepository.findById(skillId)
                ?: throw SkillNotFoundException(skillId.toString())

        if (skill.authorId != authorId) {
            throw SkillPermissionDeniedException(skillId.toString())
        }

        val components = skillComponentRepository.findBySkillId(skillId)

        // 도메인 검증
        skillDomainService.validateStatusTransition(skill.status, SkillStatus.PUBLISHED)
        skillDomainService.validatePublishRequirements(skill, components)
        val qualityScore = qualityValidationService.validateBasicQuality(skill, components)

        // 버전 결정: 첫 게시(0.x.x) -> 1.0.0, 이후 -> patch bump
        val isFirstPublish = skill.version.major == 0
        val publishedSkill =
            if (isFirstPublish) {
                skill.setFirstReleaseVersion()
            } else {
                skill.bumpVersion(BumpType.PATCH)
            }

        val finalSkill =
            publishedSkill
                .publish()
                .updateQualityScore(qualityScore)
        val savedSkill = skillRepository.save(finalSkill)

        // 버전 스냅샷 생성
        val versionSnapshot =
            SkillVersion.create(
                skillId = savedSkill.id,
                version = savedSkill.version,
                content = savedSkill.skillMd ?: "",
                changelog = if (isFirstPublish) "첫 게시" else null,
            )
        skillVersionRepository.save(versionSnapshot)

        // 비동기 AI 품질 분석 + 임베딩 생성 이벤트 발행
        eventPublisher.publishEvent(
            SkillPublishedEvent(
                skillId = savedSkill.id.value,
                title = savedSkill.title,
                description = savedSkill.description,
                components = components.map { EventComponentData(type = it.type.name, content = it.content) },
                tags = savedSkill.tags,
                skillMd = savedSkill.skillMd,
            ),
        )

        // 검색 인덱스 갱신 이벤트
        eventPublisher.publishEvent(
            SkillIndexEvent(
                skillId = savedSkill.id.value,
                action = SkillIndexEvent.Action.INDEX,
            ),
        )

        return SkillResult.from(savedSkill, components)
    }
}
