# 03. ⭐ MDC 와 요청 ID — 한 요청의 로그를 한 줄로 꿰기

## 🎯 이 장을 마치면
- 동시에 여러 요청이 섞인 로그에서 **한 요청만** 골라내는 방법을 알아요
- **MDC** 로 로그마다 꼬리표(requestId)를 자동으로 붙여요
- 필터에서 MDC 를 넣고 **반드시 지워야 하는** 이유를 설명해요

💻 코드: `monitoring/RequestIdFilter.java`, `application.properties` 의 `logging.pattern.correlation`

---

## 1. 문제 — 섞인 로그

요청 3개가 동시에 들어오면 로그가 이렇게 섞여요:
```
INFO  대출 시작 bookId=3
INFO  대출 시작 bookId=1
WARN  재고 부족
INFO  대출 완료
INFO  대출 시작 bookId=5
ERROR DB 오류
```
"재고 부족" 은 어느 요청이죠? "DB 오류" 가 난 요청은 bookId 가 몇이었죠? 알 수 없어요.

---

## 2. MDC — 스레드에 붙이는 꼬리표

**MDC (Mapped Diagnostic Context)** = 지금 스레드의 "로그 꼬리표" 보관함(Map). 여기 넣은 값은 로그 패턴의 `%X{키}` 자리에 **자동으로** 찍혀요.
```java
MDC.put("requestId", "a1b2c3d4");
log.info("대출 시작");         // → [req=a1b2c3d4] 대출 시작
log.warn("재고 부족");         // → [req=a1b2c3d4] 재고 부족   ← 코드엔 안 썼는데 붙음
MDC.remove("requestId");
```
스프링 MVC 는 요청 하나를 스레드 하나가 처리하니까, 요청 시작에 넣고 끝에 지우면 **그 요청의 모든 로그** 에 번호가 붙어요.

---

## 3. 필터로 모든 요청에

```java
@Component
@Order(Ordered.HIGHEST_PRECEDENCE)       // 시큐리티 필터보다 먼저 — 인증 실패 로그에도 번호가 찍혀요
public class RequestIdFilter extends OncePerRequestFilter {

    public static final String HEADER = "X-Request-Id";
    public static final String MDC_KEY = "requestId";

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        String requestId = request.getHeader(HEADER);
        if (requestId == null || requestId.isBlank() || requestId.length() > 64) {
            requestId = UUID.randomUUID().toString().substring(0, 8);      // 없으면 새로
        }
        MDC.put(MDC_KEY, requestId);
        response.setHeader(HEADER, requestId);                             // 응답에도 돌려주기
        try {
            chain.doFilter(request, response);
        } finally {
            MDC.remove(MDC_KEY);         // ⭐ 꼭 지우기
        }
    }
}
```
| 줄 | 이유 |
|---|---|
| 헤더로 받은 값 이어 쓰기 | 앞단(게이트웨이, 다른 서버, 앱)이 붙인 번호를 이어서 **여러 서버의 로그를 한 번호로** |
| 길이 64 제한 | 이상한 값(엄청 긴 글자)으로 로그를 오염시키는 걸 막기 |
| 응답 헤더 | 손님이 "에러 났어요, 번호는 a1b2c3d4" 라고 알려 주면 바로 검색 |
| `finally` 에서 remove | 아래 4절 |

### 로그 패턴에 넣기
```properties
logging.pattern.correlation=%replace([%X{traceId:-}-%X{spanId:-}] ){'\\[-\\] ', ''}%replace([req=%X{requestId:-}] ){'\\[req=\\] ', ''}
```
- `%X{requestId:-}` = MDC 의 requestId, 없으면 빈칸
- `%replace(...)` = 값이 없을 때 `[-]`, `[req=]` 처럼 빈 꼬리표가 찍히는 걸 지워요 (서버 시작 로그, `@Scheduled` 작업처럼 HTTP 요청이 아닌 곳)
- traceId·spanId 는 10장에서 스프링이 MDC 에 알아서 넣어 줘요

### 실제 결과
```bash
curl -i -H "X-Request-Id: abc123" localhost:8089/monitoring/log
# X-Request-Id: abc123
# {"requestId":"abc123","trace":false,"debug":false,"info":true}
```
```
... INFO  ... [37b8ab109e821b204d30838ab6d83a7d-387587420a2963ba] [req=abc123] c.e.d.monitoring.MonitoringController : INFO  — 일어난 일: ...
... WARN  ... [37b8ab109e821b204d30838ab6d83a7d-387587420a2963ba] [req=abc123] c.e.d.monitoring.MonitoringController : WARN  — 이상하지만 ...
... ERROR ... [37b8ab109e821b204d30838ab6d83a7d-387587420a2963ba] [req=abc123] c.e.d.monitoring.MonitoringController : ERROR — 처리 실패: ...
```
헤더 없이 부르면 `[req=d5ceb950]` 처럼 새 번호가 생겨요. 서버 시작 로그에는 꼬리표가 없어요:
```
... INFO 80949 --- [demo] [  restartedMain] com.example.demo.DemoApplication : Started DemoApplication in 3.217 seconds
```
이제 `grep "req=abc123"` 한 번이면 그 요청의 로그만 나와요.

---

## 4. ⚠️ 왜 꼭 지워야 해요? — 스레드 재사용

톰캣은 요청마다 새 스레드를 만들지 않고 **스레드 풀** 에서 꺼내 쓰고 돌려놔요 (`nio-8089-exec-2` 가 계속 재사용).
```
요청 A (exec-2) : MDC.put("memberId", "철수") → 처리 → (remove 안 함) → 스레드 반납
요청 B (exec-2) : memberId 를 안 넣는 API → 로그에 "memberId=철수" 😱 엉뚱한 사람
```
예외가 나도 지워지게 **`finally`** 에서 지워요 (과제 1번 채점기가 이걸 확인해요).

### MDC 가 따라가지 않는 곳
MDC 는 **스레드에** 붙어요. 다른 스레드로 넘어가면 사라져요:
| 경우 | 해결 |
|---|---|
| `@Async`, `CompletableFuture.supplyAsync` | `TaskDecorator` 로 MDC 복사 (`MDC.getCopyOfContextMap()` → `setContextMap`) |
| 코틀린 코루틴 | `MDCContext()` ([코틀린 과정](../코틀린/00-커리큘럼.md)) |
| 다른 서버 호출 | 헤더로 전달 (`X-Request-Id`), 또는 10장의 추적 전파(traceparent) |
| Kafka 메시지 | 메시지 헤더로 ([메시지 큐 과정](../메시지큐와Kafka/00-커리큘럼.md)) |

---

## 5. 무엇을 MDC 에 넣을까

| 좋음 | 피함 |
|---|---|
| requestId, traceId | 비밀번호, 토큰 |
| 로그인한 사용자 id (번호) | 이메일·전화번호 같은 개인정보 |
| 테넌트 id, 클라이언트 종류 (`X-Client-Id` — 과제 1번) | 큰 객체 |

---

## ✏️ 연습문제

**1.** 아래 필터의 버그는?
```java
MDC.put("requestId", id);
chain.doFilter(request, response);
MDC.remove("requestId");
```

<details>
<summary>정답 보기</summary>

`chain.doFilter` 에서 예외가 나면 `remove` 가 실행되지 않아요. 스레드가 재사용될 때 다음 요청 로그에 이전 번호가 남아요. `try { ... } finally { MDC.remove(...); }` 로 감싸요.
</details>

**2.** 손님 앱이 `X-Request-Id` 를 보내면 그대로 쓰는 것의 장점과 위험은?

<details>
<summary>정답 보기</summary>

장점: 앱 로그와 서버 로그를 같은 번호로 찾을 수 있어요. 위험: 손님이 아주 긴 값이나 줄바꿈 같은 이상한 글자를 넣어 로그를 망가뜨릴 수 있어요(로그 인젝션). 길이 제한·허용 글자 검사를 해요 (이 예제는 64자 제한).
</details>

**3.** `@Async` 메서드 안의 로그에 requestId 가 안 찍혀요. 왜일까요?

<details>
<summary>정답 보기</summary>

`@Async` 는 다른 스레드에서 실행되는데 MDC 는 스레드마다 따로라서요. `TaskDecorator` 로 원래 스레드의 MDC 를 복사해 넣어 줘야 해요.
</details>

---

## ✅ 정리
- MDC = 스레드의 로그 꼬리표, 패턴의 `%X{키}` 로 자동 출력
- 필터에서 requestId 넣기 → 응답 헤더로도 돌려주기 → **finally 에서 지우기**
- 다른 스레드·서버로는 따라가지 않음 → 복사하거나 헤더로 전달

---

👈 [02. 로그 기초](02-로그기초.md) · 👉 다음: [04. 구조화 로그](04-구조화로그.md)
