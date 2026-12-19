# 05. 로그인 방식 — HTTP Basic · 폼 로그인과 세션

## 🎯 이 장을 마치면
- 로그인 방법 **세 가지(Basic · 세션 · 토큰)** 를 비교해요
- 브라우저에서 `/login` 화면으로 로그인하고 **세션 쿠키(`JSESSIONID`)** 가 오가는 걸 봐요
- 로그아웃, 세션 고정 공격 방어가 어떻게 되는지 알아요

💻 실습: 브라우저 `http://localhost:8080/login`

---

## 1. 세 가지 로그인 방식 한눈에

| | ① HTTP Basic | ② 폼 로그인 + 세션 | ③ JWT 토큰 (7장) |
|---|---|---|---|
| 보내는 것 | 매번 `아이디:비번` | 처음 한 번 비번 → 이후 쿠키 | 처음 한 번 비번 → 이후 토큰 |
| 어디에 | `Authorization: Basic ...` | `Cookie: JSESSIONID=...` | `Authorization: Bearer ...` |
| 서버가 기억? | ❌ | ⭕ (세션) | ❌ (토큰 안에 정보) |
| 잘 맞는 곳 | 테스트, 서버끼리 | 브라우저 웹사이트 | 앱, 프론트·백 분리 API |
| 이 프로젝트 설정 | `.httpBasic(...)` | `.formLogin(...)` | `.oauth2ResourceServer(...)` |

이 프로젝트는 **세 가지를 모두 켜 뒀어요.** 요청에 무엇이 붙어 있느냐에 따라 맞는 경비원이 처리해요.

---

## 2. 폼 로그인 + 세션 직접 해 보기 🍪

### ① 브라우저로 로그인 화면 열기
`http://localhost:8080/login` → 시큐리티가 자동으로 만든 **"Please sign in"** 화면이 나와요.

- Username: `user@example.com` / Password: `user1234` → Sign in
- 로그인되면 `/security/me` 로 이동해서 내 정보 JSON 이 보여요 (`defaultSuccessUrl("/security/me", true)`)

### ② 개발자 도구로 쿠키 보기
F12 → **Application**(크롬) → Cookies → `localhost:8080`
```
JSESSIONID   F8EB3FC460B868E37B3B1FC4C5550C5B   HttpOnly ✓
```
이제 브라우저는 이 사이트에 요청할 때마다 이 쿠키를 **자동으로** 붙여요. 서버는 쿠키 번호로 세션(메모장)을 찾아서 "아 user 구나" 해요.

### ③ curl 로 같은 흐름 따라 하기
```bash
# 1. 로그인 화면에서 CSRF 토큰과 쿠키 받기 (로그인 폼도 CSRF 로 지켜져요 — 10장)
curl -c cj.txt -b cj.txt localhost:8080/login | grep _csrf
# 2. 로그인 (폼 전송)
curl -i -c cj.txt -b cj.txt -X POST localhost:8080/login \
     -d "username=user@example.com&password=user1234&_csrf=받은토큰"
#   HTTP/1.1 302
#   Location: http://localhost:8080/security/me
# 3. 쿠키만 들고 요청
curl -b cj.txt localhost:8080/security/me
#   {"email":"user@example.com","authorities":["ROLE_USER","FACTOR_PASSWORD"],"loginType":"PASSWORD"}
```
`-c` 는 쿠키 저장, `-b` 는 쿠키 보내기 (브라우저가 하는 일을 손으로).

---

## 3. 세션은 어떻게 동작해요?

```
[로그인 성공]
  서버 메모리: 세션 저장소 { "F8EB...": SecurityContext(user@example.com, ROLE_USER) }
  응답 헤더 : Set-Cookie: JSESSIONID=F8EB...; Path=/; HttpOnly

[다음 요청]
  요청 헤더 : Cookie: JSESSIONID=F8EB...
  SecurityContextHolderFilter: 세션에서 SecurityContext 꺼내서 주머니에 → 로그인 상태!
```

| 쿠키 옵션 | 뜻 | 왜 중요? |
|---|---|---|
| `HttpOnly` | 자바스크립트로 못 읽음 | XSS 로 쿠키 훔치기 막기 |
| `Secure` | HTTPS 에서만 보냄 | 도청 막기 (운영에선 꼭) |
| `SameSite=Lax` | 다른 사이트에서 시작한 요청엔 (거의) 안 붙임 | CSRF 줄이기 (10장) |
| `Max-Age` | 언제까지 | 안 적으면 브라우저 닫을 때까지 |

> 💡 세션은 기본 30분 동안 요청이 없으면 사라져요. `server.servlet.session.timeout=30m` 로 바꿀 수 있어요.

### 세션 고정 공격 (Session Fixation) — 시큐리티가 알아서 막아요
해커가 자기가 아는 세션 번호를 피해자 브라우저에 심어 두고, 피해자가 로그인하면 그 번호로 같이 들어오는 공격이에요.
시큐리티는 **로그인 성공 순간 세션 번호를 새로 바꿔요.** 로그인 전후로 `JSESSIONID` 값을 비교해 보세요 — 달라져요.

---

## 4. 로그아웃

```java
.logout(logout -> logout.logoutSuccessUrl("/security/public/hello"))
```
- `POST /logout` → 세션 삭제 + 쿠키 무효화 + 주머니 비우기
- **GET 이 아니라 POST** 예요. GET 이면 `<img src="/logout">` 하나로 남을 로그아웃시킬 수 있어서
- CSRF 토큰도 필요해요 (토큰 없이 보내면 403). 브라우저에서는 `http://localhost:8080/logout` 을 열면 확인 화면이 나와요

---

## 5. 그럼 Basic 과 JWT 는 세션을 만들까요?

- **Basic**: 매 요청마다 비밀번호로 확인하니 세션이 필요 없어요. 이 설정에서는 세션에 저장하지 않아요
- **JWT**: 토큰에 정보가 다 있어서 세션 필요 없음 (**무상태, stateless**)

API 전용 서버라면 보통 세션을 아예 안 쓰게 설정해요.
```java
.sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
```
이 프로젝트는 폼 로그인(세션)도 보여 주려고 켜 두지 않았어요.

---

## 6. 어떤 걸 써야 해요?

```
화면도 스프링이 그려요 (Thymeleaf 등)        → 폼 로그인 + 세션
화면은 React/Flutter, 스프링은 API 만         → JWT (또는 세션 쿠키 + CSRF)
다른 서버가 우리 API 를 불러요 (서버끼리)     → API 키, Basic, OAuth2 Client Credentials
```

> 💡 "JWT 가 무조건 좋다" 는 아니에요. 웹 브라우저만 쓰는 서비스라면 **HttpOnly 세션 쿠키** 가 오히려 더 안전하고 간단한 경우가 많아요. 7장에서 비교해요.

---

## ⚠️ 자주 하는 실수

| 증상 | 원인 |
|---|---|
| 로그인했는데 다음 요청이 또 401 | 쿠키를 안 보냄 (curl `-b`, fetch `credentials: 'include'`) |
| 로그인 폼 POST 가 403 | 폼에 `_csrf` 값이 없음 |
| `/logout` 을 GET 으로 열었더니 로그아웃이 안 됨 | 기본은 POST. 확인 화면에서 버튼을 눌러야 해요 |
| 서버 재시작하면 다 로그아웃 | 세션이 서버 메모리에 있어서. 여러 대 / 유지가 필요하면 Spring Session + Redis |

---

## ✏️ 연습문제

**1.** 폼 로그인에 성공한 응답의 상태코드와 `Location` 헤더는?

<details>
<summary>정답 보기</summary>

`302` + `Location: http://localhost:8080/security/me`. 302 는 "저쪽으로 가세요" (리다이렉트). 브라우저가 자동으로 따라가요.
</details>

**2.** 세션 쿠키에 `HttpOnly` 가 없으면 어떤 공격에 약해질까요?

<details>
<summary>정답 보기</summary>

XSS. 해커가 게시판 등에 심은 자바스크립트가 `document.cookie` 로 세션 번호를 훔쳐 가서 그 사람인 척할 수 있어요.
</details>

**3.** 같은 브라우저에서 로그인 전 `JSESSIONID` 와 로그인 후 값이 다른 이유는?

<details>
<summary>정답 보기</summary>

세션 고정 공격을 막으려고 시큐리티가 로그인 성공 순간 세션 번호를 새로 발급하기 때문이에요.
</details>

**4.** 모바일 앱에서는 왜 세션 쿠키보다 토큰을 많이 쓸까요?

<details>
<summary>정답 보기</summary>

쿠키는 브라우저가 자동으로 관리해 주는 기능이라 앱에서는 직접 저장·전송을 구현해야 하고, 서버를 여러 대로 늘릴 때 세션 공유가 필요하기 때문이에요. 토큰은 헤더에 붙이기만 하면 되고 서버가 상태를 안 가져서 확장이 쉬워요.
</details>

---

## ✅ 정리
- Basic = 매번 비밀번호 / 세션 = 쿠키 번호표 / JWT = 도장 찍힌 출입증
- 폼 로그인 성공 → `Set-Cookie: JSESSIONID` → 브라우저가 자동으로 붙여 보냄
- 쿠키는 `HttpOnly`, `Secure`, `SameSite` 로 지켜요
- 로그아웃은 POST + CSRF. 로그인할 때 세션 번호는 새로 바뀜(세션 고정 방어)

---

👈 [04. 회원가입과 비밀번호](04-회원가입과비밀번호.md) · 👉 다음: [06. 역할과 권한](06-역할과권한.md)
