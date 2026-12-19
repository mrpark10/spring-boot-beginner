# 10. CORS 와 CSRF — 다른 주소에서 오는 요청 다루기

## 🎯 이 장을 마치면
- **CORS** 에러가 왜 나는지, 서버에서 어떻게 허락하는지 알아요
- **CSRF** 공격이 무엇이고, 언제 막아야 하고 언제 꺼도 되는지 판단해요
- 이 프로젝트의 "Authorization 헤더가 있으면 CSRF 검사 안 함" 규칙을 이해해요

💻 코드: `SecurityConfig.java` 의 `.cors(...)`, `.csrf(...)`, `corsConfigurationSource()`

> 💡 둘 다 "다른 사이트" 와 관련된 거라 이름이 비슷하지만 **완전히 다른 문제** 예요.
> - CORS = "우리 API 를 **다른 주소의 프론트엔드** 가 불러도 돼?" (허락의 문제)
> - CSRF = "**나쁜 사이트가 몰래** 우리 사용자 이름으로 요청을 보내면?" (공격의 문제)

---

## 1. CORS — 같은 출신만 받아 주는 브라우저 🌐

### 출처(Origin) = 규칙 + 주소 + 포트
```
http://localhost:5173   ← React 개발 서버 (frontend-beginner)
http://localhost:8080   ← 스프링 서버
         ↑ 포트가 다르면 "다른 출처" 예요!
```

브라우저에는 **동일 출처 정책(Same-Origin Policy)** 이 있어요. 5173 에서 뜬 페이지의 자바스크립트가 8080 에 요청하면, 브라우저가 **응답을 막아요.**
```
Access to fetch at 'http://localhost:8080/security/me' from origin 'http://localhost:5173'
has been blocked by CORS policy: No 'Access-Control-Allow-Origin' header is present...
```
> 💡 서버는 요청을 받고 응답도 했어요. **브라우저가** 자바스크립트에게 보여 주지 않는 거예요. 그래서 curl, Postman 에서는 CORS 에러가 안 나요!

### CORS = 서버가 "이 출처는 괜찮아요" 라고 허락해 주기
```java
@Bean
public CorsConfigurationSource corsConfigurationSource() {
    CorsConfiguration config = new CorsConfiguration();
    config.setAllowedOrigins(List.of("http://localhost:5173"));          // 허락할 출처
    config.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE"));
    config.setAllowedHeaders(List.of("Authorization", "Content-Type"));   // 허락할 헤더
    config.setMaxAge(3600L);                                              // 사전 요청 결과 1시간 기억
    UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
    source.registerCorsConfiguration("/security/**", config);
    return source;
}
```
```java
.cors(Customizer.withDefaults())   // 위 Bean 을 경비원 줄에 연결
```

### 사전 요청 (Preflight) ✈️
`Authorization` 헤더를 붙이거나 JSON 을 POST 하면 브라우저가 **먼저 OPTIONS 로 물어봐요.**
```
브라우저 → OPTIONS /security/me
           Origin: http://localhost:5173
           Access-Control-Request-Method: GET
           Access-Control-Request-Headers: Authorization
서버     → 200
           Access-Control-Allow-Origin: http://localhost:5173
           Access-Control-Allow-Methods: GET,POST,PUT,PATCH,DELETE
           Access-Control-Allow-Headers: Authorization
           Access-Control-Max-Age: 3600
브라우저 → (허락 받았으니) 진짜 GET /security/me
```
허락 안 된 출처면?
```bash
curl -i -X OPTIONS localhost:8080/security/me -H "Origin: http://evil.example.com" -H "Access-Control-Request-Method: GET"
# HTTP/1.1 403
```

> ⚠️ `setAllowedOrigins(List.of("*"))` (아무나) 는 편하지만 위험해요. 특히 쿠키를 쓰는 경우(`allowCredentials`)엔 `*` 를 쓸 수도 없어요. **정확한 주소만** 적어요.

> 💡 **CORS 를 아예 안 겪는 방법**: 프론트 개발 서버의 프록시(Vite `server.proxy`)를 쓰면 브라우저 입장에서 같은 출처가 돼요. frontend-beginner 의 library-app 이 이 방식이에요. 운영에서는 Nginx 가 같은 도메인으로 묶어 주기도 해요 ([AWS 8장](../AWS배포/08-Nginx도메인HTTPS.md)).

---

## 2. CSRF — 남의 손을 빌린 요청 🎣

### 공격 시나리오
```
1. 철수가 bank.com 에 로그인 (브라우저에 세션 쿠키 저장)
2. 철수가 evil.com 을 구경함. 그 페이지 안에 숨겨진 폼:
   <form action="https://bank.com/transfer" method="POST">
     <input name="to" value="해커"><input name="amount" value="1000000">
   </form>
   <script>document.forms[0].submit()</script>
3. 브라우저는 bank.com 으로 가는 요청에 쿠키를 **자동으로** 붙임
4. bank.com: "철수 쿠키네, 철수가 보낸 거구나" → 송금 😱
```
핵심: **쿠키는 브라우저가 자동으로 붙인다** 는 점을 악용해요.

### 막는 방법 — CSRF 토큰
서버가 화면을 줄 때 **예측 불가능한 토큰** 을 같이 주고, 바꾸는 요청(POST/PUT/DELETE)에는 그 토큰을 꼭 넣게 해요.
evil.com 은 bank.com 화면 속 토큰을 읽을 수 없어서(동일 출처 정책) 맞는 토큰을 못 넣어요.

5장의 로그인 화면 HTML 에도 들어 있어요.
```html
<input name="_csrf" type="hidden" value="CdcgbwptoZkg..." />
```

### 시큐리티는 기본으로 켜져 있어요
- GET, HEAD, OPTIONS: 검사 안 함 (읽기만 하니까)
- POST, PUT, PATCH, DELETE: 토큰 없으면 **403**

---

## 3. 그럼 API 서버는 CSRF 를 꺼야 해요?

**"로그인 정보가 자동으로 붙느냐"** 로 판단해요.

| 로그인 방식 | 브라우저가 자동으로 붙임? | CSRF 위험 | 판단 |
|---|---|---|---|
| 세션 쿠키 | ⭕ | 있음 | **CSRF 켜기** |
| JWT 를 쿠키에 저장 | ⭕ | 있음 | **CSRF 켜기** (또는 SameSite=Strict) |
| `Authorization: Bearer` 헤더 | ❌ (자바스크립트가 직접 붙여야) | 없음 | 꺼도 됨 |
| `Authorization: Basic` 헤더 | ❌ (브라우저 기본 팝업으로 저장한 경우 제외) | 거의 없음 | 꺼도 됨 |

인터넷의 많은 예제가 무조건 `csrf.disable()` 을 하는데, **세션 로그인을 쓰면서 끄면 위험** 해요.

### 이 프로젝트의 규칙
```java
.csrf(csrf -> csrf
        .ignoringRequestMatchers("/security/auth/**")                                  // 로그인 전 API
        .ignoringRequestMatchers(request -> request.getHeader("Authorization") != null)) // 헤더 로그인
```
- Basic/JWT 로 부르는 요청 → 헤더가 있으니 CSRF 검사 안 함 (requests.http, 앱에서 편하게)
- `/login` 폼으로 로그인해서 **쿠키로만** 부르는 요청 → CSRF 검사 ⭕

```
세션 쿠키로 POST /security/memos (토큰 없이)
→ 403 {"code":"CSRF_TOKEN_MISSING","message":"CSRF 토큰이 없거나 틀렸어요","fieldErrors":[]}
```
테스트: `SecurityApiTest.세션_로그인이면_CSRF_토큰이_필요하다()`

### 덤: SameSite 쿠키
요즘 브라우저는 쿠키 기본값이 `SameSite=Lax` 라서, 다른 사이트에서 보내는 **POST 에는 쿠키를 안 붙여요.** CSRF 가 많이 줄었지만, 오래된 브라우저나 GET 으로 상태를 바꾸는 API 가 있으면 여전히 위험해서 토큰 방어와 같이 써요.

---

## ⚠️ 자주 하는 실수

| 증상 | 원인 |
|---|---|
| curl 은 되는데 브라우저만 CORS 에러 | 정상. CORS 는 브라우저 규칙 → 서버에 허락 설정 |
| CORS 설정했는데 여전히 에러 | 시큐리티 줄에 `.cors(...)` 빠짐, 또는 `Authorization` 헤더 허락 안 함 |
| POST 만 403 | CSRF. 세션이면 토큰 넣기, 헤더 로그인이면 예외 처리 |
| `allowedOrigins("*")` + 쿠키 | 브라우저가 거절. 정확한 주소로 |
| 상태를 바꾸는 API 를 GET 으로 만듦 | CSRF 방어(GET 은 검사 안 함)를 빠져나감 → POST/DELETE 로 |
| 로그인 안 하고 POST 했더니 401 이 아니라 **403 CSRF_TOKEN_MISSING** | CSRF 경비원(`CsrfFilter`)이 로그인 확인 경비원보다 **앞에** 서 있어서 먼저 막아요. 헤더 로그인을 붙이면 CSRF 를 건너뛰고 원래대로 401/200 |

---

## ✏️ 연습문제

**1.** `http://localhost:3000` 에서 뜬 페이지가 `http://localhost:8080` 을 부르는 건 같은 출처? 다른 출처?

<details>
<summary>정답 보기</summary>

다른 출처. 규칙(http)과 주소(localhost)가 같아도 **포트가 다르면** 다른 출처예요.
</details>

**2.** 프론트엔드 개발자가 "Postman 에서는 되는데 브라우저에서 안 돼요!" 라고 해요. 가장 먼저 의심할 것은?

<details>
<summary>정답 보기</summary>

CORS. 서버 CORS 허락 목록에 프론트 출처가 있는지, `Authorization` 같은 헤더를 허락했는지, 시큐리티 줄에 `.cors()` 가 연결됐는지 확인해요.
</details>

**3.** 모든 요청을 `Authorization: Bearer` 로만 받는 모바일 앱 전용 API 서버라면 CSRF 를 꺼도 될까요? 이유는?

<details>
<summary>정답 보기</summary>

네. CSRF 는 브라우저가 로그인 정보(쿠키)를 **자동으로** 붙이는 걸 악용하는데, Bearer 헤더는 자동으로 붙지 않아서 공격자가 맞는 헤더를 넣을 수 없어요.
</details>

**4.** `GET /account/delete` 로 회원 탈퇴를 만들면 CSRF 관점에서 왜 위험할까요?

<details>
<summary>정답 보기</summary>

CSRF 방어는 GET 을 검사하지 않아요. 나쁜 사이트에 `<img src="https://우리사이트/account/delete">` 만 있어도 쿠키가 붙어 탈퇴돼요. 상태를 바꾸는 건 POST/DELETE 로.
</details>

---

## ✅ 정리
- **CORS** = 다른 출처(포트만 달라도)의 브라우저 요청을 **서버가 허락** 하는 것. 사전 요청(OPTIONS)
- **CSRF** = 자동으로 붙는 쿠키를 악용한 몰래 요청. **토큰** 으로 막기
- 판단 기준: 로그인 정보가 **자동으로 붙으면 CSRF 켜기**, 헤더로 직접 붙이면 꺼도 OK
- CORS 는 정확한 주소만, 상태 변경은 GET 금지

---

👈 [09. 401 · 403 JSON](09-401과403을JSON으로.md) · 👉 다음: [11. 시큐리티 테스트](11-시큐리티테스트.md)
