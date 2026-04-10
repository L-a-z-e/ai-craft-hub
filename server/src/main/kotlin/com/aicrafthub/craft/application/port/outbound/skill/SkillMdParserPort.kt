package com.aicrafthub.craft.application.port.outbound.skill

import com.aicrafthub.craft.application.dto.skill.SkillMdParseResult
import com.aicrafthub.craft.domain.model.component.SkillComponent
import com.aicrafthub.craft.domain.model.skill.Skill

/**
 * SKILL.md 파서 포트. 파싱/생성 Adapter가 구현한다.
 *
 * @throws com.aicrafthub.craft.domain.exception.SkillMdParseException 파싱 실패 시
 */
interface SkillMdParserPort {
    /**
     * SKILL.md 텍스트를 파싱하여 메타데이터와 컴포넌트를 추출한다.
     */
    fun parse(content: String): SkillMdParseResult

    /**
     * 스킬과 컴포넌트로부터 SKILL.md 텍스트를 생성한다.
     */
    fun generate(
        skill: Skill,
        components: List<SkillComponent>,
    ): String
}
