# TS-SB-0004: OSIV / LazyInitializationException

**Severity:** medium | **Frequency:** high | **Component:** Spring JPA / Hibernate / Open Session In View

---

## 1. Summary

Open Session In View (OSIV)가 활성화된 상태에서 의도치 않은 지연 로딩 쿼리가 발생하거나,
OSIV가 비활성화된 상태에서 `LazyInitializationException`이 발생하는 문제.
두 경우 모두 JPA lazy loading의 생명 주기를 제대로 이해하지 못한 데서 기인한다.

### Symptoms

**OSIV 활성화 시 (기본값):**
- Controller/View 레이어에서 예상치 못한 SELECT 쿼리 발생 (N+1 문제 악화)
- API 응답 시간이 불규칙적으로 느려짐
- `spring.jpa.open-in-view is enabled by default` 경고 로그

**OSIV 비활성화 시:**
- `LazyInitializationException: could not initialize proxy - no Session`
- `failed to lazily initialize a collection of role`
- Entity의 연관 객체 접근 시 예외 발생

### Common Causes

- `spring.jpa.open-in-view=true` (Spring Boot 기본값)로 인해 HTTP 요청 전체에 Hibernate Session이 열림
- Service 레이어 밖에서 lazy loading된 연관 객체 접근
- Entity를 직접 API 응답으로 반환하면서 serialization 시 lazy loading 발생
- DTO 변환 없이 Entity를 Controller까지 전달

---

## 2. Triage & Severity

### Current OSIV Status Check

```yaml
# application.yml에서 확인
spring:
  jpa:
    open-in-view: true  # 기본값, 명시적으로 설정되지 않았을 수 있음
```

```bash
# 시작 로그에서 확인
grep "open-in-view" application.log
# WARN: spring.jpa.open-in-view is enabled by default.
# Consider disabling it as it might lead to unexpected lazy loading queries.
```

### Problem Classification

| Scenario | OSIV | Symptom | Severity |
|----------|------|---------|----------|
| N+1 in Controller | `true` | 느린 API, DB 부하 | medium |
| LazyInitializationException | `false` | 500 에러 | high |
| Entity serialization | `true` | 무한 루프, 성능 | medium-high |

### Query Count Check

```yaml
# Hibernate SQL 로그 활성화로 실제 쿼리 수 확인
logging:
  level:
    org.hibernate.SQL: DEBUG
    org.hibernate.orm.jdbc.bind: TRACE

spring:
  jpa:
    properties:
      hibernate:
        generate_statistics: true
```

---

## 3. Mitigation

### Step 1: OSIV 비활성화

```yaml
# application.yml
spring:
  jpa:
    open-in-view: false  # 명시적으로 비활성화
```

> OSIV를 끄면 Service(@Transactional) 밖에서 lazy loading이 불가능해진다. 이것이 올바른 동작이다.

### Step 2: LazyInitializationException 해결

```kotlin
// BAD: Entity를 직접 Controller에서 반환, lazy 필드 접근
@RestController
class OrderController(private val orderService: OrderService) {
    @GetMapping("/orders/{id}")
    fun getOrder(@PathVariable id: Long): Order {
        val order = orderService.getOrder(id)
        return order // order.items (lazy)가 serialization 시 접근 -> 예외
    }
}

// GOOD: Service에서 DTO로 변환하여 반환
@RestController
class OrderController(private val orderService: OrderService) {
    @GetMapping("/orders/{id}")
    fun getOrder(@PathVariable id: Long): OrderResponse {
        return orderService.getOrderResponse(id)
    }
}

@Service
class OrderService(private val orderRepository: OrderRepository) {
    @Transactional(readOnly = true)
    fun getOrderResponse(id: Long): OrderResponse {
        val order = orderRepository.findById(id).orElseThrow()
        // Transaction 내에서 필요한 데이터를 모두 로딩하여 DTO 변환
        return OrderResponse(
            id = order.id,
            status = order.status,
            items = order.items.map { ItemResponse(it.name, it.price) } // lazy loading 발생 (OK - transaction 내)
        )
    }
}
```

### Step 3: Fetch Strategy 최적화

```kotlin
// Option 1: JPQL fetch join
interface OrderRepository : JpaRepository<Order, Long> {
    @Query("SELECT o FROM Order o JOIN FETCH o.items WHERE o.id = :id")
    fun findByIdWithItems(@Param("id") id: Long): Order?
}

// Option 2: @EntityGraph
interface OrderRepository : JpaRepository<Order, Long> {
    @EntityGraph(attributePaths = ["items", "items.product"])
    fun findWithItemsById(id: Long): Order?
}

// Option 3: Projection (DTO directly from query)
interface OrderSummary {
    fun getId(): Long
    fun getStatus(): String
    fun getItemCount(): Int
}

interface OrderRepository : JpaRepository<Order, Long> {
    @Query("SELECT o.id as id, o.status as status, SIZE(o.items) as itemCount FROM Order o WHERE o.id = :id")
    fun findSummaryById(@Param("id") id: Long): OrderSummary?
}
```

---

## 4. Validation

```bash
# 1. OSIV 경고가 사라졌는지 확인
cd server && ./gradlew bootRun 2>&1 | grep -i "open-in-view"
# 출력 없으면 OK (false로 설정됨)

# 2. LazyInitializationException 없이 API 동작 확인
curl -s http://localhost:8080/api/orders/1 | jq

# 3. 쿼리 수 확인 (N+1 방지)
# Hibernate statistics 활성화 후 로그에서 쿼리 수 확인
grep "SQL:" application.log | wc -l
```

```kotlin
// 테스트로 검증
@SpringBootTest
@AutoConfigureMockMvc
class OrderApiTest {

    @Test
    fun `getOrder should not throw LazyInitializationException`() {
        mockMvc.get("/api/orders/1")
            .andExpect { status { isOk() } }
            .andExpect { jsonPath("$.items") { isArray() } }
    }
}
```

---

## 5. Remediation

### Architecture Pattern: Service Layer DTO Conversion

```
Controller          Service(@Transactional)          Repository
    |                       |                            |
    | -- request DTO -->    |                            |
    |                       | -- Entity query -------->  |
    |                       | <-- Entity(+lazy load) --  |
    |                       |                            |
    |                       | [DTO conversion here]      |
    |                       |   - all lazy fields loaded  |
    |                       |   - within transaction      |
    | <-- response DTO --   |                            |
```

### N+1 Prevention Checklist

```kotlin
// 1. 목록 조회에서 연관 엔티티가 필요하면 반드시 fetch join
@Query("SELECT o FROM Order o JOIN FETCH o.customer WHERE o.status = :status")
fun findByStatusWithCustomer(@Param("status") status: OrderStatus): List<Order>

// 2. 페이징 + fetch join은 countQuery 분리 필수
@Query(
    value = "SELECT o FROM Order o JOIN FETCH o.items WHERE o.status = :status",
    countQuery = "SELECT COUNT(o) FROM Order o WHERE o.status = :status"
)
fun findByStatusWithItems(
    @Param("status") status: OrderStatus,
    pageable: Pageable
): Page<Order>

// 3. 컬렉션 fetch join은 한 번만 (multiple bags exception 방지)
// 2개 이상의 컬렉션은 @BatchSize 또는 별도 쿼리로 분리
@Entity
class Order {
    @OneToMany(mappedBy = "order")
    @BatchSize(size = 100)  // IN 절로 일괄 로딩
    val items: MutableList<OrderItem> = mutableListOf()
}
```

### Default Fetch Strategy

```kotlin
@Entity
class Order {
    @ManyToOne(fetch = FetchType.LAZY)  // @ManyToOne default는 EAGER -> LAZY로 변경
    val customer: Customer? = null

    @OneToMany(mappedBy = "order", fetch = FetchType.LAZY)  // default LAZY (유지)
    val items: MutableList<OrderItem> = mutableListOf()
}
```

| Relation | JPA Default | Recommended |
|----------|------------|-------------|
| `@ManyToOne` | **EAGER** | **LAZY** |
| `@OneToOne` | **EAGER** | **LAZY** |
| `@OneToMany` | LAZY | LAZY |
| `@ManyToMany` | LAZY | LAZY |

> `@ManyToOne`과 `@OneToOne`의 기본값이 EAGER인 것이 N+1 문제의 주요 원인. 항상 LAZY로 명시적 설정한다.
