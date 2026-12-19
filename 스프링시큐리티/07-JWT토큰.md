# 07. ⭐ JWT 토큰 — 도장 찍힌 출입증

## 🎯 이 장을 마치면
- JWT 의 **3조각(헤더 · 내용 · 서명)** 을 직접 풀어 봐요
- **서명** 이 왜 위조를 막는지 이해해요
- `POST /security/auth/token` 으로 토큰을 받고, `Authorization: Bearer` 로 API 를 불러요
- 토큰의 약점(못 취소함, 탈취)과 대책을 알아요

💻 코드: `TokenService.java`, `AuthController.java`, `SecurityConfig.java` (JwtEncoder/Decoder)

---

## 1. JWT 가 뭐예요?

**JWT (JSON Web Token, "조트")** = 서버가 "이 사람은 user@example.com, 역할 USER, 30분 동안 유효" 라고 적고 **도장(서명)** 을 찍어 준 출입증이에요.

```
eyJhbGciOiJIUzI1NiJ9.eyJpc3MiOiJndWpldWstbGlicmFyeSIsInN1YiI6InVzZXJAZXhhbXBsZS5jb20iLCJleHAiOjE3OTc2ODUxMDQsImlhdCI6MTc5NzY4MzMwNCwicm9sZXMiOlsiVVNFUiJdfQ.nLs12wR94ppX1h2zdjQjvsVyXUvTZB6d5rojbSlVUHQ
└──── ① 헤더 ────┘ └────────────────────────────── ② 내용 (payload) ──────────────────────────────┘ └──────── ③ 서명 ────────┘
```
점(`.`)으로 나뉜 3조각. 각 조각은 **Base64URL** 로 바꾼 글자예요.

### 직접 풀어 보기 (실제로 이 프로젝트가 발급한 토큰)
```bash
echo eyJhbGciOiJIUzI1NiJ9 | base64 -d
# {"alg":"HS256"}
```
```json
// ② 내용
{"iss":"gujeuk-library","sub":"user@example.com","exp":1797685104,"iat":1797683304,"roles":["USER"]}
```

| 칸 (claim) | 뜻 |
|---|---|
| `alg` | 도장 종류 (HS256 = 비밀 열쇠 하나로 찍고 확인) |
| `iss` | issuer — 누가 발급 |
| `sub` | subject — 누구의 출입증 |
| `iat` | issued at — 발급 시각 (1970년부터 초) |
| `exp` | expires — 만료 시각. `exp - iat = 1800` 초 = 30분 |
| `roles` | 우리가 추가한 칸 |

> ⚠️ **①② 는 암호화가 아니에요!** 누구나 풀어 볼 수 있어요 (jwt.io 에 붙여 넣어 보세요). 그래서 **비밀번호, 주민번호 같은 건 절대 넣지 않아요.**

---

## 2. 서명 = 위조 방지 도장 🔏

```
서명 = HMAC-SHA256( "① 헤더.② 내용", 비밀열쇠 )
```
- 비밀 열쇠는 **서버만** 알아요 (`security.jwt.secret`)
- 해커가 `"roles":["USER"]` 를 `["ADMIN"]` 으로 바꾸면? → 내용이 바뀌었으니 서명을 다시 계산해야 하는데, 비밀 열쇠가 없어서 못 해요
- 서버는 받은 토큰의 ①② 로 서명을 다시 계산해서 ③ 과 비교 → 다르면 **401**

```
[정상]  ①②③ → 서버가 ①② 로 계산한 서명 == ③ ✅ → 통과
[위조]  ①②'③ → 서버가 ①②' 로 계산한 서명 != ③ ❌ → 401
```

그래서 서버는 **DB 를 안 보고도** "진짜 우리가 발급한 출입증이네" 를 알 수 있어요. 이게 JWT 의 장점(무상태)이에요.

---

## 3. 이 프로젝트의 흐름

```
① POST /security/auth/token  {"email","password"}
     → AuthenticationManager 가 이메일·비밀번호 확인 (4장의 UserDetailsService + BCrypt)
     → TokenService 가 JWT 발급
     ← {"accessToken": "eyJ...", "tokenType": "Bearer", "expiresIn": 1800}

② GET /security/me
     Authorization: Bearer eyJ...
     → BearerTokenAuthenticationFilter: 서명 확인 + 만료 확인 (JwtDecoder)
     → roles 칸 → ROLE_USER 권한으로 바꿔서 신분증 생성
     ← {"email":"user@example.com","authorities":["ROLE_USER","FACTOR_BEARER"],"loginType":"JWT"}
```

### 해 보기
```http
### 토큰 받기
POST http://localhost:8080/security/auth/token
Content-Type: application/json

{"email": "user@example.com", "password": "user1234"}

> {% client.global.set("token", response.body.accessToken); %}

### 토큰으로 요청
GET http://localhost:8080/security/me
Authorization: Bearer {{token}}
```
> 💡 `requests.http` 의 `> {% ... %}` 는 응답에서 토큰을 꺼내 변수에 저장하는 IntelliJ 기능이에요.

```bash
# curl 로
TOKEN=$(curl -s -X POST localhost:8080/security/auth/token -H 'Content-Type: application/json' \
  -d '{"email":"user@example.com","password":"user1234"}' | python3 -c "import sys,json;print(json.load(sys.stdin)['accessToken'])")
curl -H "Authorization: Bearer $TOKEN" localhost:8080/security/me
```

---

## 4. 코드 읽기

### 토큰 발급 — AuthController + TokenService
```java
@PostMapping("/token")
public TokenResponse token(@Valid @RequestBody LoginRequest request) {
    Authentication authentication = authenticationManager.authenticate(
            UsernamePasswordAuthenticationToken.unauthenticated(request.email(), request.password()));
    return tokenService.issue(authentication);   // 비밀번호가 틀리면 위에서 예외 → 401
}
```
```java
JwtClaimsSet claims = JwtClaimsSet.builder()
        .issuer("gujeuk-library")
        .subject(authentication.getName())
        .issuedAt(now)
        .expiresAt(now.plus(30, ChronoUnit.MINUTES))
        .claim("roles", roles)                 // ["USER"]  (FACTOR_PASSWORD 는 빼고 ROLE_ 만)
        .build();
String token = jwtEncoder.encode(JwtEncoderParameters.from(JwsHeader.with(MacAlgorithm.HS256).build(), claims))
        .getTokenValue();
```

### 도장 찍기 · 확인 — SecurityConfig
```java
@Bean
public SecretKey jwtSecretKey(JwtProperties properties) {
    byte[] bytes = properties.secret().getBytes(StandardCharsets.UTF_8);   // 32바이트 이상!
    return new SecretKeySpec(bytes, "HmacSHA256");
}
@Bean public JwtEncoder jwtEncoder(SecretKey key) { return new NimbusJwtEncoder(new ImmutableSecret<>(key)); }
@Bean public JwtDecoder jwtDecoder(SecretKey key) { return NimbusJwtDecoder.withSecretKey(key).macAlgorithm(MacAlgorithm.HS256).build(); }
```
```java
.oauth2ResourceServer(oauth -> oauth.jwt(jwt -> jwt.jwtAuthenticationConverter(jwtAuthenticationConverter())))
```
```java
// 토큰의 "roles": ["ADMIN"] → 권한 "ROLE_ADMIN"
JwtGrantedAuthoritiesConverter authorities = new JwtGrantedAuthoritiesConverter();
authorities.setAuthoritiesClaimName("roles");
authorities.setAuthorityPrefix("ROLE_");
```

> 💡 토큰 검사(BearerTokenAuthenticationFilter, JwtDecoder)는 스프링이 만든 **OAuth2 Resource Server** 기능을 그대로 썼어요. 인터넷 강의에서 흔히 보는 "직접 만든 JwtFilter" 보다 실수할 곳이 훨씬 적어요.

### 비밀 열쇠는 어디에?
```properties
# application.properties — 내 컴퓨터 연습용 기본값
security.jwt.secret=${JWT_SECRET:local-practice-secret-do-not-use-in-prod-0123456789}
security.jwt.expires-minutes=30
# application-prod.properties — 운영은 환경변수만 (없으면 서버가 안 켜져요)
security.jwt.secret=${JWT_SECRET}
```
```bash
openssl rand -base64 48     # 진짜 비밀 열쇠 만들기
```
> ⚠️ 비밀 열쇠가 새면 **누구나 관리자 토큰을 만들 수 있어요.** 비밀번호처럼 다뤄요 → `deploy/app.env` (Git 에 안 올림), [AWS 6장](../AWS배포/06-EC2에서스프링실행.md)

---

## 5. 401 이 나오는 경우들

| 상황 | 결과 |
|---|---|
| `Authorization` 헤더 없음 | 401 |
| `Bearer not-a-token` | 401 (모양이 JWT 가 아님) |
| 서명 한 글자 바꿈 | 401 (도장 불일치) |
| 30분 지남 | 401 (`exp` 지남) |
| 다른 비밀 열쇠로 만든 토큰 | 401 |

테스트로 확인: `SecurityApiTest.위조된_토큰은_401()`

---

## 6. JWT 의 약점과 대책

| 약점 | 설명 | 대책 |
|---|---|---|
| **취소가 안 돼요** | 발급한 토큰은 만료 전까지 유효. 로그아웃해도 토큰은 살아 있음 | 유효 시간을 짧게(15~30분) + **리프레시 토큰** (12장), 필요하면 블랙리스트 |
| **역할이 바로 안 바뀜** | 토큰 안의 roles 는 발급할 때 값 | 짧은 유효 시간, 중요한 건 DB 다시 확인 |
| **탈취되면 끝** | 훔친 사람이 그대로 쓸 수 있음 | HTTPS 필수, 저장 위치 주의 |
| **크기가 큼** | 매 요청마다 수백 바이트 | 꼭 필요한 칸만 |

### 브라우저에서 토큰을 어디에 둘까?
| 위치 | XSS(스크립트 주입) | CSRF |
|---|---|---|
| `localStorage` | ❌ 스크립트가 읽어 감 | ⭕ 안전 (자동 전송 안 됨) |
| `HttpOnly` 쿠키 | ⭕ 스크립트가 못 읽음 | ❌ 자동 전송 → CSRF 대책 필요 |
| 메모리(변수) | ⭕ (새로고침하면 사라짐) | ⭕ |

> 💡 정답은 하나가 아니에요. 많이 쓰는 조합: **액세스 토큰은 메모리, 리프레시 토큰은 HttpOnly + Secure + SameSite 쿠키.** 모바일 앱은 Keychain(iOS)/Keystore(Android) 같은 안전한 저장소.

---

## ⚠️ 자주 하는 실수

| 증상 | 원인 |
|---|---|
| `Bearer` 를 안 붙이고 토큰만 보냄 | 헤더 값은 `Bearer eyJ...` (띄어쓰기 한 칸) |
| 서버 시작 시 "32글자 이상이어야 해요" | HS256 은 256비트(32바이트) 이상 열쇠 필요 |
| 토큰에 `password` 칸을 넣음 | 누구나 읽어요! |
| 서버를 재시작했더니 기존 토큰이 401 | 열쇠를 바꿨거나 기본값과 환경변수가 다름 |
| 역할을 바꿨는데 403 그대로 | 예전 토큰의 roles 를 보고 있음 → 다시 발급 |

---

## ✏️ 연습문제

**1.** 토큰의 두 번째 조각을 풀었더니 `"exp":1797685104,"iat":1797683304` 였어요. 몇 분짜리 토큰일까요?

<details>
<summary>정답 보기</summary>

1797685104 − 1797683304 = 1800초 = **30분**.
</details>

**2.** 해커가 토큰 ② 의 `"roles":["USER"]` 를 `["ADMIN"]` 으로 바꿔 Base64 로 다시 만들어 보냈어요. 결과는? 이유는?

<details>
<summary>정답 보기</summary>

**401.** 서버가 바뀐 ①② 로 서명을 다시 계산하면 ③ 과 달라요. 맞는 서명을 만들려면 비밀 열쇠가 필요한데 해커는 모르니까요.
</details>

**3.** 관리자가 철수의 역할을 ADMIN → USER 로 내렸어요. 철수가 10분 전에 받은 토큰으로 `/security/admin/users` 를 부르면? 어떻게 해결할까요?

<details>
<summary>정답 보기</summary>

토큰 안에 아직 `roles: ["ADMIN"]` 이 있어서 **200 (통과)** 이 돼요. 만료(최대 30분)까지 유효해요. 해결: 유효 시간을 짧게, 중요한 API 는 DB 에서 역할을 다시 확인, 또는 토큰 블랙리스트/토큰 버전 칸을 둬서 무효화.
</details>

**4.** `security.jwt.expires-minutes=1` 로 바꾸고 토큰을 받은 뒤 1분 넘게 기다렸다가 요청하면?

<details>
<summary>정답 보기</summary>

401. `exp` 가 지나서 JwtDecoder 가 거절해요. (시계 오차를 봐서 기본 60초의 여유가 있어서 실제로는 조금 더 걸릴 수 있어요)
</details>

---

## ✅ 정리
- JWT = 헤더.내용.서명. 내용은 **누구나 읽음**, 서명은 **비밀 열쇠 없이 못 만듦**
- 발급: 이메일·비밀번호 확인 → `JwtEncoder` 로 도장 / 검사: `JwtDecoder` 가 서명·만료 확인
- 요청할 땐 `Authorization: Bearer 토큰`
- 비밀 열쇠는 32바이트 이상, 운영은 환경변수로만
- 약점: 취소 불가 → 짧은 유효 시간 + 리프레시 토큰

---

👈 [06. 역할과 권한](06-역할과권한.md) · 👉 다음: [08. 현재 사용자와 "내 것만"](08-현재사용자와내것만.md)
