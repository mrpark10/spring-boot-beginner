# 04. 스프링에서 Redis — StringRedisTemplate 과 redis 프로필

## 🎯 이 장을 마치면
- `spring-boot-starter-data-redis` 로 스프링에 Redis 를 연결해요
- `StringRedisTemplate` 으로 3장의 명령을 자바 코드로 써요
- **redis 프로필** 로 Redis 기능을 켜고 끄는 이유와, 헬스 체크 설정을 알아요

💻 코드: `redis/RedisBasicsController.java`, `application-redis.properties`

---

## 1. 의존성

```groovy
implementation 'org.springframework.boot:spring-boot-starter-data-redis'   // Redis 연결 (Lettuce)
implementation 'org.springframework.boot:spring-boot-starter-cache'        // @Cacheable (5장)
```
- 스프링 부트가 **Lettuce** 라는 Redis 클라이언트로 연결을 만들어 줘요 (JDBC 의 MySQL 드라이버 같은 것)
- `RedisTemplate`, `StringRedisTemplate` Bean 도 자동으로 생겨요

## 2. 연결 설정 — redis 프로필

`src/main/resources/application-redis.properties`
```properties
spring.data.redis.host=${REDIS_HOST:localhost}
spring.data.redis.port=${REDIS_PORT:6379}
spring.data.redis.timeout=2s                  # 2초 안에 답이 없으면 포기 (네트워크 12장)
management.health.redis.enabled=true          # /actuator/health 에 Redis 상태 포함
```
`application.properties` (기본)
```properties
management.health.redis.enabled=false         # 프로필 없이 켤 때 Redis 가 없어도 health 가 DOWN 이 안 되게
```

### 왜 프로필로 나눴어요?
| | redis 프로필 없음 (기본) | redis 프로필 |
|---|---|---|
| `/redis/**` API | 없음 | 켜짐 |
| `@Cacheable` | 동작 안 함 (`@EnableCaching` 이 꺼져 있어서) | Redis 캐시 |
| Redis 가 꺼져 있으면 | 상관없음 | 에러 |

이 저장소에는 1~13강, 시큐리티, 쿠버네티스 등 **Redis 없이도 돌아가야 하는** 예제가 많아요. 그래서 이 과정의 코드는 전부 `@Profile("redis")` 를 붙였어요.
> 💡 Redis 연결은 처음 쓸 때 만들어져요(지연 연결). 그래서 프로필 없이 켜도 서버 시작은 문제없어요. 다만 actuator 의 Redis 헬스 체크가 Redis 에 접속을 시도하다가 실패하면 `/actuator/health` 전체가 `DOWN`(503)이 돼요 → docker compose healthcheck 나 쿠버네티스 프로브가 실패해요. 그래서 기본은 꺼 뒀어요.

```bash
docker run -d --name redis -p 6379:6379 redis:7-alpine
./gradlew bootRun --args='--spring.profiles.active=redis --server.port=8089'
```

---

## 3. StringRedisTemplate — 3장 명령을 자바로

```java
@RestController
@RequestMapping("/redis/kv")
@Profile("redis")
@RequiredArgsConstructor
public class RedisBasicsController {

    private final StringRedisTemplate redis;      // 키도 값도 "글자"

    @PutMapping("/{key}")
    public Map<String, Object> put(@PathVariable String key, @RequestParam String value,
                                   @RequestParam(required = false) Long ttlSeconds) {
        if (ttlSeconds == null) {
            redis.opsForValue().set(key, value);                                   // SET key value
        } else {
            redis.opsForValue().set(key, value, Duration.ofSeconds(ttlSeconds));   // SET key value EX 30
        }
        return Map.of("key", key, "saved", true);
    }

    @GetMapping("/{key}")
    public Map<String, Object> get(@PathVariable String key) {
        String value = redis.opsForValue().get(key);                               // GET key → 없으면 null
        if (value == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, key + " 은(는) 없거나 만료됐어요");
        }
        Long ttl = redis.getExpire(key);                                           // TTL key
        return Map.of("key", key, "value", value, "ttlSeconds", ttl == null ? -1 : ttl);
    }
}
```
```bash
curl -X PUT "localhost:8089/redis/kv/greeting?value=hello&ttlSeconds=30"
# {"saved":true,"key":"greeting"}
curl localhost:8089/redis/kv/greeting
# {"ttlSeconds":30,"value":"hello","key":"greeting"}
docker exec redis redis-cli GET greeting      # hello  ← 스프링이 넣은 값을 redis-cli 로 확인!
docker exec redis redis-cli TTL greeting      # 30
```

### 명령 ↔ 메서드 대조표
| redis-cli | StringRedisTemplate |
|---|---|
| `SET k v` / `SET k v EX 60` | `opsForValue().set(k, v)` / `set(k, v, Duration.ofSeconds(60))` |
| `SET k v NX EX 3` | `opsForValue().setIfAbsent(k, v, Duration.ofSeconds(3))` → `Boolean` |
| `GET k` | `opsForValue().get(k)` → 없으면 `null` |
| `INCR k` | `opsForValue().increment(k)` → `Long` |
| `GETDEL k` | `opsForValue().getAndDelete(k)` |
| `DEL k` / `EXISTS k` | `delete(k)` / `hasKey(k)` |
| `EXPIRE k 60` / `TTL k` | `expire(k, Duration)` / `getExpire(k)` |
| `HSET` / `HGET` / `HGETALL` | `opsForHash().put / get / entries` |
| `LPUSH` / `LRANGE` / `LTRIM` | `opsForList().leftPush / range / trim` |
| `SADD` / `SMEMBERS` / `SCARD` | `opsForSet().add / members / size` |
| `ZINCRBY` / `ZREVRANGE ... WITHSCORES` | `opsForZSet().incrementScore / reverseRangeWithScores` |

### RedisTemplate vs StringRedisTemplate
| | StringRedisTemplate | RedisTemplate<Object, Object> |
|---|---|---|
| 저장 모양 | 글자 그대로 | 기본은 자바 직렬화(이상한 바이트 `\xac\xed...`) |
| redis-cli 로 보기 | 쉬움 | 어려움 |
| 객체 저장 | JSON 글자로 바꿔서 직접 | 직렬화기(Serializer) 설정 필요 |

> 💡 처음엔 **StringRedisTemplate** 을 추천해요. 객체는 캐시 추상화(5장)가 JSON 으로 알아서 바꿔 줘요.

---

## 4. 연결 풀과 타임아웃

| 설정 | 뜻 |
|---|---|
| `spring.data.redis.timeout=2s` | 명령 하나의 최대 대기. 없으면 Redis 가 멈췄을 때 앱도 같이 멈춰요 ([네트워크 12장](../네트워크/12-장애대응과타임아웃.md)) |
| `spring.data.redis.password` | 운영 Redis 비밀번호 (환경변수로!) |
| `spring.data.redis.ssl.enabled=true` | 암호화 연결 (AWS ElastiCache 전송 중 암호화) |
| `spring.data.redis.lettuce.pool.*` | 연결 풀 (보통 Lettuce 는 연결 하나를 같이 써도 충분해요) |

---

## ⚠️ 자주 하는 실수

| 증상 | 원인 |
|---|---|
| `Unable to connect to Redis` | Redis 가 꺼짐 / 호스트·포트 틀림 / 도커 네트워크(컨테이너 안에서는 `localhost` 아님 — 도커 5장) |
| redis-cli 로 보니 `\xac\xed\x00\x05t...` | `RedisTemplate` 기본 자바 직렬화 → `StringRedisTemplate` 또는 JSON 직렬화기 |
| `/actuator/health` 가 DOWN (503) | Redis 헬스 체크가 켜져 있는데 Redis 가 없음 |
| `/redis/kv` 가 404 | redis 프로필로 안 켬 |

---

## ✏️ 연습문제

**1.** `SET coupon:1:count 0` 을 하고, 요청마다 1 올린 뒤 그 값을 받으려면 어떤 메서드를 쓸까요?

<details>
<summary>정답 보기</summary>

`redis.opsForValue().increment("coupon:1:count")` — 올린 뒤의 값을 `Long` 으로 돌려줘요.
</details>

**2.** 스프링 앱을 도커 compose 로 띄우고 Redis 도 같은 compose 의 `redis` 서비스라면 `spring.data.redis.host` 는?

<details>
<summary>정답 보기</summary>

`redis` (서비스 이름 = 주소, [도커 6장](../도커와쿠버네티스/06-docker-compose.md)). 이 저장소 설정이면 환경변수 `REDIS_HOST=redis`.
</details>

**3.** `opsForValue().get("nothing")` 은 무엇을 돌려줄까요? 왜 null 체크가 필요해요?

<details>
<summary>정답 보기</summary>

`null`. 키가 없거나 TTL 로 사라졌을 수 있어서, 그대로 쓰면 NullPointerException 이 나요.
</details>

---

## ✅ 정리
- `spring-boot-starter-data-redis` → Lettuce 연결 + `StringRedisTemplate`
- 이 저장소는 **redis 프로필** 에서만 Redis 기능 (`@Profile("redis")`, 헬스 체크도 프로필별)
- `opsForValue / Hash / List / Set / ZSet` = 3장 명령과 1:1
- 타임아웃 꼭, 비밀번호는 환경변수

---

👈 [03. 자료구조](03-자료구조.md) · 👉 다음: [05. 스프링 캐시](05-스프링캐시.md)
