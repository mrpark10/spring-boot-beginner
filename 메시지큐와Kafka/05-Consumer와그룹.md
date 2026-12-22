# 05. ⭐ Consumer 와 그룹 — 나눠 받기, 각자 받기

## 🎯 이 장을 마치면
- `@KafkaListener` 로 메시지를 받아요
- **Consumer 그룹** 이 "그룹 안에선 나눠 받고, 그룹끼리는 각자 받는" 걸 직접 확인해요
- **리밸런스**, **오프셋 커밋**, **lag**, `auto-offset-reset` 을 설명해요

💻 코드: `NotificationConsumer.java` (그룹 notification), `StatsConsumer.java` (그룹 stats)

---

## 1. @KafkaListener

```java
@Component
@Profile("kafka")
public class StatsConsumer {

    private final Map<Long, Integer> borrowsPerBook = new ConcurrentHashMap<>();

    @KafkaListener(topics = KafkaTopics.LOAN_EVENTS, groupId = "stats")
    public void onLoanEvent(LoanEvent event) {
        if (event.type() == LoanEvent.Type.BORROWED) {
            borrowsPerBook.merge(event.bookId(), 1, Integer::sum);
        }
    }
}
```
메서드 하나에 스티커 하나. 스프링이 뒤에서 Kafka 에서 계속 가져와(poll) 메서드를 불러 줘요.
파티션·오프셋 같은 정보가 필요하면 헤더로 받아요:
```java
@KafkaListener(topics = KafkaTopics.LOAN_EVENTS, groupId = "notification")
public void onLoanEvent(LoanEvent event,
                        @Header(KafkaHeaders.RECEIVED_PARTITION) int partition,
                        @Header(KafkaHeaders.OFFSET) long offset) { ... }
```
> ⚠️ 여러 파티션을 여러 스레드가 동시에 처리할 수 있어서, 리스너 안의 공유 상태는 `ConcurrentHashMap` 처럼 **스레드 안전** 하게 써요.

### JSON → 객체 (역직렬화)
```properties
spring.kafka.consumer.value-deserializer=org.springframework.kafka.support.serializer.ErrorHandlingDeserializer
spring.kafka.consumer.properties.spring.deserializer.value.delegate.class=org.springframework.kafka.support.serializer.JacksonJsonDeserializer
spring.kafka.consumer.properties.spring.json.value.default.type=com.example.demo.kafka.LoanEvent
spring.kafka.consumer.properties.spring.json.use.type.headers=false
spring.kafka.consumer.properties.spring.json.trusted.packages=com.example.demo.kafka,com.example.demo.homework.kafka
```
| 설정 | 이유 |
|---|---|
| `ErrorHandlingDeserializer` | JSON 이 깨진 메시지가 와도 리스너가 무한 반복으로 죽지 않고 6장의 에러 처리로 넘겨요 |
| `default.type` + `use.type.headers=false` | 보낸 쪽의 자바 클래스 이름 헤더 대신 정해 둔 타입으로 → 헤더 없는 메시지(CLI, 다른 언어)도 읽어요 |
| `trusted.packages` | 아무 클래스나 만들지 않게 (보안) |

헤더 없는 JSON 을 CLI 로 넣어도 읽히는지 실제로 확인했어요:
```bash
printf '5:{"eventId":"cli-1","type":"BORROWED","memberId":5,"bookId":2,"occurredAt":"2026-12-22T05:50:00Z"}\n' \
  | docker exec -i kafka /opt/kafka/bin/kafka-console-producer.sh --bootstrap-server localhost:9092 \
    --topic library.loan-events --property parse.key=true --property key.separator=:
# → 알림: "5번 회원님, 2번 책 대출 완료"
```

---

## 2. ⭐ 그룹 — 같은 메시지, 다른 그룹은 각자

```
                     ┌─▶ 그룹 notification : 모든 메시지 → 알림
library.loan-events ─┤
                     └─▶ 그룹 stats        : 모든 메시지 → 통계
```
```bash
for m in 1 2 3; do curl -s -X POST "localhost:8089/kafka/events?memberId=$m&bookId=3"; done
curl localhost:8089/kafka/status
```
```json
{"notifications": ["1번 회원님, 3번 책 대출 완료", "2번 회원님, 3번 책 대출 완료", "3번 회원님, 3번 책 대출 완료", ...],
 "borrowsPerBook": {"3": 3, ...}, ...}
```
같은 사건 3개를 알림도 3번, 통계도 3번 받았어요. **대출 쪽(Producer)은 통계 Consumer 가 있는지도 몰라요** — 이게 1장에서 말한 "결합 끊기" 예요.

---

## 3. ⭐ 그룹 안에서는 나눠 받기 — 서버를 늘리면

같은 앱을 두 대 띄우면 (8089, 8090) 둘 다 그룹 `notification` 이에요. Kafka 는 **파티션을 나눠** 줘요:
```bash
./gradlew bootRun --args='--spring.profiles.active=kafka --server.port=8090'    # 두 번째 서버
docker exec kafka /opt/kafka/bin/kafka-consumer-groups.sh --bootstrap-server localhost:9092 --describe --group notification
```
실제 결과:
```
GROUP         TOPIC                PARTITION  LAG  CONSUMER-ID
notification  library.loan-events  0          0    consumer-notification-2-11137873-...   ← 두 번째 서버
notification  library.loan-events  1          0    consumer-notification-2-11137873-...   ← 두 번째 서버
notification  library.loan-events  2          0    consumer-notification-2-dab6ae97-...   ← 첫 번째 서버
```
로그:
```
(첫 번째 서버, 처음)    partitions assigned: [library.loan-events-0, library.loan-events-1, library.loan-events-2]
(두 번째가 뜬 뒤)
  두 번째 서버          partitions assigned: [library.loan-events-0, library.loan-events-1]
  첫 번째 서버          partitions assigned: [library.loan-events-2]
```
| 규칙 | |
|---|---|
| 한 파티션은 그룹 안에서 **한 Consumer 만** | 그래서 파티션 안 순서가 지켜져요 |
| Consumer 수 > 파티션 수 | 남는 Consumer 는 **놀아요** → 파티션 수가 병렬 처리의 한계 |
| Consumer 가 들어오거나 나가면 | **리밸런스** — 파티션을 다시 나눔 (그동안 잠깐 멈춤) |

> 💡 파티션 3개면 같은 그룹에서 최대 3대까지 나눠 처리해요. 더 늘리려면 파티션을 늘려야 해요 (10장).
> 💡 `@KafkaListener(concurrency = "3")` 로 한 서버 안에서 스레드 3개를 Consumer 3개처럼 쓸 수도 있어요.

---

## 4. 오프셋 커밋 — 어디까지 읽었나 기억하기

```
파티션 0: [0] [1] [2] [3] [4]
                  ↑
             커밋된 오프셋 = 3 → 다음에 3번부터
```
- 스프링 Kafka 기본: 리스너 메서드가 **정상으로 끝나면** 커밋 (`AckMode.BATCH` — 한 번 가져온 묶음을 다 처리한 뒤)
- 그래서 처리 도중 서버가 죽으면 → 커밋 안 된 메시지는 **다시** 받아요 → **최소 한 번** (7장)

### 꺼져 있던 동안의 메시지 — lag
앱을 끈 채로 CLI 로 사건 2개를 넣고 그룹을 보면:
```
GROUP         TOPIC                PARTITION  CURRENT-OFFSET  LOG-END-OFFSET  LAG
notification  library.loan-events  0          3               5               2     ← 안 읽은 게 2개
notification  library.loan-events  2          3               3               0
notification  library.loan-events  1          3               3               0
```
앱을 켜자마자:
```json
"notifications": ["5번 회원님, 2번 책 대출 완료", "5번 회원님, 2번 책 반납 완료"]
```
LAG 0 으로 돌아왔어요. 꺼져 있던 동안의 사건을 **잃지 않고** 이어서 처리했어요 (1장 연습문제 2번).

### 처음 만든 그룹은 어디서부터?
```properties
spring.kafka.consumer.auto-offset-reset=earliest
```
| 값 | 커밋된 오프셋이 **없을 때** |
|---|---|
| `latest` (기본) | 지금부터 오는 것만 |
| `earliest` | 파티션 처음부터 (보관 중인 과거 전부) |

커밋된 오프셋이 있으면 이 설정은 무시되고 이어서 읽어요. 새 그룹이 과거를 다 읽는 장면은 [99 종합 실습](99-종합실습.md)에서 봐요.

---

## ✏️ 연습문제

**1.** 파티션 3개인 토픽을 그룹 `mail` 로 5대의 서버가 받으면?

<details>
<summary>정답 보기</summary>

3대가 파티션을 하나씩 맡고 2대는 아무것도 안 받아요 (대기). 한 서버가 죽으면 놀던 서버가 리밸런스로 그 파티션을 맡아요.
</details>

**2.** 알림 서비스 서버 2대가 같은 메시지를 **둘 다** 보내서 메일이 두 번 갔어요. 무엇이 잘못됐을까요?

<details>
<summary>정답 보기</summary>

두 서버의 `groupId` 가 달랐을 가능성이 커요 (예: 서버 이름을 그룹 이름에 넣음). 같은 그룹이어야 나눠 받아요. 그룹이 같은데도 두 번 갔다면 리밸런스·재시도로 인한 재전달이니 멱등성(7장)이 필요해요.
</details>

**3.** 새 "추천 서비스" 그룹을 만들어서 지난 7일간의 대출 사건으로 추천을 학습시키고 싶어요. 어떻게 설정할까요?

<details>
<summary>정답 보기</summary>

새 `groupId` 로 만들고 `auto-offset-reset=earliest` 를 설정해요. 커밋된 오프셋이 없으니 보관 중인 처음부터 읽어요. (보관 기간 `retention.ms` 가 7일 이상이어야 해요)
</details>

---

## ✅ 정리
- `@KafkaListener(topics, groupId)` — 공유 상태는 스레드 안전하게, JSON 은 ErrorHandlingDeserializer + 정한 타입
- **그룹끼리는 각자 모두**, **그룹 안에서는 파티션을 나눠서** (파티션 수 = 병렬 한계)
- 리밸런스 = Consumer 가 바뀔 때 파티션 재분배
- 정상 처리 후 커밋 → 죽으면 다시 받음 (최소 한 번). LAG = 안 읽은 개수
- 새 그룹: `earliest` 면 과거부터, `latest` 면 지금부터

---

👈 [04. Producer](04-Producer.md) · 👉 다음: [06. 실패 처리와 DLT](06-실패처리와DLT.md)
