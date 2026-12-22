# 06. 실패 처리와 DLT — 하나 때문에 전부 멈추지 않게

## 🎯 이 장을 마치면
- Consumer 에서 예외가 나면 어떤 일이 일어나는지 알아요 (**poison pill**)
- `DefaultErrorHandler` 로 **재시도** 하고, 끝내 실패하면 **DLT** 로 보내요
- 다시 해 볼 만한 실패와, 몇 번 해도 안 되는 실패를 나눠요

💻 코드: `KafkaErrorConfig.java`, `NotificationConsumer.java`, `DeadLetterConsumer.java`

---

## 1. 실패가 왜 무서워요?

Kafka 는 파티션 안에서 **순서대로** 처리해요. 3번 메시지가 계속 실패하면?
```
파티션 0: [1 ✅] [2 ✅] [3 💥] [4 ⏸] [5 ⏸] [6 ⏸] ...
```
3번을 넘어가지 못하고 뒤의 메시지가 **전부 멈춰요.** 이런 메시지를 **poison pill (독약)** 이라고 해요.
그렇다고 실패를 그냥 무시하고 넘어가면 그 메시지는 **사라져요.**

→ 해결: **몇 번 다시 해 보고, 그래도 안 되면 따로 보관(DLT)하고 넘어가기.**

---

## 2. 재시도 + DLT 설정

```java
@Configuration
@Profile("kafka")
public class KafkaErrorConfig {

    @Bean
    DefaultErrorHandler kafkaErrorHandler(KafkaTemplate<Object, Object> template) {
        DeadLetterPublishingRecoverer recoverer = new DeadLetterPublishingRecoverer(template);
        DefaultErrorHandler handler = new DefaultErrorHandler(recoverer, new FixedBackOff(500L, 2));  // 처음 1번 + 다시 2번
        handler.addNotRetryableExceptions(IllegalArgumentException.class);   // 잘못된 데이터는 바로 DLT
        return handler;
    }
}
```
| 부품 | 하는 일 |
|---|---|
| `FixedBackOff(500L, 2)` | 0.5초 쉬고 다시, 최대 2번 더 (총 3번 시도) |
| `DeadLetterPublishingRecoverer` | 끝내 실패하면 `<원래 토픽>-dlt` 로 보내기 (DLT 파티션이 충분하면 원래와 같은 번호로, 모자라면 Kafka 가 고름 — 이 저장소의 DLT 는 1개) |
| `addNotRetryableExceptions` | 이 예외는 재시도 없이 바로 recoverer 로 |
| `DefaultErrorHandler` Bean | 스프링 부트가 만드는 **모든 리스너** 에 자동 적용 |

DLT 토픽도 미리 만들어 둬요 (`library.loan-events-dlt`, [3장](03-설치와CLI.md)의 `KafkaTopics`). DLT 로 보낼 때 원래 토픽·파티션·오프셋·**예외 메시지** 가 헤더로 같이 가요:
```java
@KafkaListener(topics = KafkaTopics.LOAN_EVENTS_DLT, groupId = "dlt-viewer")
public void onDeadLetter(LoanEvent event, @Header(KafkaHeaders.DLT_EXCEPTION_MESSAGE) String reason) {
    log.error("DLT 도착 eventId={} reason={}", event.eventId(), reason);
    deadLetters.add(new DeadLetter(event, reason));
}
```

---

## 3. 실제로 실패시키기

`NotificationConsumer` 에 일부러 실패를 넣어 뒀어요:
```java
if (event.bookId() <= 0) {
    throw new IllegalArgumentException("잘못된 bookId: " + event.bookId());           // 데이터가 잘못됨 → 재시도 무의미
}
if (event.memberId() == BROKEN_MEMBER) {   // 13번
    throw new IllegalStateException("메일 서버가 13번 회원 주소를 거절했어요");          // 계속 실패하는 상황
}
```
```bash
curl -X POST "localhost:8089/kafka/events?memberId=13&bookId=2"
curl -X POST "localhost:8089/kafka/events?memberId=2&bookId=0"
curl localhost:8089/kafka/status
```
실제 결과 (앞 장의 사건들 포함):
```json
"notificationAttempts": 10,
"deadLetters": [
  "2번 회원/0번 책: Listener method '...NotificationConsumer.onLoanEvent(...)' threw exception; 잘못된 bookId: 0",
  "13번 회원/2번 책: Listener method '...NotificationConsumer.onLoanEvent(...)' threw exception; 메일 서버가 13번 회원 주소를 거절했어요"
]
```
| 사건 | 시도 횟수 | 결과 |
|---|---|---|
| 13번 회원 | **3번** (0.5초 간격) | DLT |
| bookId=0 | **1번** (재시도 안 함) | DLT |
| 그 뒤의 사건들 | — | 멈추지 않고 정상 처리 ✅ |

시도 10번 = 정상 4 + 13번 회원 3 + bookId 0 1 + (7장의 중복 2). 테스트 `계속_실패하면_재시도_후_DLT` 가 "처음 1번 + 재시도 2번 = 3" 을 확인해요.

> 💡 통계 그룹(`stats`)은 bookId=0 사건을 **문제없이 셌어요** (`"borrowsPerBook": {"0": 1, ...}`). 실패는 **그룹마다 따로** 일어나요 — 같은 메시지가 알림에선 DLT, 통계에선 성공일 수 있어요. 잘못된 데이터는 받는 쪽마다 검증해야 하는 이유예요.

---

## 4. 재시도할까, 말까

| 다시 해 볼 만함 (일시적) | 몇 번 해도 실패 (영구적) |
|---|---|
| 외부 API 타임아웃, 503 | 잘못된 데이터 (음수 금액, 없는 필드) |
| DB 잠깐 끊김, 락 충돌 | JSON 이 깨짐 (역직렬화 실패 — 기본으로 재시도 안 함) |
| 메일 서버 일시 장애 | 비즈니스 규칙 위반 |
| → 간격을 늘려 가며 재시도 | → **바로 DLT** (재시도는 시간 낭비 + 뒤 메시지 지연) |

### 간격 늘리기 — ExponentialBackOff
```java
ExponentialBackOff backOff = new ExponentialBackOff(1000L, 2.0);   // 1초, 2초, 4초, 8초...
backOff.setMaxElapsedTime(30_000L);                                 // 최대 30초까지
```
> ⚠️ 이 방식의 재시도는 **그 파티션을 붙잡고** 기다려요. 재시도가 길면 뒤 메시지가 밀려요. 몇 분씩 기다려야 하는 재시도는 `@RetryableTopic` (재시도 전용 토픽으로 보내고 나중에 다시 받기)을 써요 — 원래 파티션은 계속 흘러가요.

---

## 5. DLT 에 쌓인 다음엔?

DLT 는 쓰레기통이 아니라 **"사람이 봐야 하는 상자"** 예요.
1. **알림** — DLT 에 메시지가 들어오면 알림 ([모니터링 과정 9장](../모니터링과로그/09-알림.md))
2. **원인 확인** — 헤더의 예외 메시지, 원래 토픽·오프셋
3. **고치기** — 버그 수정 배포, 또는 데이터 정정
4. **다시 보내기** — DLT 의 메시지를 원래 토픽으로 재발행 (재처리 도구·관리 API)

---

## ✏️ 연습문제

**1.** `FixedBackOff(1000L, 3)` 이면 실패하는 메시지 하나를 처리하는 데 총 몇 번 시도하고, 최소 몇 초가 걸릴까요?

<details>
<summary>정답 보기</summary>

처음 1번 + 재시도 3번 = **4번**, 사이 대기 1초 × 3 = 최소 **3초**. 그동안 그 파티션의 뒤 메시지는 기다려요.
</details>

**2.** JSON 이 깨진 메시지(`{"eventId": `)가 들어왔어요. `ErrorHandlingDeserializer` 가 없으면 무슨 일이 생길까요?

<details>
<summary>정답 보기</summary>

리스너 메서드에 도달하기 전, 가져오는(poll) 단계에서 역직렬화 예외가 나서 같은 메시지를 계속 다시 가져오며 실패해요 — 파티션이 멈춰요(poison pill). `ErrorHandlingDeserializer` 가 예외를 감싸서 에러 핸들러로 넘기면 DLT 로 보내고 넘어가요.
</details>

**3.** 결제 서버가 30분 동안 점검 중이에요. 결제 요청 사건을 처리하는 Consumer 의 재시도 전략은?

<details>
<summary>정답 보기</summary>

30분을 `DefaultErrorHandler` 로 파티션을 붙잡고 기다리면 다른 메시지도 다 멈춰요. `@RetryableTopic` 으로 재시도 토픽(1분 뒤, 5분 뒤, 15분 뒤...)에 보내 나중에 다시 시도하고, 그래도 안 되면 DLT 로. 또는 결제 서버 장애를 감지하면 Consumer 를 잠시 멈추는(pause) 방법도 있어요.
</details>

---

## ✅ 정리
- 실패 메시지 하나가 파티션 전체를 멈춤 (poison pill) → 재시도 후 **DLT** 로 넘기기
- `DefaultErrorHandler(DeadLetterPublishingRecoverer, BackOff)` Bean 하나로 모든 리스너에
- 일시적 실패는 재시도(점점 길게), 잘못된 데이터는 `addNotRetryableExceptions` 로 바로 DLT
- 실패는 그룹마다 따로. 긴 재시도는 `@RetryableTopic`. DLT 는 알림 → 원인 → 고치고 → 다시 보내기

---

👈 [05. Consumer 와 그룹](05-Consumer와그룹.md) · 👉 다음: [07. 멱등성과 전달 보장](07-멱등성과전달보장.md)
