package com.aicrafthub.lab.adapter.outbound.persistence.harness

import com.aicrafthub.lab.application.port.outbound.harness.HarnessRepository
import com.aicrafthub.lab.domain.model.harness.Harness
import com.aicrafthub.lab.domain.model.harness.HarnessId
import com.aicrafthub.lab.domain.model.harness.HarnessSkillBinding
import com.aicrafthub.lab.domain.model.harness.HarnessStatus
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
        val creatorInternalId = resolveUserInternalId(harness.creatorId) ?: 0L
        val entity = toEntity(harness, creatorInternalId)
        val saved = harnessJpaRepository.save(entity)

        // 스킬 바인딩: 삭제 후 재생성
        harnessSkillJpaRepository.deleteByHarnessId(saved.id)
        harness.skills.forEach { binding ->
            val skillInternalId = resolveSkillInternalId(binding.skillId) ?: 0L
            harnessSkillJpaRepository.save(
                HarnessSkillJpaEntity(
                    harnessId = saved.id,
                    skillId = skillInternalId,
                    orderIndex = binding.orderIndex.toShort(),
                    configuration = jsonMapper.writeValueAsString(binding.configuration),
                ),
            )
        }
        val skills = harnessSkillJpaRepository.findByHarnessIdOrderByOrderIndex(saved.id)
        val creatorPublicId = resolveUserPublicId(saved.creatorId) ?: harness.creatorId
        return toDomain(saved, skills, creatorPublicId)
    }

    override fun findById(id: HarnessId): Harness? {
        val entity = harnessJpaRepository.findByPublicId(id.value) ?: return null
        val skills = harnessSkillJpaRepository.findByHarnessIdOrderByOrderIndex(entity.id)
        val creatorPublicId = resolveUserPublicId(entity.creatorId) ?: return null
        return toDomain(entity, skills, creatorPublicId)
    }

    override fun findByCreatorId(
        creatorId: UUID,
        page: Int,
        size: Int,
    ): List<Harness> {
        val internalCreatorId = resolveUserInternalId(creatorId) ?: return emptyList()
        val sql =
            """
            SELECT h.*, (SELECT COUNT(*) FROM harness_skills hs WHERE hs.harness_id = h.id) AS skill_count
            FROM harnesses h WHERE h.creator_id = ?
            ORDER BY h.updated_at DESC LIMIT ? OFFSET ?
            """.trimIndent()
        return jdbcTemplate.query(sql, { rs, _ ->
            toDomainFromResultSet(rs, creatorId)
        }, internalCreatorId, size, page * size)
    }

    override fun countByCreatorId(creatorId: UUID): Long {
        val internalCreatorId = resolveUserInternalId(creatorId) ?: return 0L
        return jdbcTemplate.queryForObject(
            "SELECT COUNT(*) FROM harnesses WHERE creator_id = ?",
            Long::class.java,
            internalCreatorId,
        ) ?: 0L
    }

    override fun findPublished(
        page: Int,
        size: Int,
    ): List<Harness> {
        val sql =
            """
            SELECT h.*, u.public_id AS creator_public_id,
                   (SELECT COUNT(*) FROM harness_skills hs WHERE hs.harness_id = h.id) AS skill_count
            FROM harnesses h
            JOIN users u ON u.id = h.creator_id
            WHERE h.is_public = TRUE AND h.status = 'PUBLISHED'
            ORDER BY h.updated_at DESC LIMIT ? OFFSET ?
            """.trimIndent()
        return jdbcTemplate.query(sql, { rs, _ ->
            val creatorPublicId = rs.getObject("creator_public_id", UUID::class.java)
            toDomainFromResultSet(rs, creatorPublicId)
        }, size, page * size)
    }

    override fun countPublished(): Long =
        jdbcTemplate.queryForObject(
            "SELECT COUNT(*) FROM harnesses WHERE is_public = TRUE AND status = 'PUBLISHED'",
            Long::class.java,
        ) ?: 0L

    override fun delete(id: HarnessId) {
        val entity = harnessJpaRepository.findByPublicId(id.value) ?: return
        harnessSkillJpaRepository.deleteByHarnessId(entity.id)
        harnessJpaRepository.deleteById(entity.id)
    }

    private fun toEntity(
        harness: Harness,
        creatorInternalId: Long,
    ): HarnessJpaEntity =
        HarnessJpaEntity(
            id = harness.internalId,
            publicId = harness.id.value,
            creatorId = creatorInternalId,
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
        creatorPublicId: UUID,
    ): Harness =
        Harness(
            id = HarnessId(entity.publicId),
            internalId = entity.id,
            creatorId = creatorPublicId,
            name = entity.name,
            description = entity.description,
            isPublic = entity.isPublic,
            status = runCatching { HarnessStatus.valueOf(entity.status) }.getOrDefault(HarnessStatus.DRAFT),
            skills =
                skills.mapNotNull { skill ->
                    val skillPublicId = resolveSkillPublicId(skill.skillId) ?: return@mapNotNull null
                    val config = jsonMapper.readValue(skill.configuration, Map::class.java) as Map<String, Any>
                    HarnessSkillBinding(
                        skillId = skillPublicId,
                        orderIndex = skill.orderIndex.toInt(),
                        configuration = config,
                    )
                },
            createdAt = entity.createdAt,
            updatedAt = entity.updatedAt,
        )

    @Suppress("UNCHECKED_CAST")
    private fun toDomainFromResultSet(
        rs: java.sql.ResultSet,
        creatorPublicId: UUID,
    ): Harness {
        val skillCount = runCatching { rs.getInt("skill_count") }.getOrDefault(0)
        return Harness(
            id = HarnessId(rs.getObject("public_id", UUID::class.java)),
            internalId = rs.getLong("id"),
            creatorId = creatorPublicId,
            name = rs.getString("name"),
            description = rs.getString("description"),
            isPublic = rs.getBoolean("is_public"),
            status = runCatching { HarnessStatus.valueOf(rs.getString("status")) }.getOrDefault(HarnessStatus.DRAFT),
            skills = emptyList(),
            createdAt = rs.getTimestamp("created_at").toInstant(),
            updatedAt = rs.getTimestamp("updated_at").toInstant(),
        )
    }

    /** users.public_id(UUID) → users.id(Long) 조회 */
    private fun resolveUserInternalId(userId: UUID): Long? =
        jdbcTemplate
            .query(
                "SELECT id FROM users WHERE public_id = ?",
                { rs, _ -> rs.getLong("id") },
                userId,
            ).firstOrNull()

    /** users.id(Long) → users.public_id(UUID) 조회 */
    private fun resolveUserPublicId(internalId: Long): UUID? =
        jdbcTemplate
            .query(
                "SELECT public_id FROM users WHERE id = ?",
                { rs, _ -> rs.getObject("public_id", UUID::class.java) },
                internalId,
            ).firstOrNull()

    /** skills.public_id(UUID) → skills.id(Long) 조회 */
    private fun resolveSkillInternalId(skillId: UUID): Long? =
        jdbcTemplate
            .query(
                "SELECT id FROM skills WHERE public_id = ?",
                { rs, _ -> rs.getLong("id") },
                skillId,
            ).firstOrNull()

    /** skills.id(Long) → skills.public_id(UUID) 조회 */
    private fun resolveSkillPublicId(internalId: Long): UUID? =
        jdbcTemplate
            .query(
                "SELECT public_id FROM skills WHERE id = ?",
                { rs, _ -> rs.getObject("public_id", UUID::class.java) },
                internalId,
            ).firstOrNull()
}
