# TS-SB-0002: @Transactional Not Working

**Severity:** medium | **Frequency:** high | **Component:** Spring Transaction / AOP Proxy

---

## 1. Summary

`@Transactional`을 선언했으나 트랜잭션이 실제로 동작하지 않는 문제.
DB 변경이 롤백되지 않거나, 예외 발생 시에도 데이터가 커밋되는 현상이 나타난다.

### Symptoms

- 예외가 발생했는데 DB 데이터가 롤백되지 않음
- `@Transactional(readOnly = true)`인데 쓰기가 동작함
- 같은 클래스 내 메서드 호출에서 트랜잭션이 적용되지 않음
- checked exception 발생 시 롤백되지 않음

### Common Causes

- **Self-invocation**: 같은 클래스 내에서 `this.method()` 호출 (proxy를 거치지 않음)
- **Private method**: `@Transactional`이 private 메서드에 선언됨
- **Checked exception**: 기본적으로 checked exception은 롤백하지 않음
- **Proxy mode 미이해**: CGLib/JDK dynamic proxy 동작 방식 혼동
- **Missing @EnableTransactionManagement**: Spring Boot에서는 자동이지만 수동 설정 시 누락

---

## 2. Triage & Severity

### Quick Diagnosis

```kotlin
// 1. 트랜잭션이 활성 상태인지 확인
import org.springframework.transaction.support.TransactionSynchronizationManager

fun debugTransaction() {
    val isActive = TransactionSynchronizationManager.isActualTransactionActive()
    val name = TransactionSynchronizationManager.getCurrentTransactionName()
    logger.debug("Transaction active: $isActive, name: $name")
}
```

### Log Configuration

```yaml
# application.yml - 트랜잭션 관련 디버그 로그 활성화
logging:
  level:
    org.springframework.transaction: DEBUG
    org.springframework.orm.jpa: DEBUG
    org.hibernate.engine.transaction.internal.TransactionImpl: DEBUG
```

### Diagnosis Checklist

| Check | Command/Method | Expected |
|-------|---------------|----------|
| Proxy 생성 여부 | `logger.debug(bean.getClass().name)` | `...$$SpringCGLIB$$0` 포함 |
| Transaction active | `TransactionSynchronizationManager.isActualTransactionActive()` | `true` |
| Bean 등록 여부 | Actuator `/actuator/beans` | bean이 Spring 컨텍스트에 등록됨 |
| AOP 적용 | `spring.aop.proxy-target-class=true` (default) | CGLib proxy |

---

## 3. Mitigation

### Case 1: Self-Invocation 문제

```kotlin
// BAD: 같은 클래스 내 호출 - proxy를 거치지 않아 @Transactional 무효
@Service
class OrderService {
    fun process(orderId: Long) {
        // this.saveOrder()는 proxy가 아닌 실제 객체를 호출
        saveOrder(orderId)
    }

    @Transactional
    fun saveOrder(orderId: Long) {
        // 트랜잭션이 적용되지 않음!
        orderRepository.save(...)
    }
}

// GOOD Option 1: 별도 서비스로 분리
@Service
class OrderService(
    private val orderPersistenceService: OrderPersistenceService
) {
    fun process(orderId: Long) {
        orderPersistenceService.saveOrder(orderId)
    }
}

@Service
class OrderPersistenceService {
    @Transactional
    fun saveOrder(orderId: Long) {
        orderRepository.save(...)
    }
}

// GOOD Option 2: 외부 메서드에 @Transactional 적용
@Service
class OrderService {
    @Transactional
    fun process(orderId: Long) {
        // 이 메서드 전체가 트랜잭션 범위
        saveOrder(orderId)
    }

    private fun saveOrder(orderId: Long) {
        orderRepository.save(...)
    }
}
```

### Case 2: Private Method

```kotlin
// BAD: private 메서드에 @Transactional - proxy가 가로챌 수 없음
@Transactional
private fun saveOrder(orderId: Long) { ... }

// GOOD: public 또는 protected로 변경
@Transactional
fun saveOrder(orderId: Long) { ... }
```

### Case 3: Checked Exception 롤백

```kotlin
// BAD: checked exception은 기본적으로 롤백하지 않음
@Transactional
fun process() {
    orderRepository.save(order)
    throw IOException("file error") // 롤백되지 않음!
}

// GOOD Option 1: rollbackFor 명시
@Transactional(rollbackFor = [Exception::class])
fun process() {
    orderRepository.save(order)
    throw IOException("file error") // 롤백됨
}

// GOOD Option 2: RuntimeException으로 래핑
@Transactional
fun process() {
    try {
        externalFileService.upload(data)
    } catch (e: IOException) {
        throw RuntimeException("File upload failed", e) // 롤백됨
    }
}
```

---

## 4. Validation

```kotlin
// 트랜잭션 동작 검증 테스트
@SpringBootTest
@Transactional
class TransactionTest {

    @Test
    fun `should rollback on runtime exception`() {
        assertThrows<RuntimeException> {
            orderService.processWithError(orderId)
        }

        // 롤백 확인
        assertThat(orderRepository.findById(orderId)).isEmpty()
    }
}
```

```yaml
# 로그에서 트랜잭션 시작/커밋/롤백 확인
# DEBUG 로그에 아래 패턴이 보여야 함:
# "Creating new transaction with name [...]"
# "Committing JPA transaction on EntityManager [...]"
# "Rolling back JPA transaction on EntityManager [...]"

logging:
  level:
    org.springframework.transaction.interceptor: TRACE
```

---

## 5. Remediation

### Spring Transaction 동작 원리

```
Client -> Proxy(TransactionInterceptor) -> Target Bean
                |                              |
                |-- begin transaction          |
                |                              |-- execute method
                |-- commit/rollback <--------- |
```

**핵심**: `@Transactional`은 AOP proxy를 통해 동작한다. Proxy를 거치지 않는 호출에는 적용되지 않는다.

### Rollback Rules 정리

| Exception Type | Default Behavior | Override |
|---------------|-----------------|---------|
| `RuntimeException` (unchecked) | Rollback | `noRollbackFor` |
| `Error` | Rollback | `noRollbackFor` |
| Checked Exception | **Commit** | `rollbackFor` |

### Best Practice

```kotlin
// 1. 서비스 진입점에 @Transactional 선언
@Service
class OrderService(
    private val orderRepository: OrderRepository,
    private val eventPublisher: ApplicationEventPublisher
) {
    // read-only로 명시하면 Hibernate flush mode가 MANUAL로 변경되어 성능 향상
    @Transactional(readOnly = true)
    fun getOrder(id: Long): OrderResponse {
        return orderRepository.findById(id)
            .map { it.toResponse() }
            .orElseThrow { OrderNotFoundException(id) }
    }

    // 변경 작업은 readOnly 없이 선언
    @Transactional
    fun createOrder(request: CreateOrderRequest): OrderResponse {
        val order = Order.create(request)
        val saved = orderRepository.save(order)
        eventPublisher.publishEvent(OrderCreatedEvent(saved.id))
        return saved.toResponse()
    }
}

// 2. 모든 예외에 대해 롤백하려면 클래스 레벨에 선언
@Service
@Transactional(rollbackFor = [Exception::class])
class PaymentService { ... }
```

### Propagation 레벨 이해

| Propagation | Behavior |
|------------|---------|
| `REQUIRED` (default) | 기존 트랜잭션 있으면 참여, 없으면 새로 생성 |
| `REQUIRES_NEW` | 항상 새 트랜잭션 생성 (기존 것 일시 중단) |
| `NESTED` | 기존 트랜잭션 내에 savepoint 생성 |
| `SUPPORTS` | 기존 트랜잭션 있으면 참여, 없으면 트랜잭션 없이 실행 |
| `NOT_SUPPORTED` | 트랜잭션 없이 실행 (기존 것 일시 중단) |
