# 08. 쿠키 · 세션 · CORS — 브라우저와 서버의 약속

## 🎯 이 장을 마치면
- **쿠키** 가 어떻게 저장되고 자동으로 보내지는지 헤더로 설명해요
- 쿠키 속성(`Domain`, `Path`, `Max-Age`, `HttpOnly`, `Secure`, `SameSite`)을 알아요
- **동일 출처 정책** 과 **CORS** 를 네트워크 관점(헤더 주고받기)에서 이해해요

> 💡 이 장은 "네트워크에서 무슨 일이 일어나는지" 에 집중해요. 스프링으로 설정하는 방법은 [스프링 시큐리티 5장(세션)](../스프링시큐리티/05-로그인방식-세션과Basic.md), [10장(CORS·CSRF)](../스프링시큐리티/10-CORS와CSRF.md) 에 있어요.

---

## 1. 쿠키 = 서버가 브라우저에 맡겨 둔 메모 🍪

HTTP 는 기억력이 없어요 (6장). 그래서 서버가 브라우저에 **작은 메모** 를 맡겨 두고, 브라우저가 다음 요청마다 **자동으로** 돌려줘요.

```
① 응답 (서버 → 브라우저)
HTTP/1.1 302
Set-Cookie: JSESSIONID=F8EB3FC4...; Path=/; HttpOnly

② 이후 같은 사이트로 가는 모든 요청 (브라우저 → 서버)
GET /security/me HTTP/1.1
Cookie: JSESSIONID=F8EB3FC4...
```
- 서버는 `Set-Cookie` 헤더로 "저장해 줘"
- 브라우저는 조건(도메인·경로·만료)에 맞으면 `Cookie` 헤더에 **알아서** 붙여요
- 개발자 도구 → Application(크롬) → Cookies 에서 볼 수 있어요

### 쿠키 속성
| 속성 | 뜻 | 예 |
|---|---|---|
| `Domain` | 어느 도메인에 보낼지 | `Domain=example.com` → `api.example.com` 에도 |
| `Path` | 어느 경로에 보낼지 | `Path=/auth` → `/auth/...` 요청에만 |
| `Max-Age` / `Expires` | 언제까지 | 없으면 브라우저 닫을 때까지 (세션 쿠키) |
| `HttpOnly` | 자바스크립트로 못 읽음 | XSS 로 훔치기 방지 |
| `Secure` | HTTPS 에서만 보냄 | 도청 방지 |
| `SameSite` | 다른 사이트에서 시작한 요청에 붙일지 | `Strict` / `Lax`(기본) / `None`(+Secure 필수) |

> 💡 쿠키는 **매 요청마다** 따라가요. 크게 만들면 모든 요청이 무거워져요 (쿠키 하나 최대 약 4KB).

---

## 2. 세션 = 쿠키에는 번호만, 내용은 서버에

```
브라우저 쿠키:  JSESSIONID=F8EB3FC4        ← 번호표만
서버 메모리:    F8EB3FC4 → {user: "user@example.com", 장바구니: [...]}
```
- 쿠키에 "user=admin" 같은 내용을 직접 넣으면 사용자가 바꿀 수 있어요 → **번호만** 주고 내용은 서버에
- 번호는 추측할 수 없는 긴 무작위 값이어야 해요
- JWT 를 쿠키에 넣는 방법도 있어요 (그땐 서명 덕분에 내용을 넣어도 위조는 못 함)

---

## 3. 동일 출처 정책 (Same-Origin Policy)

**출처(Origin) = 규칙(scheme) + 호스트 + 포트**

| 페이지 | 요청 대상 | 같은 출처? |
|---|---|---|
| `http://localhost:5173` | `http://localhost:5173/api` | ⭕ |
| `http://localhost:5173` | `http://localhost:8080/api` | ❌ 포트 다름 |
| `https://example.com` | `http://example.com` | ❌ 규칙 다름 |
| `https://example.com` | `https://api.example.com` | ❌ 호스트 다름 |

브라우저는 **다른 출처** 로 보낸 자바스크립트 요청의 **응답을 읽지 못하게** 막아요.
왜? 내가 은행에 로그인한 상태로 나쁜 사이트를 열었을 때, 그 사이트의 스크립트가 은행 API 를 불러 내 잔액을 **읽어 가면** 안 되니까요.

---

## 4. CORS = 서버가 "이 출처는 괜찮아" 라고 헤더로 허락

### 간단한 요청
```
GET /books                         (페이지 출처: http://localhost:5173)
Origin: http://localhost:5173

HTTP/1.1 200
Access-Control-Allow-Origin: http://localhost:5173     ← 이게 있으면 브라우저가 JS 에게 응답을 보여 줌
```

### 사전 요청 (Preflight) — 조심스러운 요청 전에 먼저 묻기
`Authorization` 헤더, `Content-Type: application/json`, PUT/DELETE 등이면 브라우저가 **OPTIONS 를 먼저** 보내요.
```
OPTIONS /security/me
Origin: http://localhost:5173
Access-Control-Request-Method: GET
Access-Control-Request-Headers: Authorization

HTTP/1.1 200
Access-Control-Allow-Origin: http://localhost:5173
Access-Control-Allow-Methods: GET,POST,PUT,PATCH,DELETE
Access-Control-Allow-Headers: Authorization
Access-Control-Max-Age: 3600            ← 이 답을 1시간 기억 (매번 묻지 않게)
```
(이 프로젝트 서버에 실제로 보내서 받은 값이에요. 허락 안 된 출처면 403)

```
브라우저 ── OPTIONS (물어보기) ──▶ 서버  "괜찮아" ──▶ 브라우저 ── 진짜 GET ──▶ 서버
```

| 헤더 | 뜻 |
|---|---|
| `Access-Control-Allow-Origin` | 허락하는 출처 (`*` = 아무나, 쿠키와 같이는 못 씀) |
| `Access-Control-Allow-Methods` | 허락하는 메서드 |
| `Access-Control-Allow-Headers` | 허락하는 요청 헤더 |
| `Access-Control-Allow-Credentials: true` | 쿠키도 같이 보내도 됨 |
| `Access-Control-Max-Age` | 사전 요청 결과 캐시 시간 |

> 💡 **CORS 는 브라우저의 규칙** 이에요. curl, Postman, 서버끼리 통신에서는 CORS 에러가 없어요. "Postman 은 되는데 브라우저만 안 돼요" = 거의 CORS.

### CORS 를 피하는 구조
```
① 개발: Vite 프록시     브라우저 → localhost:5173/api → (Vite 가 대신) → localhost:8080
② 운영: 같은 도메인     https://example.com/ (프론트)  +  https://example.com/api (Nginx → 스프링)
```
브라우저 입장에서 같은 출처라 CORS 가 필요 없어요 (9장 리버스 프록시).

---

## ⚠️ 자주 하는 실수

| 증상 | 원인 |
|---|---|
| 로그인했는데 fetch 요청에 쿠키가 안 붙음 | 다른 출처면 `fetch(url, { credentials: 'include' })` + 서버 `Allow-Credentials` + `SameSite=None; Secure` |
| CORS 설정했는데 PUT 만 실패 | Allow-Methods 에 PUT 없음, 또는 OPTIONS 를 시큐리티가 막음 |
| `Allow-Origin: *` 인데 쿠키 요청 실패 | `*` 와 credentials 는 같이 못 씀 |
| http 에서 `Secure` 쿠키가 저장 안 됨 | Secure 는 https 전용 (localhost 는 예외인 브라우저가 많음) |

---

## ✏️ 연습문제

**1.** `https://shop.com` 페이지에서 `https://api.shop.com` 을 부르면 같은 출처일까요?

<details>
<summary>정답 보기</summary>

아니요. 호스트가 달라서 **다른 출처** → CORS 허락이 필요해요.
</details>

**2.** `Set-Cookie: token=abc; Max-Age=3600; HttpOnly; Secure; SameSite=Strict` 의 뜻을 칸마다 설명하세요.

<details>
<summary>정답 보기</summary>

이름 token 값 abc / 1시간 유효 / 자바스크립트로 못 읽음 / HTTPS 에서만 전송 / 다른 사이트에서 시작한 요청에는 절대 안 붙임.
</details>

**3.** 프론트에서 `Authorization` 헤더를 붙여 GET 을 보냈더니, 개발자 도구 Network 탭에 요청이 두 개(OPTIONS, GET) 보여요. 왜일까요?

<details>
<summary>정답 보기</summary>

`Authorization` 헤더가 붙은 다른 출처 요청이라 브라우저가 먼저 **사전 요청(OPTIONS)** 으로 허락을 물어본 거예요. 허락되면 진짜 GET 을 보내요.
</details>

---

## ✅ 정리
- 쿠키: `Set-Cookie` 로 저장 → `Cookie` 로 자동 전송. 속성으로 범위·보안 조절
- 세션: 쿠키엔 번호만, 내용은 서버에
- 출처 = 규칙 + 호스트 + 포트. 다르면 브라우저가 응답을 막음
- CORS = 서버가 `Access-Control-Allow-*` 헤더로 허락. 조심스러운 요청은 OPTIONS 사전 요청

---

👈 [07. HTTPS 와 TLS](07-HTTPS와TLS.md) · 👉 다음: [09. 프록시 · 로드밸런서 · CDN](09-프록시로드밸런서CDN.md)
