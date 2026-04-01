# TS-SB-0003: Circular Dependency

**Severity:** medium | **Frequency:** medium | **Component:** Spring IoC Container

---

## 1. Summary

두 개 이상의 Bean이 서로를 의존하여 Spring 컨테이너가 Bean 생성 순서를 결정하지 못하는 문제.
애플리케이션 시작 시 실패하며, Spring Boot 2.6+ / Spring Framework 6+에서는 기본적으로 순환 참조를 허용하지 않는다.

### Symptoms

- `BeanCurrentlyInCreationException: Error creating bean with name 'serviceA': Requested bean is currently in creation`
- `The dependencies of some of the beans in the application context form a cycle`
- 애플리케이션 시작 실패 (context loading 단계)
- Spring Boot 2.6+에서 `spring.main.allow-circular-references=true` 없이 순환 참조 시 명시적 에러

### Common Causes

- **Service 간 상호 의존**: ServiceA -> ServiceB -> ServiceA
- **3자 순환**: ServiceA -> ServiceB -> ServiceC -> ServiceA
- **Event listener 순환**: 이벤트 발행자와 수신자가 상호 참조
- **Domain 계층 위반**: 하위 레이어가 상위 레이어를 참조

---

## 2. Triage & Severity

### Dependency Cycle 파악

```bash
# 에러 로그에서 cycle 경로 확인
# Spring Boot 3+에서는 cycle을 명시적으로 표시
# ┌─────┐
# |  serviceA
# ↑     ↓
# |  serviceB
# └─────┘

# IntelliJ: Analyze > Analyze Dependencies... 에서 순환 참조 시각화
```

### 영향도 판단

| Cycle Type | Impact | Priority |
|-----------|--------|----------|
| Constructor injection cycle | 시작 불가 (즉시 실패) | Immediate |
| Setter/Field injection cycle | 시작은 가능하나 불안정 | High |
| Lazy proxy cycle | 런타임에 예측 불가한 동작 | Medium |

---

## 3. Mitigation

### Emergency: allow-circular-references (임시 방편)

```yaml
# application.yml - 순환 참조 허용 (비권장, 임시 조치로만 사용)
spring:
  main:
    allow-circular-references: true
```

> **Warning**: 근본 해결이 아닌 임시 조치. 기술 부채로 관리하고 반드시 구조 개선을 진행해야 한다.

### Solution 1: Interface(Port) 분리 - Hexagonal Architecture

```kotlin
// BAD: 직접 순환
@Service
class OrderService(private val paymentService: PaymentService) {
    fun createOrder(request: CreateOrderRequest) {
        // ...
        paymentService.processPayment(order)
    }
}

@Service
class PaymentService(private val orderService: OrderService) { // Circular!
    fun refund(paymentId: Long) {
        val order = orderService.getOrder(paymentId)
        // ...
    }
}

// GOOD: Port(Interface) 도입으로 의존 방향 정리
// Domain layer - port 정의
interface OrderQueryPort {
    fun getOrder(orderId: Long): Order
}

// Application layer
@Service
class OrderService(
    private val paymentService: PaymentService
) : OrderQueryPort {  // port 구현
    override fun getOrder(orderId: Long): Order = orderRepository.findById(orderId).orElseThrow()

    fun createOrder(request: CreateOrderRequest) {
        paymentService.processPayment(order)
    }
}

@Service
class PaymentService(
    private val orderQueryPort: OrderQueryPort  // interface에 의존, 순환 해소
) {
    fun refund(paymentId: Long) {
        val order = orderQueryPort.getOrder(paymentId)
    }
}
```

### Solution 2: Event-Driven Decoupling

```kotlin
// GOOD: 이벤트로 직접 의존 제거
@Service
class OrderService(
    private val eventPublisher: ApplicationEventPublisher
) {
    @Transactional
    fun cancelOrder(orderId: Long) {
        val order = orderRepository.findById(orderId).orElseThrow()
        order.cancel()
        eventPublisher.publishEvent(OrderCancelledEvent(orderId))
    }
}

@Service
class PaymentService {
    @TransactionalEventListener
    fun handleOrderCancelled(event: OrderCancelledEvent) {
        refund(event.orderId)
    }
}
```

### Solution 3: @Lazy (간단한 경우에만)

```kotlin
// 한쪽에 @Lazy를 붙여 지연 초기화
@Service
class OrderService(
    @Lazy private val paymentService: PaymentService
) { ... }
```

> `@Lazy`는 proxy를 생성하여 실제 사용 시점까지 Bean 생성을 지연한다. 간단한 경우에만 사용하고, 근본적 구조 개선을 권장한다.

### Solution 4: Mediator/Facade Pattern

```kotlin
// 두 서비스를 조율하는 상위 서비스 도입
@Service
class OrderFacade(
    private val orderService: OrderService,
    private val paymentService: PaymentService
) {
    @Transactional
    fun cancelOrderWithRefund(orderId: Long) {
        orderService.cancelOrder(orderId)
        paymentService.refund(orderId)
    }
}

// OrderService와 PaymentService는 서로를 모름
```

---

## 4. Validation

```bash
# 1. 애플리케이션 정상 시작 확인
cd server && ./gradlew bootRun

# 2. Bean dependency graph 확인 (actuator)
curl -s http://localhost:8080/actuator/beans | jq '.contexts[].beans | to_entries[] | select(.value.dependencies | length > 0) | {name: .key, deps: .value.dependencies}'

# 3. 테스트로 context loading 확인
cd server && ./gradlew test --tests "*ApplicationContextTest*"
```

```kotlin
// Context loading 테스트
@SpringBootTest
class ApplicationContextTest {
    @Test
    fun `context loads successfully without circular dependencies`() {
        // 이 테스트가 통과하면 순환 참조 없음
    }
}
```

---

## 5. Remediation

### Dependency Direction Rules (Hexagonal Architecture)

```
Adapter(외부) -> Application(Use Case) -> Domain(핵심)
    ↓                    ↓
  Port(Interface)    Port(Interface)

규칙:
- Domain은 어디에도 의존하지 않는다
- Application은 Domain에만 의존한다
- Adapter는 Application의 Port에 의존한다
- 같은 계층 내 서비스 간 직접 참조를 최소화한다
```

### Detection in CI

```kotlin
// ArchUnit으로 순환 참조 방지 (빌드 시 검증)
// build.gradle.kts
testImplementation("com.tngtech.archunit:archunit-junit5:1.3.0")

// ArchitectureTest.kt
@AnalyzeClasses(packages = ["com.example.app"])
class ArchitectureTest {

    @ArchTest
    val `no circular dependencies between packages` =
        slices().matching("com.example.app.(*)..")
            .should().beFreeOfCycles()

    @ArchTest
    val `domain should not depend on application or adapter` =
        noClasses().that().resideInAPackage("..domain..")
            .should().dependOnClassesThat().resideInAnyPackage("..application..", "..adapter..")
}
```

### Refactoring Strategy

1. **Identify**: 순환 참조에 관련된 모든 클래스 목록 작성
2. **Analyze**: 어떤 메서드가 상호 호출을 유발하는지 파악
3. **Separate**: 공통 의존을 별도 인터페이스/서비스로 추출
4. **Verify**: ArchUnit 테스트 추가로 재발 방지
