package com.aicrafthub.craft.domain.model.shared

/**
 * 시맨틱 버전 (major.minor.patch).
 * ADR-0007에 따라 스킬 버전 관리에 사용한다.
 */
@JvmInline
value class SemanticVersion(
    val value: String,
) : Comparable<SemanticVersion> {
    init {
        require(VERSION_REGEX.matches(value)) {
            "유효하지 않은 시맨틱 버전: $value (expected: major.minor.patch)"
        }
    }

    val major: Int get() = parts[0]
    val minor: Int get() = parts[1]
    val patch: Int get() = parts[2]

    private val parts: List<Int>
        get() = value.split(".").map { it.toInt() }

    fun bumpMajor(): SemanticVersion = SemanticVersion("${major + 1}.0.0")

    fun bumpMinor(): SemanticVersion = SemanticVersion("$major.${minor + 1}.0")

    fun bumpPatch(): SemanticVersion = SemanticVersion("$major.$minor.${patch + 1}")

    fun bump(type: BumpType): SemanticVersion =
        when (type) {
            BumpType.MAJOR -> bumpMajor()
            BumpType.MINOR -> bumpMinor()
            BumpType.PATCH -> bumpPatch()
        }

    override fun compareTo(other: SemanticVersion): Int {
        val majorCmp = major.compareTo(other.major)
        if (majorCmp != 0) return majorCmp
        val minorCmp = minor.compareTo(other.minor)
        if (minorCmp != 0) return minorCmp
        return patch.compareTo(other.patch)
    }

    override fun toString(): String = value

    companion object {
        private val VERSION_REGEX = Regex("""^\d+\.\d+\.\d+$""")

        val INITIAL = SemanticVersion("0.1.0")
        val FIRST_RELEASE = SemanticVersion("1.0.0")

        fun of(value: String): SemanticVersion = SemanticVersion(value)
    }
}

enum class BumpType {
    MAJOR,
    MINOR,
    PATCH,
}
