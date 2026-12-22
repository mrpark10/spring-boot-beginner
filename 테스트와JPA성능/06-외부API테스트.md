# 06. 외부 API 테스트 — 가짜 서버로 성공·실패 만들기

## 🎯 이 장을 마치면
- `RestClient` 로 외부 API 를 부르는 코드를 만들고, 상태코드별로 처리해요
- `MockRestServiceServer` 로 **진짜 네트워크 없이** 성공·404·500 을 만들어 테스트해요
- 외부 API 호출에 타임아웃이 꼭 필요한 이유를 다시 확인해요

💻 코드: `perf/BookInfoClient.java`, `src/test/java/com/example/demo/perf/BookInfoClientTest.java`

---

## 1. 외부 API 를 진짜로 부르며 테스트하면?

| 문제 | 예 |
|---|---|
| 느림 | 테스트마다 네트워크 왕복 |
| 남의 사정으로 실패 | 상대 서버 점검 중이면 내 CI 가 빨개짐 |
| 돈 | 문자 발송, 결제, AI API |
| 실패 상황을 못 만듦 | "상대 서버가 500 이면?" 을 확인하고 싶어도 마음대로 고장 낼 수 없음 |

→ 테스트에서는 **가짜 응답** 을 정해 줘요.

---

## 2. 호출하는 코드

```java
@Component
public class BookInfoClient {

    private final RestClient restClient;

    @Autowired   // 생성자가 두 개라 스프링에게 "이걸 써요" 라고 알려 줘요
    public BookInfoClient(@Value("${perf.book-info.base-url:https://book-info.example.com}") String baseUrl) {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(Duration.ofSeconds(2));      // ⏰ 네트워크 12장
        factory.setReadTimeout(Duration.ofSeconds(3));
        this.restClient = RestClient.builder().baseUrl(baseUrl).requestFactory(factory).build();
    }

    BookInfoClient(RestClient restClient) {                    // 테스트용: 가짜 서버를 붙인 RestClient
        this.restClient = restClient;
    }

    public BookInfo find(String isbn) {
        return restClient.get()
                .uri("/books/{isbn}", isbn)
                .retrieve()
                .onStatus(status -> status.value() == 404, (req, res) -> {
                    throw new BookNotFoundException(isbn);                         // 없음 → 우리 예외
                })
                .onStatus(HttpStatusCode::is5xxServerError, (req, res) -> {
                    throw new BookInfoUnavailableException("책 정보 서버가 응답하지 않아요: " + res.getStatusCode());
                })
                .body(BookInfo.class);                                             // JSON → record
    }
}
```
- 상대의 상태코드를 **우리 예외** 로 바꿔요 → Service 는 상대 API 의 사정을 몰라도 돼요
- 테스트용 생성자를 하나 더 두면 가짜 서버를 붙이기 쉬워요 (생성자가 두 개면 `@Autowired` 로 "스프링은 이걸 써" 라고 표시)

> 💡 스프링 부트 4 는 `RestClient.Builder` Bean 을 별도 모듈(`spring-boot-starter-restclient`)에서 만들어 줘요. 이 저장소는 그 모듈 없이 `RestClient.builder()` 로 직접 만들었어요 (처음엔 Builder 를 주입받으려다 서버가 안 켜졌어요 — `No qualifying bean of type RestClient$Builder`).

---

## 3. MockRestServiceServer

```java
class BookInfoClientTest {

    MockRestServiceServer server;
    BookInfoClient client;

    @BeforeEach
    void setUp() {
        RestClient.Builder builder = RestClient.builder().baseUrl("http://book-info.test");
        server = MockRestServiceServer.bindTo(builder).build();     // ⭐ build() 전에 붙이기
        client = new BookInfoClient(builder.build());
    }

    @Test
    void 성공() {
        server.expect(requestTo("http://book-info.test/books/9788966262472"))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess("{\"isbn\":\"9788966262472\",\"title\":\"클린 코드\",\"pages\":584}",
                        MediaType.APPLICATION_JSON));

        BookInfo info = client.find("9788966262472");

        assertThat(info.title()).isEqualTo("클린 코드");
        server.verify();                        // 기대한 요청이 정말 왔나
    }

    @Test
    void 없으면_BookNotFoundException() {
        server.expect(requestTo("http://book-info.test/books/000")).andRespond(withStatus(HttpStatus.NOT_FOUND));
        assertThatThrownBy(() -> client.find("000")).isInstanceOf(BookNotFoundException.class);
    }

    @Test
    void 상대_서버가_고장나면_BookInfoUnavailableException() {
        server.expect(requestTo("http://book-info.test/books/123")).andRespond(withServerError());
        assertThatThrownBy(() -> client.find("123"))
                .isInstanceOf(BookInfoUnavailableException.class)
                .hasMessageContaining("500");
    }
}
```
```bash
./gradlew test --tests '*BookInfoClientTest*'      # 3개 통과, 네트워크 0번
```

| 기대 (expect) | 응답 (respond) |
|---|---|
| `requestTo(url)` · `method(GET)` | `withSuccess(json, APPLICATION_JSON)` |
| `header("Authorization", ...)` | `withStatus(HttpStatus.NOT_FOUND)` |
| `content().json(...)` (보낸 본문) | `withServerError()` · `withException(new IOException())` (연결 실패) |

---

## 4. 다른 방법들

| 도구 | 특징 |
|---|---|
| **MockRestServiceServer** | 스프링 내장, RestClient/RestTemplate 전용, 가볍다 (이 장) |
| **WireMock** | 진짜 HTTP 서버를 띄워 흉내 → HTTP 클라이언트 종류와 상관없음, 지연·타임아웃 흉내 |
| Testcontainers + MockServer | 컨테이너로 가짜 서버 |
| 계약 테스트 (Spring Cloud Contract, Pact) | "서로 약속한 API 모양" 을 양쪽에서 검증 (팀이 나뉠 때) |

### 타임아웃도 테스트하고 싶다면
MockRestServiceServer 는 네트워크를 안 거쳐서 타임아웃을 흉내 내지 못해요. WireMock 의 `withFixedDelay(5000)` 으로 "5초 뒤 응답" 을 만들고 `ResourceAccessException`(read timeout)이 나는지 확인해요.

---

## ✏️ 연습문제

**1.** 상대 API 가 `429 Too Many Requests` 를 주면 `BookInfoUnavailableException` 이 나게 하려면 `onStatus` 를 어떻게 추가할까요?

<details>
<summary>정답 보기</summary>

```java
.onStatus(status -> status.value() == 429, (req, res) -> {
    throw new BookInfoUnavailableException("요청이 너무 많대요. 잠시 뒤에 다시: " + res.getHeaders().getFirst("Retry-After"));
})
```
</details>

**2.** 그 경우를 테스트하는 코드를 쓰세요.

<details>
<summary>정답 보기</summary>

```java
server.expect(requestTo("http://book-info.test/books/1")).andRespond(withStatus(HttpStatus.TOO_MANY_REQUESTS));
assertThatThrownBy(() -> client.find("1")).isInstanceOf(BookInfoUnavailableException.class);
```
</details>

**3.** 외부 API 를 부르는 Service 를 테스트할 때 (1) BookInfoClient 를 Mockito 로 가짜로 하는 방법과 (2) MockRestServiceServer 로 하는 방법은 각각 무엇을 확인하나요?

<details>
<summary>정답 보기</summary>

(1) Service 의 **판단 규칙** (책 정보가 없으면 어떻게 하나) — 빠르고 간단. (2) **HTTP 호출 코드 자체** (주소, JSON 변환, 상태코드 처리)가 맞는지. 둘 다 쓰는 게 좋아요: Client 는 (2)로, Service 는 (1)로.
</details>

---

## ✅ 정리
- 외부 API 의 상태코드는 **우리 예외** 로 바꾸고, 타임아웃은 필수
- `MockRestServiceServer.bindTo(builder)` 로 가짜 응답: 성공·404·500·연결 실패
- 타임아웃·지연 흉내는 WireMock

---

👈 [05. Testcontainers 로 MySQL](05-Testcontainers로MySQL.md) · 👉 다음 (2부): [07. N+1 깊게](07-N더하기1깊게.md)
