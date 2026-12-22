# 04. Producer — 사건 보내기

## 🎯 이 장을 마치면
- `KafkaTemplate` 으로 키·값을 보내고 결과(파티션·오프셋)를 받아요
- 객체를 **JSON** 으로 보내는 직렬화 설정을 해요
- `acks`, `enable.idempotence` 가 "얼마나 확실히 쓰나" 를 어떻게 바꾸는지 알아요

💻 코드: `kafka/LoanEventProducer.java`, `kafka/LoanEvent.java`, `application-kafka.properties`

---

## 1. 보낼 사건

```java
public record LoanEvent(String eventId, Type type, long memberId, long bookId, Instant occurredAt) {

    public enum Type { BORROWED, RETURNED }

    public static LoanEvent of(Type type, long memberId, long bookId) {
        return new LoanEvent(UUID.randomUUID().toString(), type, memberId, bookId, Instant.now());
    }
}
```
| 칸 | 왜 |
|---|---|
| `eventId` | 같은 사건이 두 번 오면 알아보기 (7장 멱등성) |
| `type` | 과거형 사건 이름 |
| `occurredAt` | 언제 일어났나 — 받는 쪽이 늦게 처리해도 원래 시각을 알게 |

> 💡 사건에는 **받는 쪽이 다시 물어보지 않아도 될 만큼** 정보를 담아요. 너무 적으면 받는 쪽이 대출 서비스 API 를 또 불러야 하고(다시 결합), 너무 많으면 무거워져요.

---

## 2. KafkaTemplate 으로 보내기

```java
@Component
@Profile("kafka")
public class LoanEventProducer {

    private final KafkaTemplate<String, LoanEvent> kafkaTemplate;

    public CompletableFuture<SendResult<String, LoanEvent>> send(LoanEvent event) {
        return kafkaTemplate.send(KafkaTopics.LOAN_EVENTS, String.valueOf(event.memberId()), event)
                //                 토픽                     키 (회원 번호)                    값
                .whenComplete((result, ex) -> {
                    if (ex != null) {
                        log.error("보내기 실패 eventId={}", event.eventId(), ex);
                    } else {
                        log.info("보냄 eventId={} partition={} offset={}", event.eventId(),
                                result.getRecordMetadata().partition(), result.getRecordMetadata().offset());
                    }
                });
    }
}
```
- `send` 는 **바로 돌아와요** (비동기). 실제로 브로커에 쓰였는지는 `CompletableFuture` 로 나중에 알아요
- 실패를 꼭 확인하세요. 안 보면 메시지가 **조용히 사라질** 수 있어요
- 실습 API 는 결과를 보여 주려고 `.get()` 으로 기다려요 (실무 API 에서는 보통 안 기다려요 — 기다리면 비동기의 장점이 줄어요)

```bash
for m in 1 2 3; do curl -s -X POST "localhost:8089/kafka/events?memberId=$m&bookId=3"; echo; done
curl -s -X POST "localhost:8089/kafka/events?memberId=1&bookId=5&type=RETURNED"
```
실제 결과:
```json
{"offset":0,"eventId":"8197e23a-...","partition":0}     ← 1번 회원
{"offset":0,"eventId":"df6be6b7-...","partition":2}     ← 2번 회원
{"offset":1,"eventId":"6f09f907-...","partition":2}     ← 3번 회원 (2번과 같은 파티션이 된 건 우연)
{"offset":1,"eventId":"475c0b6b-...","partition":0}     ← 1번 회원 반납 → 다시 파티션 0 ✅
```
1번 회원의 빌림(오프셋 0)과 반납(오프셋 1)이 같은 파티션에 순서대로 들어갔어요.

---

## 3. JSON 으로 보내기 — 직렬화

Kafka 는 **바이트** 만 알아요. 객체 → 바이트로 바꾸는 게 serializer 예요.
```properties
spring.kafka.producer.key-serializer=org.apache.kafka.common.serialization.StringSerializer
spring.kafka.producer.value-serializer=org.springframework.kafka.support.serializer.JacksonJsonSerializer
```
- `JacksonJsonSerializer` 는 spring-kafka 4 의 Jackson 3 용 (예전 `JsonSerializer` 는 Jackson 2 용)
- 기본으로 `__TypeId__` 헤더에 자바 클래스 이름을 실어 보내요. 받는 쪽이 자바가 아니거나 패키지가 다르면 이게 문제가 돼서, 이 저장소는 받는 쪽에서 헤더를 무시하고 정해 둔 타입으로 읽어요 (5장)

| 형식 | 특징 |
|---|---|
| **JSON** | 사람이 읽기 쉬움, 어느 언어든. 스키마 검사 없음 (이 과정) |
| Avro / Protobuf + Schema Registry | 작고 빠름, **스키마 변경 규칙을 강제** — 팀·서비스가 많을 때 |

> ⚠️ **사건 모양 바꾸기 조심**: Kafka 에는 옛 모양 메시지가 며칠씩 남아 있어요. 칸을 **추가** 하는 건 괜찮지만 (받는 쪽이 모르는 칸 무시), 칸 이름을 바꾸거나 지우면 옛 메시지·옛 Consumer 가 깨져요.

---

## 4. 얼마나 확실히 쓸까 — acks

```properties
spring.kafka.producer.acks=all
spring.kafka.producer.properties.enable.idempotence=true
```
| acks | "다 썼어요" 라고 답하는 시점 | 빠르기 | 잃을 위험 |
|---|---|---|---|
| `0` | 안 기다림 | 가장 빠름 | 큼 |
| `1` | 리더만 썼을 때 | 빠름 | 리더가 복제 전에 죽으면 잃음 |
| **`all`** | 리더 + ISR 복제본 모두 | 느림 | 가장 작음 (Kafka 3.0+ 기본) |

`acks=all` + 토픽의 `min.insync.replicas=2` (복제 3일 때) 면 "적어도 두 곳에 써져야 성공" — 운영의 흔한 조합이에요.

### enable.idempotence — 재시도가 중복을 만들지 않게
```
Producer ──메시지──▶ 브로커 (썼음)
         ◀──응답 ✗── (네트워크에서 응답이 사라짐)
Producer ──재시도──▶ 브로커 (또 씀?! 😱)
```
idempotence 를 켜면 Producer 가 메시지에 번호를 붙여서, 브로커가 **같은 번호는 한 번만** 써요. (Kafka 3.0+ 에선 기본으로 켜져 있지만 의도를 드러내려고 명시했어요)
> ⚠️ 이건 **Producer → 브로커** 구간의 중복만 막아요. "API 가 두 번 불려서 사건을 두 번 보냄" 같은 중복은 못 막아요 → 받는 쪽 멱등성(7장)이 여전히 필요해요.

---

## 5. 그 밖의 설정

| 설정 | 뜻 |
|---|---|
| `linger.ms` | 조금 기다렸다 모아서 보내기 (처리량 ↑, 지연 약간 ↑) |
| `batch.size` | 한 번에 모아 보낼 크기 |
| `compression.type` | `lz4`, `zstd` 압축 |
| `retries`, `delivery.timeout.ms` | 실패 시 재시도 횟수·전체 제한 시간 |

---

## ✏️ 연습문제

**1.** 주문 사건을 보낼 때 같은 주문의 "생성 → 결제 → 배송" 순서를 지키려면 키를 무엇으로?

<details>
<summary>정답 보기</summary>

주문 번호. 같은 키는 같은 파티션으로 가서 순서가 지켜져요.
</details>

**2.** `kafkaTemplate.send(...)` 만 부르고 결과를 확인하지 않았어요. 브로커가 꺼져 있었다면?

<details>
<summary>정답 보기</summary>

`send` 는 바로 돌아오고, 재시도하다 `delivery.timeout.ms`(기본 2분) 뒤 실패해요. 결과(`CompletableFuture`)를 확인하지 않으면 아무도 모르고 메시지가 사라져요. `whenComplete` 로 실패를 기록하거나, 중요한 메시지는 Outbox(8장)로 보내요.
</details>

**3.** `acks=all` 인데도 메시지를 잃을 수 있는 경우는?

<details>
<summary>정답 보기</summary>

복제본이 리더 하나뿐(ISR=1)이면 `all` 이어도 리더만 쓰면 성공이라, 그 리더의 디스크가 망가지면 잃어요. 그래서 `min.insync.replicas=2` 를 같이 설정해요. (이 과정의 연습용 브로커 1대가 바로 그 상태예요)
</details>

---

## ✅ 정리
- `kafkaTemplate.send(토픽, 키, 값)` → `CompletableFuture` 로 결과(파티션·오프셋) — **실패 확인 필수**
- 키 = 순서 단위 (회원 번호). 값은 `JacksonJsonSerializer` 로 JSON
- `acks=all` + `min.insync.replicas` + `enable.idempotence` 로 확실하게
- 사건 모양은 **추가만** 안전하게

---

👈 [03. 설치와 CLI](03-설치와CLI.md) · 👉 다음: [05. Consumer 와 그룹](05-Consumer와그룹.md)
