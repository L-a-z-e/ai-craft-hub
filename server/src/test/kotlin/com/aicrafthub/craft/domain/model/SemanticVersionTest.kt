package com.aicrafthub.craft.domain.model

import com.aicrafthub.craft.domain.model.shared.BumpType
import com.aicrafthub.craft.domain.model.shared.SemanticVersion
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

@Suppress("NonAsciiCharacters")
@DisplayName("SemanticVersion")
class SemanticVersionTest {
    @Nested
    @DisplayName("파싱")
    inner class Parsing {
        @Test
        fun `should_parse_when_validFormat`() {
            val version = SemanticVersion.of("1.2.3")

            assertEquals(1, version.major)
            assertEquals(2, version.minor)
            assertEquals(3, version.patch)
            assertEquals("1.2.3", version.value)
        }

        @Test
        fun `should_parse_when_zeroVersion`() {
            val version = SemanticVersion.of("0.0.0")

            assertEquals(0, version.major)
            assertEquals(0, version.minor)
            assertEquals(0, version.patch)
        }

        @Test
        fun `should_throw_when_invalidFormat`() {
            assertThrows<IllegalArgumentException> {
                SemanticVersion.of("abc")
            }
        }

        @Test
        fun `should_throw_when_twoPartsOnly`() {
            assertThrows<IllegalArgumentException> {
                SemanticVersion.of("1.2")
            }
        }

        @Test
        fun `should_throw_when_emptyString`() {
            assertThrows<IllegalArgumentException> {
                SemanticVersion.of("")
            }
        }

        @Test
        fun `should_throw_when_negativeNumbers`() {
            assertThrows<IllegalArgumentException> {
                SemanticVersion.of("-1.0.0")
            }
        }
    }

    @Nested
    @DisplayName("Bump")
    inner class Bump {
        @Test
        fun `should_bumpMajor_when_called`() {
            val version = SemanticVersion.of("1.2.3")
            val bumped = version.bumpMajor()

            assertEquals("2.0.0", bumped.value)
        }

        @Test
        fun `should_bumpMinor_when_called`() {
            val version = SemanticVersion.of("1.2.3")
            val bumped = version.bumpMinor()

            assertEquals("1.3.0", bumped.value)
        }

        @Test
        fun `should_bumpPatch_when_called`() {
            val version = SemanticVersion.of("1.2.3")
            val bumped = version.bumpPatch()

            assertEquals("1.2.4", bumped.value)
        }

        @Test
        fun `should_resetMinorAndPatch_when_bumpMajor`() {
            val version = SemanticVersion.of("1.5.9")
            val bumped = version.bumpMajor()

            assertEquals(2, bumped.major)
            assertEquals(0, bumped.minor)
            assertEquals(0, bumped.patch)
        }

        @Test
        fun `should_resetPatch_when_bumpMinor`() {
            val version = SemanticVersion.of("1.2.9")
            val bumped = version.bumpMinor()

            assertEquals(1, bumped.major)
            assertEquals(3, bumped.minor)
            assertEquals(0, bumped.patch)
        }

        @Test
        fun `should_bumpByType_when_calledWithBumpType`() {
            val version = SemanticVersion.of("1.0.0")

            assertEquals("2.0.0", version.bump(BumpType.MAJOR).value)
            assertEquals("1.1.0", version.bump(BumpType.MINOR).value)
            assertEquals("1.0.1", version.bump(BumpType.PATCH).value)
        }
    }

    @Nested
    @DisplayName("비교")
    inner class Comparison {
        @Test
        fun `should_beGreater_when_higherMajor`() {
            val v1 = SemanticVersion.of("2.0.0")
            val v2 = SemanticVersion.of("1.9.9")

            assertTrue(v1 > v2)
        }

        @Test
        fun `should_beGreater_when_higherMinor`() {
            val v1 = SemanticVersion.of("1.3.0")
            val v2 = SemanticVersion.of("1.2.9")

            assertTrue(v1 > v2)
        }

        @Test
        fun `should_beGreater_when_higherPatch`() {
            val v1 = SemanticVersion.of("1.2.4")
            val v2 = SemanticVersion.of("1.2.3")

            assertTrue(v1 > v2)
        }

        @Test
        fun `should_beEqual_when_same`() {
            val v1 = SemanticVersion.of("1.2.3")
            val v2 = SemanticVersion.of("1.2.3")

            assertEquals(0, v1.compareTo(v2))
            assertEquals(v1, v2)
        }

        @Test
        fun `should_beLess_when_lowerMajor`() {
            val v1 = SemanticVersion.of("1.0.0")
            val v2 = SemanticVersion.of("2.0.0")

            assertTrue(v1 < v2)
        }
    }

    @Nested
    @DisplayName("상수")
    inner class Constants {
        @Test
        fun `should_haveCorrectInitialVersion`() {
            assertEquals("0.1.0", SemanticVersion.INITIAL.value)
        }

        @Test
        fun `should_haveCorrectFirstReleaseVersion`() {
            assertEquals("1.0.0", SemanticVersion.FIRST_RELEASE.value)
        }
    }
}
