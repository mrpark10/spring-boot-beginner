# 06. ⭐ HTTP 깊게 보기 — 약속된 모양의 글자

## 🎯 이 장을 마치면
- HTTP 요청·응답이 **실제로 어떤 글자** 인지 소켓으로 직접 보내고 받아 봐요
- 요청 줄 · 헤더 · 빈 줄 · 본문의 역할과 `Content-Length` 를 알아요
- 꼭 알아야 할 헤더, keep-alive, HTTP/1.1 · 2 · 3 의 차이를 알아요

💻 실습: `./gradlew -q runNet -Pdemo=NetCh06RawHttp`

> 💡 [백엔드기초 02 HTTP](../백엔드기초/02-HTTP.md) 에서 메서드·상태코드를 배웠다면, 여기서는 **선 위를 흐르는 진짜 모습** 을 봐요.

---

## 1. HTTP 는 그냥 글자예요

TCP 연결(4장) 위에 이런 **글자** 를 써서 보내면 그게 HTTP 요청이에요.

```
GET /books?page=2 HTTP/1.1↵          ① 요청 줄: 메서드 경로 버전
Host: localhost:63234↵               ② 헤더들: "이름: 값"
User-Agent: my-hand↵
Connection: close↵
↵                                    ③ 빈 줄 = "헤더 끝!"
                                     ④ 본문 (GET 은 없음)
```
(`↵` 는 줄바꿈 `\r\n` — HTTP 는 줄 끝에 CR+LF 두 글자를 써요)

서버의 응답도 글자예요.
```
HTTP/1.1 200 OK↵                                 ① 상태 줄: 버전 상태코드 설명
Content-Type: application/json; charset=UTF-8↵   ② 헤더들
Content-Length: 29↵
Connection: close↵
↵                                                ③ 빈 줄
{"youAsked": "/books?page=2"}                    ④ 본문 (정확히 29바이트)
```
위 두 덩어리는 실습을 돌리면 **실제로 화면에 나오는 그대로** 예요.

---

## 2. 직접 보내 보기

```java
String request = "GET /books?page=2 HTTP/1.1\r\n"
        + "Host: localhost:" + port + "\r\n"
        + "User-Agent: my-hand\r\n"
        + "Connection: close\r\n"
        + "\r\n";
try (Socket socket = new Socket("127.0.0.1", port)) {
    socket.getOutputStream().write(request.getBytes(StandardCharsets.UTF_8));
    String response = new String(socket.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
}
```
서버 쪽은 `readLine()` 으로 요청 줄을 읽고, **빈 줄이 나올 때까지** 헤더를 읽은 다음 응답 글자를 써요. 브라우저·curl·스프링이 하는 일이 결국 이거예요.

### 스프링이 대신 해 주던 일
```
"GET /books?page=2"  →  @GetMapping("/books") 메서드 찾기
"page=2"             →  @RequestParam int page
돌려준 객체          →  JSON 글자 + "Content-Type: application/json" + "Content-Length: ..."
```

### 실무에선 HttpClient
```java
HttpResponse<String> res = HttpClient.newHttpClient().send(
        HttpRequest.newBuilder(URI.create("http://localhost:" + port + "/hello")).GET().build(),
        HttpResponse.BodyHandlers.ofString());
res.statusCode();   // 200
res.body();         // {"youAsked": "/hello"}
```
(스프링에서는 `RestClient` 를 많이 써요)

---

## 3. 본문은 어디서 끝나요? — Content-Length

TCP 는 바이트 흐름이라 "본문이 어디서 끝나는지" 몰라요 (4장). 그래서 헤더로 알려 줘요.

| 방법 | 헤더 | 언제 |
|---|---|---|
| 길이를 미리 알려 주기 | `Content-Length: 29` | 보통 |
| 조각으로 나눠 보내기 | `Transfer-Encoding: chunked` | 크기를 미리 모를 때 (스트리밍) |
| 연결을 끊어서 끝 알리기 | `Connection: close` | 옛날 방식 |

> ⚠️ **Content-Length 는 글자 수가 아니라 바이트 수!** UTF-8 에서 한글 한 글자는 3바이트.
> `"안녕"` = 2글자지만 **6바이트**. 틀리면 응답이 잘리거나 다음 요청과 섞여요. (네트워크 과제 4번)

---

## 4. 꼭 알아야 할 헤더

### 요청 헤더
| 헤더 | 뜻 | 예 |
|---|---|---|
| `Host` | 어느 사이트에 온 요청인지 (HTTP/1.1 필수) | `Host: api.example.com` — 서버 한 대가 여러 도메인을 받을 수 있는 이유 |
| `Content-Type` | 내가 보내는 본문의 종류 | `application/json`, `multipart/form-data` |
| `Accept` | 받고 싶은 응답 종류 | `application/json`, `text/html` |
| `Authorization` | 로그인 증표 | `Bearer eyJ...` ([시큐리티 7장](../스프링시큐리티/07-JWT토큰.md)) |
| `Cookie` | 쿠키 (브라우저가 자동) | `JSESSIONID=...` (8장) |
| `User-Agent` | 누가 보냈나 (브라우저 종류) | `Mozilla/5.0 ...`, `curl/8.7.1` |
| `Origin` | 요청을 시작한 페이지의 출처 | CORS 판단 (8장) |

### 응답 헤더
| 헤더 | 뜻 |
|---|---|
| `Content-Type` | 응답 본문 종류 (`application/json; charset=UTF-8`) |
| `Content-Length` | 본문 바이트 수 |
| `Location` | 201 에서 새로 만든 것의 주소, 302 에서 갈 곳 |
| `Set-Cookie` | 쿠키 저장해 줘 |
| `Cache-Control` | 캐시해도 되는지, 얼마나 (9장) |
| `Access-Control-Allow-Origin` | CORS 허락 (8장) |

> 💡 헤더 이름은 **대소문자 구별 없음** (`content-type` 도 OK). HTTP/2 부터는 소문자로 보내요.

---

## 5. keep-alive — 연결 재사용 ♻️

```
HTTP/1.0:  [연결] 요청1 응답1 [끊기]  [연결] 요청2 응답2 [끊기]    ← 매번 handshake 😩
HTTP/1.1:  [연결] 요청1 응답1  요청2 응답2  요청3 응답3 ... [끊기]  ← 기본이 keep-alive
```
- HTTP/1.1 은 기본으로 연결을 유지해요. `Connection: close` 를 보내면 응답 후 끊어요 (실습 코드는 간단히 하려고 close)
- TCP + TLS 악수는 비싸니까(4장, 7장) 재사용이 성능에 아주 중요해요

---

## 6. HTTP/1.1 → 2 → 3

| | HTTP/1.1 (1997) | HTTP/2 (2015) | HTTP/3 (2022) |
|---|---|---|---|
| 모양 | 글자 | **바이너리** (프레임) | 바이너리 |
| 연결 하나에 동시 요청 | ❌ 한 번에 하나 (앞이 느리면 뒤가 기다림) | ⭕ 여러 개 동시에 (멀티플렉싱) | ⭕ |
| 헤더 | 매번 그대로 | 압축 (HPACK) | 압축 (QPACK) |
| 아래 전송 계층 | TCP | TCP | **UDP (QUIC)** |
| 패킷 하나 분실 시 | 그 연결 전체 대기 | TCP 라서 전체 대기 | 그 요청만 대기 |
| 연결 맺기 | TCP + TLS 악수 | TCP + TLS 악수 | 한 번에 (더 빠름) |

> 💡 의미(메서드, 상태코드, 헤더)는 **버전이 달라도 같아요.** 스프링 코드는 그대로이고, Nginx·브라우저가 알아서 고르기 때문에 백엔드 개발자는 "Nginx 에서 HTTP/2 켜기" 정도만 알면 돼요.

---

## 7. 메서드의 성질 — 안전과 멱등

| 메서드 | 안전 (데이터 안 바뀜) | 멱등 (여러 번 해도 결과 같음) | 본문 |
|---|---|---|---|
| GET | ⭕ | ⭕ | 없음 |
| POST | ❌ | ❌ (두 번 → 두 개 생김) | 있음 |
| PUT | ❌ | ⭕ (같은 걸로 두 번 덮어써도 같음) | 있음 |
| PATCH | ❌ | △ (구현에 따라) | 있음 |
| DELETE | ❌ | ⭕ (두 번째는 404 지만 상태는 같음) | 보통 없음 |

> 💡 네트워크가 끊겨서 **응답을 못 받았을 때** 다시 보내도 되는지가 멱등성으로 결정돼요. GET·PUT·DELETE 는 재시도해도 안전, POST 는 중복 주문이 생길 수 있어서 "멱등 키(Idempotency-Key)" 같은 장치를 써요.

---

## ⚠️ 자주 하는 실수

| 증상 | 원인 |
|---|---|
| POST JSON 이 415 Unsupported Media Type | `Content-Type: application/json` 빠짐 |
| 한글 응답이 `???` | `Content-Type` 에 `charset=UTF-8` 없음 |
| 직접 만든 서버 응답이 잘림 | Content-Length 를 글자 수로 계산 |
| 줄바꿈을 `\n` 만 씀 | HTTP 는 `\r\n` (대부분 관대하지만 규칙은 CRLF) |
| GET 으로 데이터 삭제 | 안전한 메서드여야 할 GET 을 크롤러·미리보기가 눌러 버려요 |

---

## ✏️ 연습문제

**1.** 다음 요청의 메서드, 경로, 쿼리, 버전은? `PUT /books/7?force=true HTTP/1.1`

<details>
<summary>정답 보기</summary>

메서드 PUT, 경로 `/books/7`, 쿼리 `force=true`, 버전 `HTTP/1.1`. (네트워크 과제 2번이 이걸 코드로!)
</details>

**2.** 본문이 `{"msg":"안녕"}` 일 때 Content-Length 는?

<details>
<summary>정답 보기</summary>

영어·기호 `{"msg":""}` 10바이트 + 한글 2글자 × 3바이트 = **16바이트**.
</details>

**3.** 헤더와 본문은 무엇으로 구분하나요?

<details>
<summary>정답 보기</summary>

**빈 줄** (`\r\n\r\n` — 마지막 헤더 줄 끝 + 빈 줄).
</details>

**4.** 결제 요청(POST)을 보냈는데 타임아웃으로 응답을 못 받았어요. 앱이 자동으로 다시 보내면 어떤 문제가 생길 수 있을까요?

<details>
<summary>정답 보기</summary>

첫 요청이 사실 서버에서 처리됐다면 **두 번 결제** 될 수 있어요. POST 는 멱등이 아니라서, 요청마다 고유한 멱등 키를 붙여 서버가 중복을 걸러 내게 해요.
</details>

---

## ✅ 정리
- HTTP = TCP 위의 약속된 글자: **요청 줄 / 헤더 / 빈 줄 / 본문**
- 본문 끝은 `Content-Length`(**바이트**) 또는 chunked
- 핵심 헤더: Host, Content-Type, Accept, Authorization, Cookie / Location, Set-Cookie, Cache-Control
- HTTP/1.1 keep-alive → HTTP/2 멀티플렉싱 → HTTP/3 은 UDP(QUIC). 의미는 같음
- GET·PUT·DELETE 는 멱등, POST 는 아님

---

👈 [05. DNS](05-DNS.md) · 👉 다음: [07. HTTPS 와 TLS](07-HTTPS와TLS.md)
