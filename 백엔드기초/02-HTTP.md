# 02. HTTP — 클라이언트와 서버의 대화 규칙

## 🎯 이 문서를 읽으면
- HTTP 요청/응답이 실제로 어떻게 생겼는지 알아요
- 메서드, 상태코드, 헤더를 제대로 골라 쓸 수 있어요
- 쿠키가 뭔지, HTTP 가 왜 "기억을 못 하는지" 알아요

---

## 1. HTTP 가 뭐예요?

**H**yper**T**ext **T**ransfer **P**rotocol — 클라이언트와 서버가 대화하는 **약속된 형식**이에요.

📝 **비유**: 관공서 **서류 양식**. 정해진 칸에 정해진 방식으로 써야 처리해 줘요.

---

## 2. 요청(Request)의 생김새

실제로 인터넷을 타고 가는 **글자** 그대로예요.

```http
POST /lesson4/todos HTTP/1.1                    ← ① 시작줄: 메서드 + 경로 + 버전
Host: localhost:8080                            ← ② 헤더들 (부가 정보)
Content-Type: application/json
Authorization: Bearer eyJhbGciOi...
                                                ← ③ 빈 줄 (헤더 끝!)
{"title": "스프링 공부하기", "done": false}         ← ④ 본문 (Body)
```

| 부분 | 내용 | 스프링에서 꺼내는 법 |
|---|---|---|
| 메서드 | GET, POST... | `@GetMapping`, `@PostMapping` |
| 경로 | `/lesson4/todos` | `@RequestMapping`, `@PathVariable` |
| 쿼리 | `?page=2` | `@RequestParam` |
| 헤더 | `Authorization: ...` | `@RequestHeader("Authorization")` |
| 본문 | JSON | `@RequestBody` |

## 3. 응답(Response)의 생김새

```http
HTTP/1.1 201 Created                            ← ① 상태줄: 버전 + 상태코드
Content-Type: application/json                  ← ② 헤더들
Location: /lesson4/todos/1
                                                ← ③ 빈 줄
{"id": 1, "title": "스프링 공부하기", "done": false} ← ④ 본문
```

> 🧪 `requests.http` 에서 ▶ 누르면 결과 창에서 이 모양 그대로 볼 수 있어요!

---

## 4. HTTP 메서드

| 메서드 | 뜻 | 본문 | 안전 | 멱등 | 예시 |
|---|---|---|---|---|---|
| **GET** | 조회 | ❌ | ✅ | ✅ | 게시글 보기 |
| **POST** | 생성 (또는 처리) | ✅ | ❌ | ❌ | 게시글 쓰기, 로그인 |
| **PUT** | **전체** 교체 | ✅ | ❌ | ✅ | 프로필 전체 수정 |
| **PATCH** | **일부** 수정 | ✅ | ❌ | ❌* | 닉네임만 수정 |
| **DELETE** | 삭제 | ❌ | ❌ | ✅ | 게시글 삭제 |

### 어려운 단어 풀이
- **안전(Safe)**: 서버의 데이터를 **안 바꿈**. 100번 불러도 아무 일 없음
- **멱등(Idempotent)**: **여러 번 해도 결과가 한 번 한 것과 같음**

```
DELETE /posts/3   → 1번째: 삭제됨 / 2번째: 이미 없음 → 결과적으로 "3번 없음" 상태는 같다 ✅ 멱등
POST   /posts     → 1번째: 글 1개 / 2번째: 글 2개 → 할 때마다 늘어남 ❌ 멱등 아님
```

> 💡 **왜 중요해요?** 네트워크가 끊겨서 "요청이 갔나?" 모를 때,
> **멱등한 요청은 그냥 다시 보내도 안전**해요. POST 는 다시 보내면 **결제가 두 번** 될 수도!

### PUT vs PATCH
```json
// 원래 데이터
{"name": "철수", "age": 17, "school": "대마고"}

// PUT  /users/1  {"name": "영희"}
→ {"name": "영희", "age": null, "school": null}   ← 통째로 갈아끼움! 안 보낸 건 사라짐

// PATCH /users/1  {"name": "영희"}
→ {"name": "영희", "age": 17, "school": "대마고"}  ← 보낸 것만 바뀜
```

### GET vs POST — 자주 하는 실수
| | GET | POST |
|---|---|---|
| 데이터 위치 | URL (`?id=3`) — **다 보임** | 본문 — 주소창엔 안 보임 |
| 길이 제한 | 있음 (URL 길이) | 사실상 없음 |
| 브라우저 기록/캐시 | 남음 | 안 남음 |
| **비밀번호 보내기** | ❌ **절대 안 됨** | ✅ (HTTPS 와 함께) |

---

## 5. 상태코드 — 전체 지도

| 범위 | 뜻 | 기억법 |
|---|---|---|
| **1xx** | 처리 중 | (거의 안 봄) |
| **2xx** | 성공 | 😊 |
| **3xx** | 다른 데로 가세요 | ↪️ |
| **4xx** | **클라이언트** 잘못 | 🙅 네 탓 |
| **5xx** | **서버** 잘못 | 😱 내 탓 |

### 꼭 알아야 하는 것들
| 코드 | 이름 | 언제 |
|---|---|---|
| **200** | OK | 일반적인 성공 |
| **201** | Created | POST 로 새로 만들었을 때 |
| **204** | No Content | 성공했는데 돌려줄 게 없을 때 (DELETE) |
| **301/302** | Moved | 주소가 바뀜, 새 주소로 가세요 |
| **304** | Not Modified | 캐시 그대로 써도 돼요 |
| **400** | Bad Request | 요청 형식이 틀림, 필수 값 누락 |
| **401** | Unauthorized | **누군지 모름** (로그인 안 함 / 토큰 만료) |
| **403** | Forbidden | **누군지 알지만 권한 없음** |
| **404** | Not Found | 없는 주소 / 없는 데이터 |
| **405** | Method Not Allowed | GET 만 되는 곳에 POST 보냄 |
| **409** | Conflict | 충돌 (이미 있는 아이디로 가입) |
| **415** | Unsupported Media Type | `Content-Type` 이 틀림 |
| **429** | Too Many Requests | 너무 자주 요청함 |
| **500** | Internal Server Error | 서버 코드에서 예외 터짐 (버그!) |
| **502/503** | Bad Gateway / Unavailable | 서버가 죽었거나 점검 중 |

### 🔥 401 vs 403 — 면접 단골
```
🏢 회사 건물

401: 출입증이 없어요       → "누구세요? 출입증 찍고 오세요"  (로그인 하세요)
403: 출입증은 있는데...     → "인턴은 사장실 못 들어가요"     (권한 없음)
```

---

## 6. 헤더 — 편지 봉투에 적는 정보

### 자주 쓰는 헤더
| 헤더 | 방향 | 뜻 | 예시 |
|---|---|---|---|
| `Content-Type` | 양쪽 | **본문이 어떤 형식인지** | `application/json` |
| `Accept` | 요청 | 이런 형식으로 주세요 | `application/json` |
| `Authorization` | 요청 | 내가 누군지 (토큰) | `Bearer eyJhbG...` |
| `Cookie` | 요청 | 저장해둔 쿠키 | `SESSION=abc123` |
| `Set-Cookie` | 응답 | 이거 저장해 두세요 | `SESSION=abc123; HttpOnly` |
| `Location` | 응답 | 새로 만든 건 여기 있어요 | `/todos/1` |
| `Cache-Control` | 응답 | 캐시해도 되는지 | `no-cache`, `max-age=3600` |
| `User-Agent` | 요청 | 어떤 프로그램이 보냈는지 | `Mozilla/5.0 ...`, `okhttp/4.12` |

### 스프링에서 헤더 다루기
```java
// 요청 헤더 읽기
@GetMapping("/me")
public String me(@RequestHeader("Authorization") String token) {
    return "받은 토큰: " + token;
}

// 응답 헤더 넣기
@PostMapping("/todos")
public ResponseEntity<Todo> create(@RequestBody TodoRequest request) {
    Todo todo = ...;
    return ResponseEntity
            .created(URI.create("/todos/" + todo.getId()))  // 201 + Location 헤더
            .body(todo);
}
```

> 😱 **415 에러가 나요!** → POST 할 때 `Content-Type: application/json` 헤더를 빼먹은 거예요.

---

## 7. HTTP 는 기억력이 없다 (Stateless)

HTTP 는 **요청 하나하나가 완전히 독립적**이에요. 서버는 방금 누가 왔었는지 **기억 못 해요**.

```
요청 1: "로그인할게요. 철수예요"   → 서버: "네 철수님 환영해요"
요청 2: "내 정보 보여주세요"        → 서버: "누구세요?" 🤔
```

### 장점
- 서버를 10대로 늘려도 **아무 서버나** 요청을 처리할 수 있음 (확장이 쉬움)

### 그럼 로그인은 어떻게 유지해요?
→ **매 요청마다 "나 누구야" 증표를 같이 보내요.**
- **쿠키 + 세션**: 서버가 준 번호표를 쿠키에 저장해서 매번 보냄
- **토큰 (JWT)**: 서버가 준 토큰을 `Authorization` 헤더에 매번 넣음

👉 자세한 건 [06. 인증과 인가](06-인증과인가.md)

---

## 8. 쿠키 (Cookie)

서버가 "**이거 들고 있다가 다음에 올 때 보여줘**" 하고 브라우저에 맡기는 작은 데이터예요.

```
① 응답: Set-Cookie: SESSION=abc123; HttpOnly; Secure
② 브라우저가 저장 🍪
③ 다음 요청부터 자동으로: Cookie: SESSION=abc123
```

| 옵션 | 뜻 |
|---|---|
| `HttpOnly` | 자바스크립트로 못 읽음 → 해킹(XSS)으로 훔쳐가기 어려움 |
| `Secure` | HTTPS 에서만 보냄 |
| `SameSite` | 다른 사이트에서 온 요청엔 안 보냄 → CSRF 방어 |
| `Max-Age` | 몇 초 동안 유지 |

> 💡 쿠키를 자동으로 저장·전송하는 건 **브라우저**의 기능이에요. 모바일 앱이나 다른 서버는 직접 관리해야 해요.
> 그래서 앱용 API 서버는 보통 쿠키 대신 **토큰을 `Authorization` 헤더에** 넣는 방식을 많이 써요.

---

## 9. HTTP 버전 (참고)

| 버전 | 특징 |
|---|---|
| HTTP/1.1 | 지금도 가장 많이 씀. 텍스트 기반 |
| HTTP/2 | 한 연결로 여러 요청 동시에 → 빠름 |
| HTTP/3 | UDP 기반(QUIC) → 더 빠름 |

우리가 코드 짤 때는 **차이를 신경 쓸 일이 거의 없어요.** (서버/브라우저가 알아서 함)

---

## ✅ 정리
- 요청 = **메서드 + 경로 + 헤더 + 본문**, 응답 = **상태코드 + 헤더 + 본문**
- **멱등**한 요청(GET/PUT/DELETE)은 재시도해도 안전
- **401 = 누구세요?**, **403 = 권한 없어요**
- POST 할 땐 `Content-Type: application/json`
- HTTP 는 **기억 못 함** → 매 요청마다 인증 정보를 보내야 함

---

👈 이전: [01. 네트워크](01-인터넷과네트워크.md) · 👉 다음: [03. REST API 설계](03-REST-API설계.md)
