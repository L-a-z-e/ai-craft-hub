package com.aicrafthub

import com.tngtech.archunit.core.importer.ClassFileImporter
import com.tngtech.archunit.core.importer.ImportOption
import com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test

@DisplayName("Architecture Rules")
class ArchitectureTest {
    private val classes =
        ClassFileImporter()
            .withImportOption(ImportOption.DoNotIncludeTests())
            .importPackages("com.aicrafthub")

    @Nested
    @DisplayName("Layer dependency rules")
    inner class LayerDependency {
        @Test
        @DisplayName("should_notAccessAdapter_when_inDomainLayer")
        fun should_notAccessAdapter_when_inDomainLayer() {
            noClasses()
                .that()
                .resideInAPackage("..domain..")
                .should()
                .dependOnClassesThat()
                .resideInAPackage("..adapter..")
                .because("Domain layer must not depend on adapter layer")
                .check(classes)
        }

        @Test
        @DisplayName("should_notAccessApplication_when_inDomainLayer")
        fun should_notAccessApplication_when_inDomainLayer() {
            noClasses()
                .that()
                .resideInAPackage("..domain..")
                .should()
                .dependOnClassesThat()
                .resideInAPackage("..application..")
                .because("Domain layer must not depend on application layer")
                .check(classes)
        }
    }

    @Nested
    @DisplayName("Domain purity rules")
    inner class DomainPurity {
        @Test
        @DisplayName("should_notUseSpringAnnotations_when_inDomainLayer")
        fun should_notUseSpringAnnotations_when_inDomainLayer() {
            noClasses()
                .that()
                .resideInAPackage("..domain..")
                .should()
                .dependOnClassesThat()
                .resideInAPackage("org.springframework..")
                .because("Domain layer must be framework-independent")
                .check(classes)
        }

        @Test
        @DisplayName("should_notUseJpaAnnotations_when_inDomainLayer")
        fun should_notUseJpaAnnotations_when_inDomainLayer() {
            noClasses()
                .that()
                .resideInAPackage("..domain..")
                .should()
                .dependOnClassesThat()
                .resideInAPackage("jakarta.persistence..")
                .because("Domain layer must not use JPA annotations")
                .check(classes)
        }
    }

    @Nested
    @DisplayName("Module boundary rules")
    inner class ModuleBoundary {
        @Test
        @DisplayName("should_notAccessCraft_when_inAuthModule")
        fun should_notAccessCraft_when_inAuthModule() {
            noClasses()
                .that()
                .resideInAPackage("com.aicrafthub.auth..")
                .should()
                .dependOnClassesThat()
                .resideInAPackage("com.aicrafthub.craft..")
                .allowEmptyShould(true)
                .because("Auth module must not directly depend on Craft module")
                .check(classes)
        }

        @Test
        @DisplayName("should_notAccessAuth_when_inCraftModule")
        fun should_notAccessAuth_when_inCraftModule() {
            noClasses()
                .that()
                .resideInAPackage("com.aicrafthub.craft..")
                .should()
                .dependOnClassesThat()
                .resideInAPackage("com.aicrafthub.auth..")
                .allowEmptyShould(true)
                .because("Craft module must not directly depend on Auth module")
                .check(classes)
        }

        @Test
        @DisplayName("should_notAccessMarket_when_inAuthModule")
        fun should_notAccessMarket_when_inAuthModule() {
            noClasses()
                .that()
                .resideInAPackage("com.aicrafthub.auth..")
                .should()
                .dependOnClassesThat()
                .resideInAPackage("com.aicrafthub.market..")
                .allowEmptyShould(true)
                .because("Auth module must not directly depend on Market module")
                .check(classes)
        }

        @Test
        @DisplayName("should_notAccessReview_when_inAuthModule")
        fun should_notAccessReview_when_inAuthModule() {
            noClasses()
                .that()
                .resideInAPackage("com.aicrafthub.auth..")
                .should()
                .dependOnClassesThat()
                .resideInAPackage("com.aicrafthub.review..")
                .allowEmptyShould(true)
                .because("Auth module must not directly depend on Review module")
                .check(classes)
        }
    }
}
