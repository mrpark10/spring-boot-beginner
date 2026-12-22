# 06. ⭐ Micrometer 지표 — 우리 앱만의 숫자 만들기

## 🎯 이 장을 마치면
- **Counter · Timer · Gauge** 를 언제 쓰는지 구별하고 만들어요
- **태그** 로 지표를 나누고, **카디널리티 폭발** 을 피해요
- 스프링이 자동으로 만들어 주는 지표(http, jvm, hikaricp)를 읽어요

💻 코드: `monitoring/LibraryMetrics.java`, `MonitoringController`

---

## 1. Micrometer — 지표계의 SLF4J

로그를 SLF4J 로 쓰고 Logback 이 실제로 처리하듯, 지표는 **Micrometer** 로 만들고 Prometheus · Datadog · CloudWatch 같은 곳으로 내보내요. 코드는 그대로, 내보낼 곳만 바꿔요.
```
코드 ── MeterRegistry (Micrometer) ──┬─ PrometheusMeterRegistry → /actuator/prometheus
                                    ├─ (CloudWatchMeterRegistry, DatadogMeterRegistry ...)
                                    └─ /actuator/metrics (모든 지표 보기)
```

---

## 2. 종류 세 가지

| 종류 | 성질 | 예 | 질문 |
|---|---|---|---|
| **Counter** | 계속 올라가기만 | 대출 시도 수, 에러 수 | "초당 몇 번?" |
| **Timer** | 걸린 시간 + 횟수 | 작업 시간, API 응답 시간 | "평균·p95 몇 초?" |
| **Gauge** | 지금 이 순간 값 (오르내림) | 대기열 크기, 접속자 수, 커넥션 수 | "지금 몇 개?" |
| (DistributionSummary) | 시간이 아닌 크기의 분포 | 업로드 파일 크기 | "보통 몇 MB?" |

### Counter
```java
public void loan(String result) {
    Counter.builder("library.loans")
            .description("대출 시도 수")
            .tag("result", result)
            .register(registry)          // 같은 이름+태그면 이미 있는 걸 돌려줘요
            .increment();
}
```
> 💡 Counter 는 **줄어들지 않아요.** "지금 대출 중인 책 수" 처럼 줄어드는 값은 Gauge 예요.

### Timer
```java
this.workTimer = Timer.builder("library.work")
        .description("느린 작업 흉내에 걸린 시간")
        .publishPercentileHistogram()      // Prometheus 에서 p95, p99 계산용 (7장)
        .register(registry);

public <T> T timeWork(Supplier<T> work) {
    return workTimer.record(work);         // 실행하고 걸린 시간 기록
}
```
Timer 하나가 `count`(횟수), `sum`(총 시간), `max`(최대) 를 같이 기록해요 → 평균 = sum / count.

### Gauge
```java
Gauge.builder("library.notification.queue.size", notificationQueue, ConcurrentLinkedQueue::size)
        .description("보내지 못하고 쌓인 알림 수")
        .register(registry);
```
Gauge 는 값을 **넣는** 게 아니라, 읽을 때마다 **함수를 불러서** 지금 값을 가져가요.
> ⚠️ Gauge 는 대상 객체를 **약한 참조** 로 들고 있어요. `Gauge.builder("x", new AtomicInteger(), ...)` 처럼 아무도 붙잡지 않는 객체를 넘기면 GC 가 치운 뒤 값이 `NaN` 이 돼요. 필드로 붙잡아 두세요 (이 예제의 `notificationQueue` 필드처럼).

### 확인
```bash
curl -X POST "localhost:8089/monitoring/loans?result=success"
curl -X POST "localhost:8089/monitoring/loans?result=no_stock"
curl "localhost:8089/actuator/metrics/library.loans?tag=result:success"
```
```json
{"availableTags":[{"tag":"application","values":["library-api"]}],
 "description":"대출 시도 수",
 "measurements":[{"statistic":"COUNT","value":1.0}],
 "name":"library.loans"}
```

---

## 3. 태그와 ⚠️ 카디널리티

태그(라벨)로 같은 지표를 나눠 봐요: `library.loans{result="success"}`, `{result="no_stock"}`.
**태그 값의 조합 하나하나가 별도의 시계열** 로 저장돼요.

| 태그 | 값 종류 | 시계열 수 |
|---|---|---|
| `result` (success, no_stock, limit) | 3 | 3 ✅ |
| `+ method` (GET, POST) | ×2 | 6 ✅ |
| `+ userId` | ×10만 명 | **60만** 😱 |

이걸 **카디널리티 폭발** 이라 해요. Prometheus 메모리가 터지고 쿼리가 느려지고, 유료 서비스면 요금 폭탄이에요.

| 태그로 ⭕ (값이 몇 가지) | 태그로 ❌ (값이 끝없음) |
|---|---|
| 결과(success/fail), HTTP 메서드, 상태코드, 주소 **패턴** (`/books/{id}`) | 사용자 id, 이메일, 주문 번호, 실제 주소 (`/books/123`), 에러 메시지 전문 |

그래서 이 저장소의 `/monitoring/loans` 는 정해진 값만 받아요:
```java
if (!result.equals("success") && !result.equals("no_stock") && !result.equals("limit")) {
    throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "result 는 success|no_stock|limit");
}
```
(테스트 `정해지지_않은_태그_값은_거절한다` 가 `user-12345` 태그가 안 생기는지 확인해요. 과제 2번은 모르는 값을 `other` 로 모으는 연습)
> 💡 "어떤 사용자가?" 는 지표가 아니라 **로그·추적** 으로 답해요.

---

## 4. 스프링이 공짜로 주는 지표

```bash
curl localhost:8089/actuator/metrics          # 이 앱에서 69개
```
| 지표 | 뜻 |
|---|---|
| `http.server.requests` | 모든 HTTP 요청의 횟수·시간 (태그: uri, method, status, outcome, exception) |
| `jvm.memory.used`, `jvm.gc.pause` | 메모리, GC 멈춤 시간 |
| `jvm.threads.live` | 스레드 수 |
| `hikaricp.connections.active` / `.pending` | DB 커넥션 사용 중 / **기다리는 중** (pending 이 늘면 커넥션 부족) |
| `process.cpu.usage`, `system.cpu.usage` | CPU |
| `logback.events` | 레벨별 로그 수 (ERROR 로그 급증 감시) |
| `cache.gets` | 캐시 적중·실패 — 캐시 매니저가 있을 때만 ([Redis 과정](../Redis와캐싱/00-커리큘럼.md)의 redis 프로필) |

```bash
curl "localhost:8089/actuator/metrics/http.server.requests?tag=uri:/monitoring/log"
# "measurements":[{"statistic":"COUNT","value":2.0},{"statistic":"TOTAL_TIME","value":0.011060041},{"statistic":"MAX","value":0.008683333}]
```
`uri` 태그가 `/books/123` 이 아니라 **`/books/{id}`** 패턴으로 기록돼서 카디널리티가 지켜져요.

### 공통 태그
```properties
management.metrics.tags.application=library-api
```
모든 지표에 `application="library-api"` 가 붙어요 → 서비스가 여러 개일 때 구분.

---

## 5. Observation API 맛보기

지표(Timer)와 추적(Span)을 **한 번에** 만드는 상위 API 예요. 스프링의 http 지표도 이걸로 만들어져요.
```java
Observation.createNotStarted("library.borrow", observationRegistry)
        .lowCardinalityKeyValue("result", "success")        // 지표 태그 + 추적 태그
        .highCardinalityKeyValue("book.id", "3")            // 추적 태그에만 (값이 많으니까)
        .observe(() -> libraryService.borrow(request));
```
low / high cardinality 를 나눠 주는 게 바로 3절의 규칙이에요. ([99 종합 실습](99-종합실습.md)에서 직접 써요)

---

## ✏️ 연습문제

**1.** 다음은 Counter, Timer, Gauge 중 무엇? ① 로그인 실패 횟수 ② 지금 접속 중인 웹소켓 수 ③ 결제 API 호출 시간 ④ 지금 쓰는 DB 커넥션 수

<details>
<summary>정답 보기</summary>

① Counter ② Gauge ③ Timer ④ Gauge
</details>

**2.** `Counter.builder("orders").tag("orderId", id)` 의 문제는?

<details>
<summary>정답 보기</summary>

주문마다 새 시계열이 생겨서 카디널리티가 폭발해요. 주문 번호는 로그·추적에 남기고, 지표 태그는 결과·결제수단처럼 몇 가지뿐인 값만 써요.
</details>

**3.** 평균 응답 시간이 100ms 로 괜찮아 보이는데 손님들이 느리다고 해요. 무엇을 봐야 할까요?

<details>
<summary>정답 보기</summary>

**백분위수(p95, p99)** 를 봐요. 평균은 대부분의 빠른 요청에 묻혀서, 일부(5%)가 3초씩 걸려도 티가 안 나요. Timer 에 `publishPercentileHistogram()` 을 켜고 7장의 `histogram_quantile` 로 확인해요.
</details>

---

## ✅ 정리
- Micrometer = 지표의 공통 도구, `MeterRegistry` 에 등록하면 `/actuator/metrics`, `/actuator/prometheus` 로
- **Counter**(올라가기만) · **Timer**(시간+횟수) · **Gauge**(지금 값, 함수로 읽음)
- 태그는 값이 **몇 가지뿐인 것만** — 사용자 id·주문 번호 금지 (카디널리티)
- http·jvm·hikaricp 지표는 자동, `management.metrics.tags.*` 로 공통 태그

---

👈 [05. Actuator](05-Actuator.md) · 👉 다음: [07. Prometheus](07-Prometheus.md)
