# 02. Redis 시작하기 — 띄우고, 넣고, 꺼내고, 사라지게

## 🎯 이 장을 마치면
- 도커로 Redis 를 띄우고 `redis-cli` 로 접속해요
- `SET`, `GET`, `DEL`, `EXISTS`, `EXPIRE`, `TTL` 로 키를 다뤄요
- 키 이름 짓는 규칙과 **운영에서 `KEYS *` 를 쓰면 안 되는 이유** 를 알아요

---

## 1. 띄우기

```bash
docker run -d --name redis -p 6379:6379 redis:7-alpine
docker ps --format "table {{.Names}}\t{{.Image}}\t{{.Ports}}"
# redis   redis:7-alpine   0.0.0.0:6379->6379/tcp
```
- 6379 = Redis 기본 포트 ([네트워크 3장](../네트워크/03-IP주소와포트.md))
- 처음엔 이미지를 내려받아요 (도커 2장)

### redis-cli 로 접속
```bash
docker exec -it redis redis-cli
127.0.0.1:6379> PING
PONG
```
`PONG` 이 오면 살아 있어요. 나갈 땐 `exit`.

> 💡 명령은 대소문자 상관없어요 (`set` = `SET`). 이 과정은 구별하기 쉽게 대문자로 써요.

---

## 2. 넣고 꺼내기

```
127.0.0.1:6379> SET name chulsoo
OK
127.0.0.1:6379> GET name
"chulsoo"
127.0.0.1:6379> GET nothing
(nil)                              ← 없는 키 = nil (자바에서는 null)
127.0.0.1:6379> EXISTS name
(integer) 1                        ← 있으면 1, 없으면 0
127.0.0.1:6379> DEL name
(integer) 1                        ← 지운 개수
127.0.0.1:6379> EXISTS name
(integer) 0
```
Redis 는 **키 하나에 값 하나** 를 저장하는 거대한 `Map<String, 값>` 이라고 생각하면 돼요.

---

## 3. ⏳ 사라지게 하기 — TTL

```
127.0.0.1:6379> SET code 1234 EX 60      ← 60초 뒤 자동 삭제 (인증번호처럼)
OK
127.0.0.1:6379> TTL code
(integer) 60                             ← 남은 초
127.0.0.1:6379> SET name chulsoo
OK
127.0.0.1:6379> TTL name
(integer) -1                             ← -1 = 만료 없음 (영원히)
127.0.0.1:6379> EXPIRE name 100          ← 나중에 만료 붙이기
(integer) 1
127.0.0.1:6379> PERSIST name             ← 만료 없애기
(integer) 1
127.0.0.1:6379> TTL nothing
(integer) -2                             ← -2 = 키가 없음
```

| TTL 결과 | 뜻 |
|---|---|
| 양수 | 남은 초 |
| `-1` | 있지만 만료 없음 |
| `-2` | 키 없음 |

> 💡 **캐시·토큰·잠금은 거의 다 TTL 을 붙여요.** 깜빡하고 안 붙이면 메모리에 영원히 쌓여요 (11장 메모리 정책).

### "없을 때만" 저장 — NX
```
127.0.0.1:6379> SET once v NX
OK
127.0.0.1:6379> SET once v2 NX
(nil)                              ← 이미 있어서 저장 안 됨
```
`NX` (Not eXists) — 9장 분산 락의 핵심 재료예요.

---

## 4. 키 이름 짓기

| 규칙 | 예 |
|---|---|
| `:` 로 단계 나누기 | `book:1`, `user:42:cart`, `login:fail:a@b.com` |
| 앞에 용도·앱 이름 | `library::book::1` (5장 캐시), `rate:...` (7장) |
| 너무 길지 않게 | 키도 메모리를 써요 |

```
127.0.0.1:6379> TYPE book:1        ← 어떤 자료구조인지 (3장)
hash
127.0.0.1:6379> DBSIZE             ← 키 개수
(integer) 9
```

### ⚠️ 운영에서 `KEYS *` 금지
```
127.0.0.1:6379> KEYS *             ← 모든 키를 한 번에 훑어요
```
Redis 는 **한 번에 한 명령씩** 처리해요 (1장). 키가 수백만 개면 `KEYS *` 가 몇 초 동안 **Redis 전체를 멈춰** 서 그동안 다른 요청이 전부 대기해요. 장애 사례 단골이에요.
```bash
docker exec redis redis-cli --scan --pattern 'rate:*'     # SCAN: 조금씩 나눠서 훑기 (안전)
```
연습용 로컬 Redis 에서는 `KEYS` 를 써도 괜찮아요.

---

## 5. 정리 명령

```
127.0.0.1:6379> FLUSHALL           ← ⚠️ 전부 삭제 (연습용에서만!)
```
```bash
docker stop redis && docker rm redis      # 컨테이너째 지우기 (볼륨이 없으면 데이터도 — 도커 5장)
```

### 한글은?
```
127.0.0.1:6379> SET kor 안녕
OK
127.0.0.1:6379> GET kor
"\xec\x95\x88\xeb\x85\x95"         ← 바이트로 보여요 (데이터는 멀쩡)
```
```bash
docker exec -it redis redis-cli --raw     # --raw 로 접속하면 "안녕" 그대로
```

---

## ⚠️ 자주 하는 실수

| 증상 | 원인 |
|---|---|
| `Could not connect to Redis at 127.0.0.1:6379: Connection refused` | Redis 가 안 떠 있음 → `docker ps`, `docker start redis` |
| 값이 갑자기 사라짐 | TTL 이 걸려 있었음 → `TTL 키` 로 확인 |
| 운영 Redis 가 몇 초씩 멈춤 | `KEYS *` 같은 무거운 명령 → `SCAN` |
| 컨테이너를 지웠더니 데이터가 없음 | 볼륨 없음 (11장 영속성) |

---

## ✏️ 연습문제

**1.** 인증번호 `482913` 을 `auth:010-1234-5678` 키에 3분 동안만 저장하는 명령은?

<details>
<summary>정답 보기</summary>

`SET auth:010-1234-5678 482913 EX 180`
</details>

**2.** `TTL` 결과가 `-1` 과 `-2` 일 때 각각의 뜻은?

<details>
<summary>정답 보기</summary>

`-1` = 키는 있는데 만료가 없음, `-2` = 키가 없음.
</details>

**3.** 운영 Redis 에서 `rate:` 로 시작하는 키를 찾아야 해요. 어떤 명령을 써야 할까요?

<details>
<summary>정답 보기</summary>

`redis-cli --scan --pattern 'rate:*'` (SCAN). `KEYS rate:*` 는 전체를 한 번에 훑어서 Redis 를 멈출 수 있어요.
</details>

---

## ✅ 정리
- `docker run -d --name redis -p 6379:6379 redis:7-alpine`, `docker exec -it redis redis-cli`
- `SET` / `GET` / `DEL` / `EXISTS`, 없으면 `(nil)`
- **TTL**: `SET k v EX 60`, `EXPIRE`, `TTL`(-1 없음, -2 키 없음), `PERSIST`
- `SET k v NX` = 없을 때만 (락의 재료)
- 키는 `용도:번호` 모양, 운영에서 `KEYS *` 금지 → `SCAN`

---

👈 [01. 캐시란?](01-캐시란.md) · 👉 다음: [03. 자료구조 5가지](03-자료구조.md)
