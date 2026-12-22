# 03. ⭐ Mockito — DB 없이 Service 규칙만 테스트하기

## 🎯 이 장을 마치면
- **mock(가짜 객체)** 을 만들고 **stub(이렇게 답해)** 하고 **verify(불렸나 확인)** 해요
- `ArgumentCaptor` 로 "무엇이 넘어갔나" 를 붙잡아 확인해요
- 언제 mock 을 쓰고, 언제 쓰면 안 되는지 판단해요

💻 코드: `src/test/java/com/example/demo/perf/LibraryServiceMockitoTest.java` (9강 `LibraryService` 테스트)

---

## 1. 왜 가짜가 필요해요?

9강 `LibraryService.borrow()` 는 Repository 3개를 써요. 진짜로 테스트하려면 DB 를 띄우고 회원·책·대출을 넣어야 하죠.
그런데 확인하고 싶은 건 **"재고가 0 이면 409" 라는 규칙** 하나예요.

→ Repository 를 **가짜(mock)** 로 바꾸고 "DB 에 이런 책이 있다고 치자" 를 정해 주면, 규칙만 **수 ms** 에 확인할 수 있어요.

| 용어 | 뜻 | 비유 |
|---|---|---|
| **mock** | 진짜처럼 생긴 가짜 객체. 기본은 아무것도 안 하고 null/0/빈 값 | 대역 배우 |
| **stub** | "이렇게 부르면 이걸 돌려줘" 정하기 | 대본 주기 |
| **verify** | "이 메서드가 불렸나/안 불렸나" 확인 | 대본대로 했나 확인 |
| **spy** | 진짜 객체인데 일부만 가짜로 | 진짜 배우 + 대역 일부 |

---

## 2. 준비

```java
@ExtendWith(MockitoExtension.class)          // JUnit 에 Mockito 연결 (스프링 없음!)
class LibraryServiceMockitoTest {

    @Mock MemberRepository memberRepository;   // 가짜들
    @Mock LoanRepository loanRepository;
    @Mock BookJpaService bookJpaService;

    LibraryService libraryService;

    @BeforeEach
    void setUp() {
        LibraryProperties properties = new LibraryProperties(14, 3, "hi", "uploads");   // 단순한 값은 진짜로
        libraryService = new LibraryService(memberRepository, loanRepository, bookJpaService, properties);
    }
```
> 💡 생성자 주입(스프링 강의 5강)이라서 테스트에서 `new` 로 가짜를 넣을 수 있어요. 필드 주입(`@Autowired private ...`)이면 이게 어려워요 — 생성자 주입을 쓰는 큰 이유예요.

---

## 3. stub — given(...).willReturn(...)

```java
@Test
void 재고가_없으면_409_이고_저장하지_않는다() {
    given(memberRepository.findById(1L)).willReturn(Optional.of(new Member("철수", "a@b.com")));
    given(bookJpaService.getBook(7L)).willReturn(new Book("품절 책", "저자", 1000, 0));      // 재고 0

    assertThatThrownBy(() -> libraryService.borrow(new LoanRequest(1L, 7L)))
            .isInstanceOf(ResponseStatusException.class)
            .hasMessageContaining("모두 대출 중");
    verify(loanRepository, never()).save(any());     // ⭐ 저장은 안 불렸어야 해요
}
```
| stub 방법 | 뜻 |
|---|---|
| `given(x.f()).willReturn(값)` | 이 값 돌려주기 (BDD 스타일 — 이 저장소) |
| `when(x.f()).thenReturn(값)` | 같은 뜻 (옛 스타일) |
| `willThrow(new XxxException())` | 예외 던지기 |
| `willAnswer(inv -> inv.getArgument(0))` | 받은 인자로 계산해서 돌려주기 |
| `any()`, `eq(1L)`, `anyString()` | 인자 조건 (섞어 쓸 땐 전부 매처로) |

```java
// save 가 받은 Loan 을 그대로 돌려주게 (진짜 save 처럼)
given(loanRepository.save(any(Loan.class))).willAnswer(invocation -> invocation.getArgument(0));
```

---

## 4. verify 와 ArgumentCaptor

```java
@Test
void 대출하면_재고가_줄고_14일_뒤가_기한() {
    Book book = new Book("자바의 정석", "남궁성", 30000, 2);
    ...
    LoanResponse response = libraryService.borrow(new LoanRequest(1L, 7L));

    assertThat(book.getStock()).isEqualTo(1);                          // 진짜 Book 이라 상태 확인 가능
    ArgumentCaptor<Loan> saved = ArgumentCaptor.forClass(Loan.class);  // save 에 넘어간 걸 붙잡기
    verify(loanRepository).save(saved.capture());
    assertThat(saved.getValue().getDueDate()).isEqualTo(saved.getValue().getLoanedAt().plusDays(14));
}
```
| verify | 뜻 |
|---|---|
| `verify(m).f()` | 정확히 1번 불림 |
| `verify(m, times(2)).f()` | 2번 |
| `verify(m, never()).f()` | 안 불림 |
| `verifyNoMoreInteractions(m)` | 그 밖엔 아무것도 안 불림 (⚠️ 남용하면 깨지기 쉬움) |

```bash
./gradlew test --tests '*LibraryServiceMockitoTest*'     # 3개 통과, 스프링을 안 띄워서 아주 빨라요
```

---

## 5. 언제 mock 을 쓸까? ⚖️

| mock 이 좋은 곳 | mock 을 피할 곳 |
|---|---|
| Service 의 **판단 규칙** (if, 계산) | Repository 의 **쿼리 자체** (진짜 DB 로 — 4·5장) |
| 느리거나 비싼 것 (외부 API, 메일, 결제) | 값 객체·엔티티 (그냥 `new` 로 진짜를) |
| 실패 상황 만들기 (DB 오류 던지기) | 스프링 설정·트랜잭션 동작 (통합 테스트로) |

### 과한 mock 의 냄새 👃
```java
verify(a).step1();
verify(b).step2();
verify(c).step3();       // 구현 순서를 그대로 베낌 → 리팩터링하면 전부 깨짐
```
**결과(상태)** 를 확인하는 게 **과정(호출)** 을 확인하는 것보다 튼튼해요. verify 는 "저장 안 됨", "메일 1번 발송" 처럼 **결과 자체가 호출인 경우** 에 써요.

---

## ⚠️ 자주 하는 실수

| 증상 | 원인 |
|---|---|
| `UnnecessaryStubbingException` | 쓰지 않는 stub 을 만듦 (MockitoExtension 이 엄격해요) → 지우기 |
| stub 했는데 null 이 나옴 | 인자가 달라서 안 맞음 (`findById(1L)` 로 stub 했는데 `2L` 로 부름) |
| `InvalidUseOfMatchersException` | `any()` 와 진짜 값을 섞음 → `eq(1L), any()` 처럼 전부 매처로 |
| final 클래스·static 메서드 mock 이 안 됨 | 기본 Mockito 5 는 inline mock 으로 대부분 돼요. 그래도 static 은 `mockStatic` |
| 스프링 Bean 을 mock 으로 바꾸고 싶음 | 4장 `@MockitoBean` |

---

## ✏️ 연습문제

**1.** `bookJpaService.getBook(99L)` 이 404 예외를 던지게 stub 하려면?

<details>
<summary>정답 보기</summary>

`given(bookJpaService.getBook(99L)).willThrow(new ResponseStatusException(HttpStatus.NOT_FOUND, "없어요"));`
</details>

**2.** "이미 가입한 이메일이면 회원을 저장하지 않는다" 를 확인하려면 어떤 stub 과 verify 가 필요할까요? (9강 `join`)

<details>
<summary>정답 보기</summary>

`given(memberRepository.existsByEmail("a@b.com")).willReturn(true);` → `join` 이 409 예외인지 `assertThatThrownBy` → `verify(memberRepository, never()).save(any());`
</details>

**3.** 아래 테스트의 문제점은?
```java
given(repo.findAll()).willReturn(List.of(a, b));
List<Book> result = repo.findAll();
assertThat(result).hasSize(2);
```

<details>
<summary>정답 보기</summary>

가짜에게 "2개 돌려줘" 라고 하고 "2개 돌려주네" 를 확인했어요 — **내 코드는 하나도 테스트하지 않았어요.** mock 은 테스트 대상(Service)이 쓰는 **도구** 를 바꾸는 거지, 테스트 대상 자체를 바꾸면 안 돼요.
</details>

---

## ✅ 정리
- mock = 가짜, stub = `given().willReturn()`, verify = `verify(m, never()).f()`
- `ArgumentCaptor` 로 넘어간 값 확인, `willAnswer` 로 받은 값 돌려주기
- 생성자 주입 덕분에 `new Service(가짜들)` 가능
- mock 은 판단 규칙·느린 외부 의존에. 쿼리는 진짜 DB 로. 결과(상태) 확인이 우선

---

👈 [02. JUnit 5 와 AssertJ 심화](02-JUnit5와AssertJ심화.md) · 👉 다음: [04. 슬라이스 테스트](04-슬라이스테스트.md)
