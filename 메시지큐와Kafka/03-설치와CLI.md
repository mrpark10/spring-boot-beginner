# 03. 설치와 CLI — Kafka 띄우고 손으로 보내 보기

## 🎯 이 장을 마치면
- 도커로 Kafka 한 대를 **KRaft 모드** 로 띄워요
- `kafka-topics`, `kafka-console-producer/consumer`, `kafka-consumer-groups` 를 써요
- 스프링에서 토픽을 코드로 만들어요

💻 파일: `kafka/docker-compose.yml`, `kafka/KafkaTopics.java`

---

## 1. 띄우기

```yaml
# kafka/docker-compose.yml
services:
  kafka:
    image: apache/kafka:4.1.0
    container_name: kafka
    ports: ["9092:9092"]
    environment:
      KAFKA_NODE_ID: 1
      KAFKA_PROCESS_ROLES: broker,controller            # 한 대가 브로커 + 컨트롤러 (연습용)
      KAFKA_LISTENERS: PLAINTEXT://:9092,CONTROLLER://:9093
      KAFKA_ADVERTISED_LISTENERS: PLAINTEXT://localhost:9092
      KAFKA_CONTROLLER_QUORUM_VOTERS: 1@localhost:9093
      KAFKA_OFFSETS_TOPIC_REPLICATION_FACTOR: 1         # 한 대뿐이라 복제 1 (운영은 3)
      KAFKA_NUM_PARTITIONS: 3
      ...
```
```bash
docker compose -f kafka/docker-compose.yml up -d
docker exec kafka /opt/kafka/bin/kafka-topics.sh --version
# 4.1.0
```
| 설정 | 뜻 |
|---|---|
| `PROCESS_ROLES: broker,controller` | KRaft: 메시지 저장(broker)과 클러스터 관리(controller)를 한 대가 |
| `ADVERTISED_LISTENERS` | 손님(스프링)에게 "이 주소로 접속해" 라고 알려 주는 주소 |

> ⚠️ **advertised listeners 함정**: 손님은 처음 접속한 뒤 Kafka 가 알려 준 주소로 **다시** 접속해요. 여기 `kafka:9092` (컨테이너 이름)를 쓰면 내 컴퓨터의 스프링은 그 이름을 몰라서 연결이 안 돼요. 손님이 있는 곳에서 닿는 주소를 써야 해요. (컨테이너 안과 밖 둘 다 쓰려면 리스너를 두 개 만들어요)

---

## 2. CLI 로 만져 보기

### 토픽 만들기·보기
```bash
docker exec kafka /opt/kafka/bin/kafka-topics.sh --bootstrap-server localhost:9092 \
  --create --topic hello --partitions 3
# Created topic hello.

docker exec kafka /opt/kafka/bin/kafka-topics.sh --bootstrap-server localhost:9092 --describe --topic hello
```
```
Topic: hello	PartitionCount: 3	ReplicationFactor: 1	Configs: min.insync.replicas=1
	Topic: hello	Partition: 0	Leader: 1	Replicas: 1	Isr: 1
	Topic: hello	Partition: 1	Leader: 1	Replicas: 1	Isr: 1
	Topic: hello	Partition: 2	Leader: 1	Replicas: 1	Isr: 1
```

### 키와 함께 보내기
```bash
printf 'k1:첫 번째\nk2:두 번째\nk1:세 번째\n' | docker exec -i kafka /opt/kafka/bin/kafka-console-producer.sh \
  --bootstrap-server localhost:9092 --topic hello \
  --property parse.key=true --property key.separator=:
```
(직접 칠 때는 `printf ... |` 없이 `docker exec -it ...` 로 실행하고 한 줄씩 입력, Ctrl+C 로 끝)

### 받기
```bash
docker exec kafka /opt/kafka/bin/kafka-console-consumer.sh --bootstrap-server localhost:9092 \
  --topic hello --from-beginning --group cli-group \
  --property print.key=true --property print.partition=true --property print.offset=true
```
실제 출력:
```
Partition:2	Offset:0	k1	첫 번째
Partition:2	Offset:1	k1	세 번째
Partition:0	Offset:0	k2	두 번째
```
- `k1` 둘은 같은 파티션 2에 순서대로 (오프셋 0, 1) — **같은 키 = 같은 파티션**
- 보낸 순서는 첫·두·세 번째였는데 받은 순서는 첫·**세**·두 번째 — **파티션끼리는 순서가 없어요** ([2장](02-Kafka핵심개념.md))

### 그룹이 어디까지 읽었나
```bash
docker exec kafka /opt/kafka/bin/kafka-consumer-groups.sh --bootstrap-server localhost:9092 --describe --group cli-group
```
```
GROUP      TOPIC  PARTITION  CURRENT-OFFSET  LOG-END-OFFSET  LAG
cli-group  hello  2          2               2               0
cli-group  hello  0          1               1               0
cli-group  hello  1          0               0               0
```
| 칸 | 뜻 |
|---|---|
| CURRENT-OFFSET | 이 그룹이 커밋한 위치 (다음에 읽을 번호) |
| LOG-END-OFFSET | 파티션 끝 (다음에 쓰일 번호) |
| **LAG** | 아직 안 읽은 개수 = 끝 − 현재. 5장·10장에서 중요해요 |

### 자주 쓰는 명령
| 명령 | 하는 일 |
|---|---|
| `kafka-topics.sh --list` | 토픽 목록 |
| `kafka-topics.sh --delete --topic x` | 토픽 삭제 |
| `kafka-consumer-groups.sh --list` | 그룹 목록 |
| `kafka-consumer-groups.sh --reset-offsets --to-earliest --group g --topic t --execute` | 그룹 오프셋 되돌리기 (Consumer 가 꺼져 있을 때) |
| `kafka-configs.sh --alter --entity-type topics --entity-name t --add-config retention.ms=86400000` | 보관 기간 1일로 |

> 💡 화면으로 보고 싶으면 Kafka UI, AKHQ, Redpanda Console 같은 도구를 컨테이너로 띄울 수 있어요.

---

## 3. 스프링에서 토픽 만들기

```java
@Configuration
@Profile("kafka")
public class KafkaTopics {

    public static final String LOAN_EVENTS = "library.loan-events";
    public static final String LOAN_EVENTS_DLT = LOAN_EVENTS + "-dlt";

    @Bean
    NewTopic loanEvents() {
        return TopicBuilder.name(LOAN_EVENTS).partitions(3).replicas(1).build();   // 운영은 replicas(3)
    }
    ...
}
```
`NewTopic` Bean 이 있으면 스프링 부트의 `KafkaAdmin` 이 서버가 켜질 때 **없으면 만들어요** (있으면 그대로). 파티션 수를 늘리는 건 되지만 **줄이는 건 안 돼요.**

```properties
# application-kafka.properties
spring.kafka.bootstrap-servers=${KAFKA_SERVERS:localhost:9092}
```
> 💡 운영에서는 Kafka 브로커 설정 `auto.create.topics.enable=false` 로 두고, 토픽은 코드나 인프라 도구(Terraform 등)로 **명시적으로** 만들어요. 오타 난 토픽 이름으로 보냈을 때 몰래 새 토픽이 생기는 걸 막아요.

---

## ✏️ 연습문제

**1.** 토픽 `orders` 를 파티션 6개로 만드는 명령은?

<details>
<summary>정답 보기</summary>

`docker exec kafka /opt/kafka/bin/kafka-topics.sh --bootstrap-server localhost:9092 --create --topic orders --partitions 6`
</details>

**2.** `kafka-consumer-groups --describe` 결과 LAG 이 계속 커지고 있어요. 무슨 뜻일까요?

<details>
<summary>정답 보기</summary>

들어오는 속도보다 Consumer 가 처리하는 속도가 느려서 안 읽은 메시지가 쌓이고 있어요. Consumer 가 죽었거나, 처리가 느리거나(외부 API 지연), 파티션·Consumer 수가 부족한 경우예요. (10장)
</details>

**3.** 스프링이 `kafka:9092` 로 연결하려다 실패한다는 로그가 나와요. 무엇을 의심할까요?

<details>
<summary>정답 보기</summary>

`KAFKA_ADVERTISED_LISTENERS` 가 컨테이너 안에서만 통하는 이름(`kafka:9092`)으로 돼 있어서, 처음 접속 후 그 주소로 다시 연결하려다 실패하는 거예요. 내 컴퓨터에서 접속한다면 `localhost:9092` 로 알려 주게 바꿔요.
</details>

---

## ✅ 정리
- `apache/kafka` 이미지로 KRaft 한 대. advertised listeners 는 **손님이 닿는 주소** 로
- CLI: topics (만들기·보기), console-producer/consumer (키·파티션·오프셋 보기), consumer-groups (LAG)
- 스프링은 `NewTopic` Bean → KafkaAdmin 이 자동 생성. 파티션은 늘릴 수만 있음

---

👈 [02. Kafka 핵심 개념](02-Kafka핵심개념.md) · 👉 다음: [04. Producer](04-Producer.md)
