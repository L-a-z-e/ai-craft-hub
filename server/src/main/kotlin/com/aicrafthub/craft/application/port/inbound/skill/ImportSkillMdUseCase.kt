package com.aicrafthub.craft.application.port.inbound.skill

import com.aicrafthub.craft.application.dto.skill.ImportSkillMdCommand
import com.aicrafthub.craft.application.dto.skill.SkillResult
import java.util.UUID

/**
 * SKILL.md 파일을 임포트하여 새 스킬을 생성한다.
 *
 * 파싱된 메타데이터와 컴포넌트로 스킬과 컴포넌트를 자동 생성한다.
 *
 * @throws com.aicrafthub.craft.domain.exception.SkillMdParseException 파싱 실패 시
 */
interface ImportSkillMdUseCase {
    fun importSkillMd(
        command: ImportSkillMdCommand,
        authorId: UUID,
    ): SkillResult
}
