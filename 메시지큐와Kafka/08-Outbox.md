# 08. Transactional Outbox — DB 저장과 메시지를 함께

## 🎯 이 장을 마치면
- "DB 에 저장하고 Kafka 로 보내기" 가 왜 위험한지 (**이중 쓰기 문제**) 설명해요
- **Outbox 패턴** 으로 저장과 메시지를 한 트랜잭션에 묶어요
- relay 가 왜 **최소 한 번** 이 되는지, 그래서 7장이 왜 필요한지 연결해요

💻 코드: `OutboxService.java`, `db/kafka/V100__create_outbox.sql`, `KafkaSchedulingConfig.java`

---

## 1. 이중 쓰기 문제

```java
@Transactional
public LoanResponse borrow(LoanRequest request) {
    LoanResponse response = libraryService.borrow(request);   // ① DB 에 대출 저장
    producer.send(LoanEvent.of(BORROWED, ...));                // ② Kafka 로 보내기
    return response;
}                                                              // ③ 여기서 DB 커밋
```
DB 와 Kafka 는 **서로 다른 시스템** 이라 하나의 트랜잭션이 아니에요.
| 순간 | 결과 |
|---|---|
| ② 후 ③ 커밋이 실패 (DB 오류) | Kafka 에는 "빌렸다" 가 갔는데 DB 엔 대출이 **없음** → 알림이 거짓말 |
| ① 후 ② 직전에 서버가 죽음 | DB 엔 대출이 있는데 사건이 **안 감** → 통계·포인트가 영원히 모름 |
| ② 의 Kafka 가 잠깐 죽어 있음 | 대출 API 까지 실패? 아니면 사건을 버림? |

커밋 **후** 에 보내도(`@TransactionalEventListener(AFTER_COMMIT)`) 두 번째 문제(보내기 전 죽음)는 남아요.

---

## 2. Outbox — 보낼 메시지를 DB 에 같이 저장

```
┌──────────── 하나의 DB 트랜잭션 ─────────────┐
│ ① loans 에 대출 INSERT                       │
│ ② outbox_events 에 "보낼 사건" INSERT        │  → 둘 다 되거나, 둘 다 안 되거나
└──────────────────────────────────────────────┘
        ↓ (따로, 1초마다)
   relay: outbox 에서 안 보낸 것 읽기 → Kafka 로 보내기 → sent_at 표시
```

### 테이블 (kafka 프로필에서만)
```sql
CREATE TABLE outbox_events (
    id           BIGINT AUTO_INCREMENT PRIMARY KEY,
    event_id     VARCHAR(36)  NOT NULL UNIQUE,
    topic        VARCHAR(100) NOT NULL,
    message_key  VARCHAR(100) NOT NULL,
    payload      TEXT         NOT NULL,      -- JSON
    created_at   TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    sent_at      TIMESTAMP    NULL           -- 보냈으면 시각, 아직이면 NULL
);
```
```properties
# application-kafka.properties — 기본 마이그레이션 V1~V3 + kafka 전용 폴더
spring.flyway.locations=classpath:db/migration,classpath:db/kafka
```
> 💡 이 테이블을 `db/kafka` 에 따로 둔 이유: 다른 과정(프로필 없이)에서는 이 테이블이 필요 없고, 기존 마이그레이션 개수(3개)를 확인하는 테스트도 그대로 두려고요.

### 저장 — 한 트랜잭션
```java
@Transactional
public LoanResponse borrow(LoanRequest request) {
    LoanResponse response = libraryService.borrow(request);         // 9강 대출 (같은 트랜잭션에 참여)
    LoanEvent event = LoanEvent.of(LoanEvent.Type.BORROWED, request.memberId(), request.bookId());
    jdbcTemplate.update("INSERT INTO outbox_events (event_id, topic, message_key, payload) VALUES (?, ?, ?, ?)",
            event.eventId(), KafkaTopics.LOAN_EVENTS, String.valueOf(event.memberId()),
            objectMapper.writeValueAsString(event));
    return response;
}
```
여기엔 Kafka 가 **없어요.** Kafka 가 죽어 있어도 대출은 성공하고, 사건은 outbox 에 안전하게 남아요.

### relay — 따로 보내기
```java
@Scheduled(fixedDelay = 1000)
public void relay() {
    List<Map<String, Object>> rows = jdbcTemplate.queryForList(
            "SELECT id, topic, message_key, payload FROM outbox_events WHERE sent_at IS NULL ORDER BY id LIMIT 100");
    for (Map<String, Object> row : rows) {
        try {
            LoanEvent event = objectMapper.readValue((String) row.get("payload"), LoanEvent.class);
            kafkaTemplate.send((String) row.get("topic"), (String) row.get("message_key"), event)
                    .get();                                                   // 정말 보내졌는지 기다리기
            jdbcTemplate.update("UPDATE outbox_events SET sent_at = CURRENT_TIMESTAMP WHERE id = ?", row.get("id"));
        } catch (Exception e) {
            log.warn("outbox 보내기 실패, 다음에 다시 id={}", row.get("id"), e);
            return;                                                           // 순서를 지키려고 여기서 멈춤
        }
    }
}
```
`@Scheduled` 를 쓰려면 `@EnableScheduling` 이 필요해요 (`KafkaSchedulingConfig`, kafka 프로필에서만).

### 실제 결과
```bash
curl -X POST localhost:8089/kafka/outbox/borrow -H 'Content-Type: application/json' -d '{"memberId":1,"bookId":2}'
# {"id":1,"memberId":1,"memberName":"철수","bookId":2,"bookTitle":"스프링 부트 입문",...}
curl localhost:8089/kafka/status     # 바로
# notifications: []                   outboxUnsent: 1     ← 아직 outbox 에만
curl localhost:8089/kafka/status     # 1~2초 뒤
# notifications: ['1번 회원님, 2번 책 대출 완료']   borrowsPerBook: {'2': 1}   outboxUnsent: 0
```
```
INFO ... [scheduling-1] com.example.demo.kafka.OutboxService : outbox 보냄 id=1
```
대출 API 는 Kafka 를 기다리지 않고 응답했고, 사건은 relay 가 잠시 뒤에 보냈어요.

---

## 3. ⚠️ relay 는 최소 한 번

```
relay: Kafka 로 보냄 ✅ → (sent_at 표시 직전에 서버가 죽음 💥)
다시 뜬 relay: sent_at 이 NULL 이네? → 또 보냄
```
같은 사건이 두 번 갈 수 있어요. 그래서:
- 사건에 `eventId` 를 넣고 (outbox 의 `event_id UNIQUE` 와 같은 값)
- 받는 쪽은 **멱등** 하게 ([7장](07-멱등성과전달보장.md))

**Outbox + 멱등 Consumer = 사건을 잃지도 않고, 중복 처리도 안 함.** 이 둘은 짝이에요.

---

## 4. 더 나아가기

| 주제 | 내용 |
|---|---|
| 서버가 여러 대 | relay 가 동시에 같은 줄을 보내지 않게 — `SELECT ... FOR UPDATE SKIP LOCKED`, 또는 relay 를 한 대만 (ShedLock), 또는 Redis 분산 락 ([Redis 과정](../Redis와캐싱/00-커리큘럼.md)) |
| 보낸 줄 정리 | `sent_at` 이 7일 지난 줄 삭제 |
| 폴링 대신 CDC | **Debezium** 이 DB 변경 로그(binlog)를 읽어 outbox INSERT 를 Kafka 로 바로 → 1초 지연·폴링 부하 없음 |
| 받는 쪽의 Outbox | "받아서 처리 + 다음 사건 보내기" 도 같은 문제 → 받는 쪽도 outbox (Inbox/Outbox) |

---

## ✏️ 연습문제

**1.** Outbox 없이 "커밋 후에 Kafka 로 보내기" 만 해도 생기는 문제는?

<details>
<summary>정답 보기</summary>

커밋 직후, 보내기 전에 서버가 죽거나 Kafka 가 응답하지 않으면 사건이 사라져요. DB 엔 대출이 있는데 다른 서비스는 영원히 몰라요.
</details>

**2.** relay 가 실패했을 때 `continue` 로 다음 줄을 보내지 않고 `return` 으로 멈춘 이유는?

<details>
<summary>정답 보기</summary>

순서를 지키려고요. 1번이 실패했는데 2번을 먼저 보내면, 같은 회원의 "빌림(1번) → 반납(2번)" 순서가 뒤바뀔 수 있어요. 다음 주기에 1번부터 다시 시도해요. (순서가 상관없는 사건이면 continue 로 처리량을 높일 수도 있어요)
</details>

**3.** 서버 3대가 모두 relay 를 돌리면 어떤 문제가 생기고, 어떻게 막을까요?

<details>
<summary>정답 보기</summary>

세 서버가 같은 `sent_at IS NULL` 줄을 동시에 읽어 같은 사건을 세 번 보낼 수 있어요. `SELECT ... FOR UPDATE SKIP LOCKED` 로 줄을 나눠 갖거나, ShedLock·분산 락으로 relay 를 한 대만 돌려요. (어차피 받는 쪽은 멱등해야 해요)
</details>

---

## ✅ 정리
- DB 와 Kafka 는 한 트랜잭션이 아님 → 이중 쓰기 문제 (거짓 사건 / 잃어버린 사건)
- **Outbox**: 같은 DB 트랜잭션에 "보낼 사건" 저장 → relay 가 따로 보내고 표시
- relay 는 **최소 한 번** → 받는 쪽 멱등성과 짝
- 여러 대면 SKIP LOCKED·ShedLock, 지연을 줄이려면 CDC(Debezium)

---

👈 [07. 멱등성과 전달 보장](07-멱등성과전달보장.md) · 👉 다음: [09. 테스트](09-테스트.md)
