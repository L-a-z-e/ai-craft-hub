package com.aicrafthub

import com.tngtech.archunit.core.importer.ClassFileImporter
import com.tngtech.archunit.core.importer.ImportOption
import com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.CsvSource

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
        fun `should_notAccessAdapter_when_inDomainLayer`() {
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
        fun `should_notAccessApplication_when_inDomainLayer`() {
            noClasses()
                .that()
                .resideInAPackage("..domain..")
                .should()
                .dependOnClassesThat()
                .resideInAPackage("..application..")
                .because("Domain layer must not depend on application layer")
                .check(classes)
        }

        @Test
        fun `should_notAccessAdapter_when_inApplicationLayer`() {
            noClasses()
                .that()
                .resideInAPackage("..application..")
                .should()
                .dependOnClassesThat()
                .resideInAPackage("..adapter..")
                .because("Application layer must not depend on adapter layer")
                .check(classes)
        }
    }

    @Nested
    @DisplayName("Domain purity rules")
    inner class DomainPurity {
        @Test
        fun `should_notUseSpringAnnotations_when_inDomainLayer`() {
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
        fun `should_notUseJpaAnnotations_when_inDomainLayer`() {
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
        fun `should_notAccessCraft_when_inAuthModule`() {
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
        fun `should_notAccessAuth_when_inCraftModule`() {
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
        fun `should_notAccessMarket_when_inAuthModule`() {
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
        fun `should_notAccessReview_when_inAuthModule`() {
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

        @Test
        fun `should_notAccessCraftOrReview_when_inMarketModule`() {
            noClasses()
                .that()
                .resideInAPackage("com.aicrafthub.market..")
                .should()
                .dependOnClassesThat()
                .resideInAnyPackage("com.aicrafthub.craft..", "com.aicrafthub.review..")
                .allowEmptyShould(true)
                .because("Market module must not directly depend on Craft or Review modules")
                .check(classes)
        }

        @Test
        fun `should_notAccessCraftOrMarket_when_inReviewModule`() {
            noClasses()
                .that()
                .resideInAPackage("com.aicrafthub.review..")
                .should()
                .dependOnClassesThat()
                .resideInAnyPackage("com.aicrafthub.craft..", "com.aicrafthub.market..")
                .allowEmptyShould(true)
                .because("Review module must not directly depend on Craft or Market modules")
                .check(classes)
        }

        @Test
        fun `should_notAccessMarketOrReview_when_inCraftModule`() {
            noClasses()
                .that()
                .resideInAPackage("com.aicrafthub.craft..")
                .should()
                .dependOnClassesThat()
                .resideInAnyPackage("com.aicrafthub.market..", "com.aicrafthub.review..")
                .allowEmptyShould(true)
                .because("Craft module must not directly depend on Market or Review modules")
                .check(classes)
        }

        @Test
        fun `should_notAccessOtherModules_when_inPaymentModule`() {
            noClasses()
                .that()
                .resideInAPackage("com.aicrafthub.payment..")
                .should()
                .dependOnClassesThat()
                .resideInAnyPackage(
                    "com.aicrafthub.auth..",
                    "com.aicrafthub.craft..",
                    "com.aicrafthub.market..",
                    "com.aicrafthub.review..",
                ).allowEmptyShould(true)
                .because("Payment module must not directly depend on other domain modules")
                .check(classes)
        }

        @Test
        fun `should_notAccessPayment_when_inOtherModules`() {
            noClasses()
                .that()
                .resideInAnyPackage(
                    "com.aicrafthub.auth..",
                    "com.aicrafthub.craft..",
                    "com.aicrafthub.market..",
                    "com.aicrafthub.review..",
                ).should()
                .dependOnClassesThat()
                .resideInAPackage("com.aicrafthub.payment..")
                .allowEmptyShould(true)
                .because("Other modules must not directly depend on Payment module")
                .check(classes)
        }

        @Test
        fun `should_notAccessOtherModules_when_inNotificationModule`() {
            noClasses()
                .that()
                .resideInAPackage("com.aicrafthub.notification..")
                .should()
                .dependOnClassesThat()
                .resideInAnyPackage(
                    "com.aicrafthub.auth..",
                    "com.aicrafthub.craft..",
                    "com.aicrafthub.market..",
                    "com.aicrafthub.review..",
                    "com.aicrafthub.payment..",
                ).allowEmptyShould(true)
                .because("Notification module must not directly depend on other domain modules")
                .check(classes)
        }

        @Test
        fun `should_notAccessNotification_when_inOtherModules`() {
            noClasses()
                .that()
                .resideInAnyPackage(
                    "com.aicrafthub.auth..",
                    "com.aicrafthub.craft..",
                    "com.aicrafthub.market..",
                    "com.aicrafthub.review..",
                    "com.aicrafthub.payment..",
                ).should()
                .dependOnClassesThat()
                .resideInAPackage("com.aicrafthub.notification..")
                .allowEmptyShould(true)
                .because("Other modules must not directly depend on Notification module")
                .check(classes)
        }

        @Test
        fun `should_notAccessOtherModules_when_inSubscriptionModule`() {
            noClasses()
                .that()
                .resideInAPackage("com.aicrafthub.subscription..")
                .should()
                .dependOnClassesThat()
                .resideInAnyPackage(
                    "com.aicrafthub.auth..",
                    "com.aicrafthub.craft..",
                    "com.aicrafthub.market..",
                    "com.aicrafthub.review..",
                    "com.aicrafthub.payment..",
                    "com.aicrafthub.notification..",
                ).allowEmptyShould(true)
                .because("Subscription module must not directly depend on other domain modules")
                .check(classes)
        }

        @Test
        fun `should_notAccessSubscription_when_inOtherModules`() {
            noClasses()
                .that()
                .resideInAnyPackage(
                    "com.aicrafthub.auth..",
                    "com.aicrafthub.craft..",
                    "com.aicrafthub.market..",
                    "com.aicrafthub.review..",
                    "com.aicrafthub.payment..",
                    "com.aicrafthub.notification..",
                ).should()
                .dependOnClassesThat()
                .resideInAPackage("com.aicrafthub.subscription..")
                .allowEmptyShould(true)
                .because("Other modules must not directly depend on Subscription module")
                .check(classes)
        }

        @Test
        fun `should_notAccessOtherModules_when_inCommunityModule`() {
            noClasses()
                .that()
                .resideInAPackage("com.aicrafthub.community..")
                .should()
                .dependOnClassesThat()
                .resideInAnyPackage(
                    "com.aicrafthub.auth..",
                    "com.aicrafthub.craft..",
                    "com.aicrafthub.market..",
                    "com.aicrafthub.review..",
                    "com.aicrafthub.payment..",
                    "com.aicrafthub.notification..",
                    "com.aicrafthub.subscription..",
                ).allowEmptyShould(true)
                .because("Community module must not directly depend on other domain modules")
                .check(classes)
        }

        @Test
        fun `should_notAccessCommunity_when_inOtherModules`() {
            noClasses()
                .that()
                .resideInAnyPackage(
                    "com.aicrafthub.auth..",
                    "com.aicrafthub.craft..",
                    "com.aicrafthub.market..",
                    "com.aicrafthub.review..",
                    "com.aicrafthub.payment..",
                    "com.aicrafthub.notification..",
                    "com.aicrafthub.subscription..",
                ).should()
                .dependOnClassesThat()
                .resideInAPackage("com.aicrafthub.community..")
                .allowEmptyShould(true)
                .because("Other modules must not directly depend on Community module")
                .check(classes)
        }

        @Test
        fun `should_notAccessOtherModules_when_inLabModule`() {
            noClasses()
                .that()
                .resideInAPackage("com.aicrafthub.lab..")
                .should()
                .dependOnClassesThat()
                .resideInAnyPackage(
                    "com.aicrafthub.auth..",
                    "com.aicrafthub.craft..",
                    "com.aicrafthub.market..",
                    "com.aicrafthub.review..",
                    "com.aicrafthub.payment..",
                    "com.aicrafthub.notification..",
                    "com.aicrafthub.subscription..",
                    "com.aicrafthub.community..",
                ).allowEmptyShould(true)
                .because("Lab module must not directly depend on other domain modules")
                .check(classes)
        }

        @Test
        fun `should_notAccessLab_when_inOtherModules`() {
            noClasses()
                .that()
                .resideInAnyPackage(
                    "com.aicrafthub.auth..",
                    "com.aicrafthub.craft..",
                    "com.aicrafthub.market..",
                    "com.aicrafthub.review..",
                    "com.aicrafthub.payment..",
                    "com.aicrafthub.notification..",
                    "com.aicrafthub.subscription..",
                    "com.aicrafthub.community..",
                ).should()
                .dependOnClassesThat()
                .resideInAPackage("com.aicrafthub.lab..")
                .allowEmptyShould(true)
                .because("Other modules must not directly depend on Lab module")
                .check(classes)
        }

        // R2-1: RBAC 도입 이후 subscription 모듈이 common.application.port를 통해 auth와 통신한다.
        // subscription → auth 직접 의존은 금지. common 경유만 허용.
        @Test
        fun `should_notAccessAuthDomain_when_inSubscriptionAdapter`() {
            noClasses()
                .that()
                .resideInAPackage("com.aicrafthub.subscription.adapter..")
                .should()
                .dependOnClassesThat()
                .resideInAPackage("com.aicrafthub.auth..")
                .allowEmptyShould(true)
                .because("Subscription adapter must not directly depend on Auth module — use common port")
                .check(classes)
        }

        // R2-1: auth.application.port.outbound는 common.application.port.SubscriptionTierPort를 사용한다.
        // auth 모듈이 subscription 모듈에 직접 의존하지 않는다.
        @Test
        fun `should_notAccessSubscriptionDomain_when_inAuthModule`() {
            noClasses()
                .that()
                .resideInAPackage("com.aicrafthub.auth..")
                .should()
                .dependOnClassesThat()
                .resideInAPackage("com.aicrafthub.subscription..")
                .allowEmptyShould(true)
                .because("Auth module must not directly depend on Subscription module — use common port")
                .check(classes)
        }

        @Test
        fun `should_notAccessDomainModules_when_inCommonModule`() {
            noClasses()
                .that()
                .resideInAPackage("com.aicrafthub.common..")
                .should()
                .dependOnClassesThat()
                .resideInAnyPackage(
                    "com.aicrafthub.auth..",
                    "com.aicrafthub.craft..",
                    "com.aicrafthub.market..",
                    "com.aicrafthub.review..",
                    "com.aicrafthub.payment..",
                    "com.aicrafthub.notification..",
                    "com.aicrafthub.subscription..",
                    "com.aicrafthub.community..",
                    "com.aicrafthub.lab..",
                ).because("Common module must not depend on any domain module")
                .check(classes)
        }
    }

    @Nested
    @DisplayName("Sub-concept boundary rules (craft)")
    inner class CraftSubConceptBoundary {
        // Rule A: craft domain model sub-concept 간 직접 의존 금지 (shared 예외)
        // skill/version/component/category 는 서로 직접 참조 불가. 공유 타입은 shared/ 경유
        @ParameterizedTest(name = "{0} must not depend on {1}")
        @CsvSource(
            "..craft.domain.model.skill..,..craft.domain.model.version..",
            "..craft.domain.model.skill..,..craft.domain.model.component..",
            "..craft.domain.model.skill..,..craft.domain.model.category..",
            "..craft.domain.model.version..,..craft.domain.model.skill..",
            "..craft.domain.model.version..,..craft.domain.model.component..",
            "..craft.domain.model.version..,..craft.domain.model.category..",
            "..craft.domain.model.component..,..craft.domain.model.skill..",
            "..craft.domain.model.component..,..craft.domain.model.version..",
            "..craft.domain.model.component..,..craft.domain.model.category..",
            "..craft.domain.model.category..,..craft.domain.model.skill..",
            "..craft.domain.model.category..,..craft.domain.model.version..",
            "..craft.domain.model.category..,..craft.domain.model.component..",
        )
        fun `should_notDependOnEachOther_when_inDifferentSubConcepts_ofCraftDomainModel`(
            fromPackage: String,
            toPackage: String,
        ) {
            noClasses()
                .that()
                .resideInAPackage(fromPackage)
                .should()
                .dependOnClassesThat()
                .resideInAPackage(toPackage)
                .allowEmptyShould(true)
                .because("Craft sub-concepts must go through shared/ — direct cross-concept import is forbidden")
                .check(classes)
        }

        // Rule B: craft domain.model.shared 는 같은 모듈의 다른 sub-concept 참조 금지 (의존 방향 역전 방지)
        @Test
        fun `should_notDependOnOtherSubConcepts_when_inCraftSharedSubdirectory`() {
            noClasses()
                .that()
                .resideInAPackage("..craft.domain.model.shared..")
                .should()
                .dependOnClassesThat()
                .resideInAnyPackage(
                    "..craft.domain.model.skill..",
                    "..craft.domain.model.version..",
                    "..craft.domain.model.component..",
                    "..craft.domain.model.category..",
                ).allowEmptyShould(true)
                .because("craft shared/ is the bottom of dependency — must not depend on other sub-concepts")
                .check(classes)
        }
    }

    @Nested
    @DisplayName("Sub-concept boundary rules (market)")
    inner class MarketSubConceptBoundary {
        // Rule A: market domain/model은 search 단일 sub-concept이라 cross-reference 불가능 → Rule A 불필요

        // Rule B: market domain.model.shared 는 같은 모듈의 다른 sub-concept 참조 금지 (의존 방향 역전 방지)
        @Test
        fun `should_notDependOnOtherSubConcepts_when_inMarketSharedSubdirectory`() {
            noClasses()
                .that()
                .resideInAPackage("..market.domain.model.shared..")
                .should()
                .dependOnClassesThat()
                .resideInAnyPackage(
                    "..market.domain.model.search..",
                ).allowEmptyShould(true)
                .because("market shared/ is the bottom of dependency — must not depend on other sub-concepts")
                .check(classes)
        }
    }

    @Nested
    @DisplayName("Sub-concept boundary rules (review)")
    inner class ReviewSubConceptBoundary {
        // Rule A: review domain model sub-concept 간 직접 의존 금지 (shared 예외)
        // review/report/usage 는 서로 직접 참조 불가. 공유 타입은 shared/ 경유
        @ParameterizedTest(name = "{0} must not depend on {1}")
        @CsvSource(
            "..review.domain.model.review..,..review.domain.model.report..",
            "..review.domain.model.review..,..review.domain.model.usage..",
            "..review.domain.model.report..,..review.domain.model.review..",
            "..review.domain.model.report..,..review.domain.model.usage..",
            "..review.domain.model.usage..,..review.domain.model.review..",
            "..review.domain.model.usage..,..review.domain.model.report..",
        )
        fun `should_notDependOnEachOther_when_inDifferentSubConcepts_ofReviewModule`(
            fromPackage: String,
            toPackage: String,
        ) {
            noClasses()
                .that()
                .resideInAPackage(fromPackage)
                .should()
                .dependOnClassesThat()
                .resideInAPackage(toPackage)
                .allowEmptyShould(true)
                .because("Review sub-concepts must go through shared/")
                .check(classes)
        }

        // Rule B: review domain.model.shared 는 같은 모듈의 다른 sub-concept 참조 금지 (의존 방향 역전 방지)
        @Test
        fun `should_notDependOnOtherSubConcepts_when_inReviewSharedSubdirectory`() {
            noClasses()
                .that()
                .resideInAPackage("..review.domain.model.shared..")
                .should()
                .dependOnClassesThat()
                .resideInAnyPackage(
                    "..review.domain.model.review..",
                    "..review.domain.model.report..",
                    "..review.domain.model.usage..",
                ).allowEmptyShould(true)
                .because("review shared/ is the bottom of dependency — must not depend on other sub-concepts")
                .check(classes)
        }
    }

    @Nested
    @DisplayName("Sub-concept boundary rules (auth)")
    inner class SubConceptBoundary {
        // Rule A: auth domain model sub-concept 간 직접 의존 금지 (shared 예외)
        // user/oauth/session 은 서로 직접 참조 불가. 공유 타입은 shared/ 경유
        @ParameterizedTest(name = "{0} must not depend on {1}")
        @CsvSource(
            "..auth.domain.model.user..,..auth.domain.model.oauth..",
            "..auth.domain.model.user..,..auth.domain.model.session..",
            "..auth.domain.model.oauth..,..auth.domain.model.user..",
            "..auth.domain.model.oauth..,..auth.domain.model.session..",
            "..auth.domain.model.session..,..auth.domain.model.user..",
            "..auth.domain.model.session..,..auth.domain.model.oauth..",
        )
        fun `should_notDependOnEachOther_when_inDifferentSubConcepts_ofDomainModel`(
            fromPackage: String,
            toPackage: String,
        ) {
            noClasses()
                .that()
                .resideInAPackage(fromPackage)
                .should()
                .dependOnClassesThat()
                .resideInAPackage(toPackage)
                .allowEmptyShould(true)
                .because("Sub-concepts must go through shared/ — direct cross-concept import is forbidden")
                .check(classes)
        }

        // Rule B: shared 는 같은 모듈의 다른 sub-concept 참조 금지 (의존 방향 역전 방지)
        @Test
        fun `should_notDependOnOtherSubConcepts_when_inSharedSubdirectory`() {
            noClasses()
                .that()
                .resideInAPackage("..auth.domain.model.shared..")
                .should()
                .dependOnClassesThat()
                .resideInAnyPackage(
                    "..auth.domain.model.user..",
                    "..auth.domain.model.oauth..",
                    "..auth.domain.model.session..",
                ).allowEmptyShould(true)
                .because("shared/ is the bottom of dependency — must not depend on other sub-concepts")
                .check(classes)
        }
    }

    @Nested
    @DisplayName("Sub-concept boundary rules (payment)")
    inner class PaymentSubConceptBoundary {
        // Rule A: payment domain model sub-concept 간 직접 의존 금지 (shared 예외)
        // payment/purchase/settlement 는 서로 직접 참조 불가. 공유 타입은 shared/ 경유
        @ParameterizedTest(name = "{0} must not depend on {1}")
        @CsvSource(
            "..payment.domain.model.payment..,..payment.domain.model.purchase..",
            "..payment.domain.model.payment..,..payment.domain.model.settlement..",
            "..payment.domain.model.purchase..,..payment.domain.model.payment..",
            "..payment.domain.model.purchase..,..payment.domain.model.settlement..",
            "..payment.domain.model.settlement..,..payment.domain.model.payment..",
            "..payment.domain.model.settlement..,..payment.domain.model.purchase..",
        )
        fun `should_notDependOnEachOther_when_inDifferentSubConcepts_ofPaymentDomainModel`(
            fromPackage: String,
            toPackage: String,
        ) {
            noClasses()
                .that()
                .resideInAPackage(fromPackage)
                .should()
                .dependOnClassesThat()
                .resideInAPackage(toPackage)
                .allowEmptyShould(true)
                .because("Payment sub-concepts must go through shared/ — direct cross-concept import is forbidden")
                .check(classes)
        }

        // Rule B: payment domain.model.shared 는 같은 모듈의 다른 sub-concept 참조 금지 (의존 방향 역전 방지)
        @Test
        fun `should_notDependOnOtherSubConcepts_when_inPaymentSharedSubdirectory`() {
            noClasses()
                .that()
                .resideInAPackage("..payment.domain.model.shared..")
                .should()
                .dependOnClassesThat()
                .resideInAnyPackage(
                    "..payment.domain.model.payment..",
                    "..payment.domain.model.purchase..",
                    "..payment.domain.model.settlement..",
                ).allowEmptyShould(true)
                .because("payment shared/ is the bottom of dependency — must not depend on other sub-concepts")
                .check(classes)
        }
    }

    @Nested
    @DisplayName("Sub-concept boundary rules (notification)")
    inner class NotificationSubConceptBoundary {
        // Rule A: notification domain model sub-concept 간 직접 의존 금지 (shared 예외)
        // notification ↔ devicetoken 2쌍 (emailverification은 domain.model 없으므로 제외)
        @ParameterizedTest(name = "{0} must not depend on {1}")
        @CsvSource(
            "..notification.domain.model.notification..,..notification.domain.model.devicetoken..",
            "..notification.domain.model.devicetoken..,..notification.domain.model.notification..",
        )
        fun `should_notDependOnEachOther_when_inDifferentSubConcepts_ofNotificationDomainModel`(
            fromPackage: String,
            toPackage: String,
        ) {
            noClasses()
                .that()
                .resideInAPackage(fromPackage)
                .should()
                .dependOnClassesThat()
                .resideInAPackage(toPackage)
                .allowEmptyShould(true)
                .because("Notification sub-concepts must go through shared/ — direct cross-concept import is forbidden")
                .check(classes)
        }

        // Rule B: notification domain.model.shared 는 같은 모듈의 다른 sub-concept 참조 금지 (의존 방향 역전 방지)
        @Test
        fun `should_notDependOnOtherSubConcepts_when_inNotificationSharedSubdirectory`() {
            noClasses()
                .that()
                .resideInAPackage("..notification.domain.model.shared..")
                .should()
                .dependOnClassesThat()
                .resideInAnyPackage(
                    "..notification.domain.model.notification..",
                    "..notification.domain.model.devicetoken..",
                ).allowEmptyShould(true)
                .because("notification shared/ is the bottom of dependency — must not depend on other sub-concepts")
                .check(classes)
        }
    }

    @Nested
    @DisplayName("Sub-concept boundary rules (subscription)")
    inner class SubscriptionSubConceptBoundary {
        // Rule A: subscription domain.model은 subscription 단일 sub-concept이라 cross-reference 불가능 → Rule A 불필요
        // creatorstats에는 domain.model 파일 0개 (craft.fileupload / market.similar / notification.emailverification 동일 선례)

        // Rule B: subscription domain.model.shared 는 같은 모듈의 다른 sub-concept 참조 금지 (의존 방향 역전 방지)
        @Test
        fun `should_notDependOnOtherSubConcepts_when_inSubscriptionSharedSubdirectory`() {
            noClasses()
                .that()
                .resideInAPackage("..subscription.domain.model.shared..")
                .should()
                .dependOnClassesThat()
                .resideInAnyPackage(
                    "..subscription.domain.model.subscription..",
                ).allowEmptyShould(true)
                .because("subscription shared/ is the bottom of dependency — must not depend on other sub-concepts")
                .check(classes)
        }
    }

    @Nested
    @DisplayName("Sub-concept boundary rules (community)")
    inner class CommunitySubConceptBoundary {
        // Rule A: community domain model sub-concept 간 직접 의존 금지 (shared 예외)
        // follow ↔ discussion 2쌍 (feed는 domain.model 0개 → 대상 아님)
        @ParameterizedTest(name = "{0} must not depend on {1}")
        @CsvSource(
            "..community.domain.model.follow..,..community.domain.model.discussion..",
            "..community.domain.model.discussion..,..community.domain.model.follow..",
        )
        fun `should_notDependOnEachOther_when_inDifferentSubConcepts_ofCommunityDomainModel`(
            fromPackage: String,
            toPackage: String,
        ) {
            noClasses()
                .that()
                .resideInAPackage(fromPackage)
                .should()
                .dependOnClassesThat()
                .resideInAPackage(toPackage)
                .allowEmptyShould(true)
                .because("Community sub-concepts must go through shared/ — direct cross-concept import is forbidden")
                .check(classes)
        }

        // Rule B: community domain.model.shared 는 같은 모듈의 다른 sub-concept 참조 금지 (의존 방향 역전 방지)
        @Test
        fun `should_notDependOnOtherSubConcepts_when_inCommunitySharedSubdirectory`() {
            noClasses()
                .that()
                .resideInAPackage("..community.domain.model.shared..")
                .should()
                .dependOnClassesThat()
                .resideInAnyPackage(
                    "..community.domain.model.follow..",
                    "..community.domain.model.discussion..",
                ).allowEmptyShould(true)
                .because("community shared/ is the bottom of dependency — must not depend on other sub-concepts")
                .check(classes)
        }
    }

    @Nested
    @DisplayName("Sub-concept boundary rules (lab)")
    inner class LabSubConceptBoundary {
        // Rule A: lab domain model sub-concept 간 직접 의존 금지 (shared 예외)
        // harness ↔ experiment 2쌍 (composition/watermark는 domain.model 0개 → 대상 아님)
        @ParameterizedTest(name = "{0} must not depend on {1}")
        @CsvSource(
            "..lab.domain.model.harness..,..lab.domain.model.experiment..",
            "..lab.domain.model.experiment..,..lab.domain.model.harness..",
        )
        fun `should_notDependOnEachOther_when_inDifferentSubConcepts_ofLabDomainModel`(
            fromPackage: String,
            toPackage: String,
        ) {
            noClasses()
                .that()
                .resideInAPackage(fromPackage)
                .should()
                .dependOnClassesThat()
                .resideInAPackage(toPackage)
                .allowEmptyShould(true)
                .because("Lab sub-concepts must go through shared/ — direct cross-concept import is forbidden")
                .check(classes)
        }

        // Rule B: lab domain.model.shared 는 같은 모듈의 다른 sub-concept 참조 금지 (의존 방향 역전 방지)
        @Test
        fun `should_notDependOnOtherSubConcepts_when_inLabSharedSubdirectory`() {
            noClasses()
                .that()
                .resideInAPackage("..lab.domain.model.shared..")
                .should()
                .dependOnClassesThat()
                .resideInAnyPackage(
                    "..lab.domain.model.harness..",
                    "..lab.domain.model.experiment..",
                ).allowEmptyShould(true)
                .because("lab shared/ is the bottom of dependency — must not depend on other sub-concepts")
                .check(classes)
        }
    }
}
