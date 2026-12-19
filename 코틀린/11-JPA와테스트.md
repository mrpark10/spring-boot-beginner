# 11. JPA 와 테스트 — 코틀린 엔티티의 규칙, 코틀린 테스트

## 🎯 이 장을 마치면
- 코틀린 JPA 엔티티를 만들 때 지킬 **3가지 규칙** 을 알아요
- `findByIdOrNull` 로 Optional 없이 조회해요
- 코틀린 **MockMvc DSL** 과 **백틱 테스트 이름** 으로 테스트를 써요

💻 코드: `KtBook.kt`, `KtBookRepository.kt`, `src/test/kotlin/.../KtBookApiTest.kt`
▶ 테스트: `./gradlew test --tests '*KtBookApiTest*'`

---

## 1. 코틀린 엔티티

8강 자바 `Book` 과 **같은 books 테이블** 을 코틀린 클래스로 연결했어요.

```kotlin
@Entity(name = "KtBook")            // 엔티티 이름이 자바 Book 과 겹치지 않게
@Table(name = "books")
class KtBook(
    title: String,
    author: String?,
    price: Int,
    stock: Int,
) {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null             // 저장하기 전엔 번호가 없으니 null
        protected set

    @Column(nullable = false, length = 200)
    var title: String = title
        protected set

    var author: String? = author     // DB 칸이 NULL 허용이면 코틀린도 ?
        protected set

    var price: Int = price
        protected set

    var stock: Int = stock
        protected set

    fun changePrice(newPrice: Int) {
        require(newPrice >= 0) { "가격은 0원 이상이에요" }
        price = newPrice
    }
}
```

### 규칙 3가지
| 규칙 | 왜? | 해결 |
|---|---|---|
| ① **data class 로 만들지 않기** | `equals/hashCode/toString` 이 모든 칸을 써서, 연관관계(LAZY)를 건드리거나 무한 순환(`Loan → Member → loans → ...`)이 생겨요. id 가 나중에 생겨서 hashCode 가 바뀌는 문제도 | 일반 `class` |
| ② **빈 생성자 필요** | JPA 는 `new KtBook()` 으로 만든 뒤 값을 채워요 | `kotlin-jpa` 플러그인이 `@Entity` 에 몰래 만들어 줘요 |
| ③ **open 이어야** | 지연 로딩 프록시가 엔티티를 상속해요 | `kotlin-jpa`(all-open) 설정 / 이 프로젝트는 plugin.jpa + plugin.spring |

### 값은 `var` + `protected set`
- `val` 로 하면 JPA 가 값을 채우기 어렵고, 변경 감지로 UPDATE 할 수도 없어요
- `var` 만 쓰면 아무나 `book.price = -1` → **setter 를 protected 로 숨기고**, `changePrice()` 같은 규칙 있는 메서드로만 바꾸게 (스프링 강의 8강의 `changeInfo` 와 같은 생각)

### null 은 DB 와 맞추기
| DB | 코틀린 |
|---|---|
| `title VARCHAR(200) NOT NULL` | `var title: String` |
| `author VARCHAR(100)` (NULL 허용) | `var author: String?` |
| `id` (저장 전 없음) | `var id: Long? = null` |

---

## 2. Repository 와 findByIdOrNull

```kotlin
interface KtBookRepository : JpaRepository<KtBook, Long> {
    fun findByTitleContainingOrderById(keyword: String): List<KtBook>
}
```
자바와 똑같이 이름만으로 쿼리가 만들어져요.

```kotlin
import org.springframework.data.repository.findByIdOrNull

repository.findByIdOrNull(id) ?: throw ResponseStatusException(HttpStatus.NOT_FOUND, "${id}번 책이 없어요")
```
| 자바 | 코틀린 |
|---|---|
| `findById(id).orElseThrow(() -> ...)` | `findByIdOrNull(id) ?: throw ...` |
| `Optional<Book>` | `KtBook?` |

`findByIdOrNull` 은 스프링 데이터가 코틀린용으로 준 **확장 함수** (4장)예요. `import` 를 꼭 해야 보여요!

---

## 3. 코틀린 테스트

```kotlin
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class KtBookApiTest(@Autowired val mockMvc: MockMvc) {      // 생성자로 주입

    @Test
    fun `책 만들기 - 기본값과 검증`() {                        // 백틱 = 띄어쓰기 있는 이름
        mockMvc.post("/kotlin/books") {
            contentType = MediaType.APPLICATION_JSON
            content = """{"title": "코틀린 인 액션", "price": 36000}"""
        }.andExpect {
            status { isCreated() }
            jsonPath("$.stock") { value(1) }          // 기본값
            jsonPath("$.author") { doesNotExist() }
        }

        mockMvc.post("/kotlin/books") {                // price 빠짐 → Int 는 null 불가 → 400
            contentType = MediaType.APPLICATION_JSON
            content = """{"title": "가격 없음"}"""
        }.andExpect { status { isBadRequest() } }
    }
}
```

| 자바 MockMvc | 코틀린 MockMvc DSL |
|---|---|
| `mockMvc.perform(post("/x").contentType(...).content(...))` | `mockMvc.post("/x") { contentType = ...; content = ... }` |
| `.andExpect(status().isCreated())` | `.andExpect { status { isCreated() } }` |
| `.andExpect(jsonPath("$.a").value(1))` | `jsonPath("$.a") { value(1) }` |
| `"{\"title\": \"x\"}"` | `"""{"title": "x"}"""` (이스케이프 없음!) |
| `void 메서드_이름()` | ``fun `한글 띄어쓰기 이름`()`` |

### 실행 결과
```
./gradlew test --tests '*KtBookApiTest*'
→ 4 tests completed, 0 failed
```
(안녕 인사 / 책 목록과 검색 / 책 만들기 - 기본값과 검증 / 가격 바꾸기 - 없는 책은 404 - 지우기)

> 💡 코틀린 테스트와 자바 테스트가 한 프로젝트에 섞여 있어도 `./gradlew test` 한 번에 다 돌아요.

---

## ⚠️ 자주 하는 실수

| 증상 | 원인 |
|---|---|
| `No default constructor for entity` | kotlin-jpa 플러그인 없음 |
| 지연 로딩이 안 되고 바로 SELECT | 엔티티가 final (all-open 설정 확인) |
| `StackOverflowError` (toString) | 엔티티를 data class 로, 양방향 연관관계 |
| `findByIdOrNull` 빨간 줄 | `import org.springframework.data.repository.findByIdOrNull` |
| DB 는 NULL 인데 코틀린 `String` | 조회할 때 NPE 비슷한 에러 → `String?` |

---

## ✏️ 연습문제

**1.** `KtBook` 에 재고를 줄이는 `decreaseStock()` 을 추가하세요. 재고가 0 이면 `IllegalStateException`.

<details>
<summary>정답 보기</summary>

```kotlin
fun decreaseStock() {
    check(stock > 0) { "'$title' 재고가 없어요" }
    stock--
}
```
</details>

**2.** "가격이 max 이하인 책을 싼 순서로" 쿼리 메서드를 `KtBookRepository` 에 추가하세요.

<details>
<summary>정답 보기</summary>

```kotlin
fun findByPriceLessThanEqualOrderByPrice(max: Int): List<KtBook>
```
(코틀린 과제 8-1번과 같아요!)
</details>

**3.** `GET /kotlin/books/999` 가 404 인지 확인하는 코틀린 테스트를 쓰세요.

<details>
<summary>정답 보기</summary>

```kotlin
@Test
fun `없는 책은 404`() {
    mockMvc.get("/kotlin/books/999").andExpect { status { isNotFound() } }
}
```
</details>

---

## ✅ 정리
- 엔티티: **일반 class**, 빈 생성자·open 은 플러그인이, 값은 `var` + `protected set` + 규칙 메서드
- DB NULL ↔ 코틀린 `?` 맞추기
- `findByIdOrNull(id) ?: throw ...`
- 테스트: MockMvc DSL, `"""JSON"""`, 백틱 이름

---

👈 [10. 스프링 부트와 코틀린](10-스프링부트와코틀린.md) · 👉 다음: [12. 코루틴 맛보기](12-코루틴맛보기.md)
