package com.aicrafthub.lab.adapter.outbound.persistence

import com.aicrafthub.lab.application.port.outbound.HarnessRepository
import com.aicrafthub.lab.domain.model.Harness
import com.aicrafthub.lab.domain.model.HarnessId
import com.aicrafthub.lab.domain.model.HarnessSkillBinding
import com.aicrafthub.lab.domain.model.HarnessStatus
import org.springframework.jdbc.core.JdbcTemplate
import org.springframework.stereotype.Repository
import tools.jackson.databind.json.JsonMapper
import java.util.UUID

@Repository
class HarnessRepositoryAdapter(
    private val harnessJpaRepository: HarnessJpaRepository,
    private val harnessSkillJpaRepository: HarnessSkillJpaRepository,
    private val jdbcTemplate: JdbcTemplate,
    private val jsonMapper: JsonMapper,
) : HarnessRepository {
    override fun save(harness: Harness): Harness {
        val entity = toEntity(harness)
        harnessJpaRepository.save(entity)

        // 스킬 바인딩: 삭제 후 재생성
        harnessSkillJpaRepository.deleteByHarnessId(harness.id.value)
        harness.skills.forEach { binding ->
            harnessSkillJpaRepository.save(
                HarnessSkillJpaEntity(
                    harnessId = harness.id.value,
                    skillId = binding.skillId,
                    orderIndex = binding.orderIndex,
                    configuration = jsonMapper.writeValueAsString(binding.configuration),
                ),
            )
        }
        return harness
    }

    override fun findById(id: HarnessId): Harness? {
        val entity = harnessJpaRepository.findById(id.value).orElse(null) ?: return null
        val skills = harnessSkillJpaRepository.findByHarnessIdOrderByOrderIndex(id.value)
        return toDomain(entity, skills)
    }

    override fun findByCreatorId(
        creatorId: UUID,
        page: Int,
        size: Int,
    ): List<Harness> {
        val sql =
            """
            SELECT h.*, (SELECT COUNT(*) FROM harness_skills hs WHERE hs.harness_id = h.id) AS skill_count
            FROM harnesses h WHERE h.creator_id = ?
            ORDER BY h.updated_at DESC LIMIT ? OFFSET ?
            """.trimIndent()
        return jdbcTemplate.query(sql, { rs, _ ->
            toDomainFromResultSet(rs)
        }, creatorId, size, page * size)
    }

    override fun countByCreatorId(creatorId: UUID): Long =
        jdbcTemplate.queryForObject(
            "SELECT COUNT(*) FROM harnesses WHERE creator_id = ?",
            Long::class.java,
            creatorId,
        ) ?: 0L

    override fun findPublished(
        page: Int,
        size: Int,
    ): List<Harness> {
        val sql =
            """
            SELECT h.*, (SELECT COUNT(*) FROM harness_skills hs WHERE hs.harness_id = h.id) AS skill_count
            FROM harnesses h WHERE h.is_public = TRUE AND h.status = 'PUBLISHED'
            ORDER BY h.updated_at DESC LIMIT ? OFFSET ?
            """.trimIndent()
        return jdbcTemplate.query(sql, { rs, _ ->
            toDomainFromResultSet(rs)
        }, size, page * size)
    }

    override fun countPublished(): Long =
        jdbcTemplate.queryForObject(
            "SELECT COUNT(*) FROM harnesses WHERE is_public = TRUE AND status = 'PUBLISHED'",
            Long::class.java,
        ) ?: 0L

    override fun delete(id: HarnessId) {
        harnessJpaRepository.deleteById(id.value)
    }

    private fun toEntity(harness: Harness): HarnessJpaEntity =
        HarnessJpaEntity(
            id = harness.id.value,
            creatorId = harness.creatorId,
            name = harness.name,
            description = harness.description,
            isPublic = harness.isPublic,
            status = harness.status.name,
            createdAt = harness.createdAt,
            updatedAt = harness.updatedAt,
        )

    @Suppress("UNCHECKED_CAST")
    private fun toDomain(
        entity: HarnessJpaEntity,
        skills: List<HarnessSkillJpaEntity>,
    ): Harness =
        Harness(
            id = HarnessId(entity.id),
            creatorId = entity.creatorId,
            name = entity.name,
            description = entity.description,
            isPublic = entity.isPublic,
            status = runCatching { HarnessStatus.valueOf(entity.status) }.getOrDefault(HarnessStatus.DRAFT),
            skills =
                skills.map { skill ->
                    val config = jsonMapper.readValue(skill.configuration, Map::class.java) as Map<String, Any>
                    HarnessSkillBinding(
                        skillId = skill.skillId,
                        orderIndex = skill.orderIndex,
                        configuration = config,
                    )
                },
            createdAt = entity.createdAt,
            updatedAt = entity.updatedAt,
        )

    private fun toDomainFromResultSet(rs: java.sql.ResultSet): Harness {
        val skillCount = runCatching { rs.getInt("skill_count") }.getOrDefault(0)
        // 목록 조회용: skills는 개수만큼 placeholder로 생성 (상세 미로드)
        val placeholderSkills =
            (0 until skillCount).map {
                HarnessSkillBinding(skillId = UUID(0, 0), orderIndex = it)
            }
        return Harness(
            id = HarnessId(rs.getObject("id", UUID::class.java)),
            creatorId = rs.getObject("creator_id", UUID::class.java),
            name = rs.getString("name"),
            description = rs.getString("description"),
            isPublic = rs.getBoolean("is_public"),
            status = runCatching { HarnessStatus.valueOf(rs.getString("status")) }.getOrDefault(HarnessStatus.DRAFT),
            skills = placeholderSkills,
            createdAt = rs.getTimestamp("created_at").toInstant(),
            updatedAt = rs.getTimestamp("updated_at").toInstant(),
        )
    }
}
