# 05. Actuator — 앱이 스스로 상태를 알려 주는 창구

## 🎯 이 장을 마치면
- Actuator 엔드포인트(health, info, metrics, loggers, threaddump, prometheus)를 써요
- **우리만의 헬스 체크** (HealthIndicator)를 만들어요
- liveness / readiness 의 차이를 알고, Actuator 를 **안전하게** 노출해요

💻 코드: `NotificationQueueHealthIndicator.java`, `application.properties` · `application-monitoring.properties`

---

## 1. Actuator 가 뭐예요?

`spring-boot-starter-actuator` 를 넣으면 `/actuator/**` 아래에 운영용 창구가 생겨요. [AWS 3장](../AWS배포/03-배포준비.md)에서 로드밸런서 헬스 체크용으로 `/actuator/health` 를 이미 썼죠.

| 엔드포인트 | 알려 주는 것 |
|---|---|
| `health` | 살아 있나, DB·디스크·Redis 는 괜찮나 |
| `info` | 앱 이름·버전·자바 정보 |
| `metrics` | 지표 목록과 값 (6장) |
| `prometheus` | Prometheus 형식 지표 (7장) |
| `loggers` | 로그 레벨 보기·바꾸기 (2장) |
| `threaddump` | 지금 모든 스레드가 뭘 하나 (11장) |
| `heapdump` | 메모리 통째로 파일 (⚠️ 민감) |
| `env`, `configprops`, `beans`, `mappings` | 설정값·빈·주소 목록 (⚠️ 민감) |

### 기본은 health 만
```properties
# application.properties (기본)
management.endpoints.web.exposure.include=health
```
```properties
# application-monitoring.properties
management.endpoints.web.exposure.include=health,info,metrics,prometheus,loggers,threaddump
management.endpoint.health.show-details=always
```
이 저장소 테스트(`MonitoringCourseTest`)가 기본 프로필에서 `/actuator/prometheus`, `/actuator/env` 가 **404** 인지 확인해요.

---

## 2. health — 자세히 보기

```bash
curl localhost:8089/actuator/health        # monitoring 프로필
```
```json
{
  "components": {
    "db":        { "status": "UP", "details": { "database": "H2", "validationQuery": "isValid()" } },
    "diskSpace": { "status": "UP", "details": { "total": 994610155520, "free": 643274338304, "threshold": 10485760, ... } },
    "livenessState":  { "status": "UP" },
    "notificationQueue": { "status": "UP", "details": { "size": 0, "limit": 1000 } },
    "ping":      { "status": "UP" },
    "readinessState": { "status": "UP" }
  },
  "groups": ["liveness", "readiness"],
  "status": "UP"
}
```
- 하나라도 DOWN 이면 전체가 DOWN, HTTP 상태도 **503** → 로드밸런서가 이 서버로 손님을 안 보내요
- 기본 프로필은 `show-details` 를 안 켜서 `{"status":"UP"}` 만 보여요 (DB 이름 같은 정보 숨기기)

### 우리만의 헬스 체크
```java
@Component
public class NotificationQueueHealthIndicator implements HealthIndicator {

    static final int LIMIT = 1000;
    private final LibraryMetrics metrics;

    @Override
    public Health health() {
        int size = metrics.queueSize();
        Health.Builder builder = size > LIMIT ? Health.down() : Health.up();
        return builder.withDetail("size", size).withDetail("limit", LIMIT).build();
    }
}
```
- 클래스 이름 `NotificationQueue` + `HealthIndicator` → components 의 이름은 `notificationQueue`
- (스프링 부트 4 의 패키지: `org.springframework.boot.health.contributor`)

```bash
curl -X POST "localhost:8089/monitoring/queue?add=1500"
curl localhost:8089/actuator/health
# 전체 "status":"DOWN",  notificationQueue: {"details":{"size":1500,"limit":1000},"status":"DOWN"}
curl -X POST "localhost:8089/monitoring/queue?drain=true"      # 다시 UP
```

> ⚠️ 헬스 체크에 **외부 서비스** (결제 API 등)를 넣을 땐 신중하게. 상대가 잠깐 느리면 내 서버들이 **전부 DOWN** 이 돼서 로드밸런서가 모두 빼 버릴 수 있어요. "내 서버가 손님을 받을 수 있나" 만 판단해요.

---

## 3. liveness vs readiness

| | liveness (살아 있나) | readiness (손님 받을 준비 됐나) |
|---|---|---|
| 주소 | `/actuator/health/liveness` | `/actuator/health/readiness` |
| 실패하면 | 쿠버네티스가 **재시작** | 쿠버네티스가 **손님을 잠시 안 보냄** |
| 예 | 데드락으로 멈춤 | 시작 중, 캐시 데우는 중, 종료 중 |

[쿠버네티스 과정](../도커와쿠버네티스/00-커리큘럼.md)의 Deployment 가 이 두 주소를 `livenessProbe`, `readinessProbe` 로 써요.
> 💡 liveness 에 DB 검사를 넣으면, DB 가 잠깐 끊겼을 때 앱이 **전부 재시작** 해서 더 큰 장애가 돼요. liveness 는 "앱 자체" 만.

---

## 4. info

```properties
management.info.env.enabled=true
management.info.java.enabled=true
info.app.name=library-api
info.app.description=library monitoring practice server
```
```bash
curl localhost:8089/actuator/info
# {"app":{"name":"library-api","description":"library monitoring practice server"},
#  "java":{"jvm":{"name":"OpenJDK 64-Bit Server VM","vendor":"Homebrew","version":"21.0.13.0.3"}, ...}}
```
빌드 정보(`springBoot { buildInfo() }`)나 Git 커밋(`gradle-git-properties` 플러그인)을 넣으면 "지금 운영에 어느 버전이 떠 있지?" 에 바로 답해요.

> 💡 이 과정을 만들 때 처음엔 `info.app.description` 에 한글을 넣었다가 `ëª¨ëí°...` 처럼 깨졌어요. **`.properties` 파일은 기본으로 ISO-8859-1** 로 읽혀서 한글 **값** 이 깨질 수 있어요 (주석은 괜찮아요). 한글 값은 `application.yml` 에 쓰거나 `\uXXXX` 로 적어요.

---

## 5. 🔒 Actuator 지키기

`env`, `heapdump`, `loggers` 는 **공격자에게 보물상자** 예요 (설정값·비밀번호 흔적·메모리 내용·로그 레벨 조작).

| 방법 | 설정 |
|---|---|
| 필요한 것만 노출 | `exposure.include=health,info,prometheus` (`*` 금지) |
| 관리 포트 분리 | `management.server.port=9091` → 이 포트는 외부(로드밸런서)에 안 열기 |
| 시큐리티로 잠그기 | `/actuator/**` 는 ADMIN 만, health 만 permitAll ([시큐리티 과정](../스프링시큐리티/00-커리큘럼.md)) |
| 상세 숨기기 | `show-details=when-authorized` |

이 저장소는 `monitoring` 프로필이 **연습용** 이라 여러 개를 열어 뒀어요. 운영이라면 관리 포트를 분리하고 Prometheus 만 그 포트로 들어오게 해요.

---

## ✏️ 연습문제

**1.** 로드밸런서 헬스 체크가 `/actuator/health` 를 부르는데, 디스크가 거의 차서 `diskSpace` 가 DOWN 이 됐어요. 무슨 일이 일어날까요?

<details>
<summary>정답 보기</summary>

전체 상태가 DOWN 이 되고 HTTP 503 을 돌려줘서, 로드밸런서가 그 서버로 요청을 보내지 않아요. (다른 서버가 손님을 받아요) 그 사이 디스크(로그 롤링 등)를 정리해야 해요.
</details>

**2.** "Redis 가 죽으면 캐시 없이 DB 로 동작" 하게 만든 앱이에요. Redis 헬스 체크를 readiness 에 넣어야 할까요?

<details>
<summary>정답 보기</summary>

넣지 않는 게 좋아요. Redis 없이도 손님을 받을 수 있으니까요. 넣으면 Redis 장애 때 모든 서버가 "준비 안 됨" 이 돼서 서비스 전체가 멈춰요. Redis 상태는 지표·알림으로 따로 봐요.
</details>

**3.** 운영 서버에서 `management.endpoints.web.exposure.include=*` 가 위험한 이유 두 가지는?

<details>
<summary>정답 보기</summary>

① `env`·`configprops` 로 설정값(DB 주소 등)이 드러나고 `heapdump` 로 메모리 속 비밀번호·토큰까지 빼낼 수 있어요. ② `loggers` 로 로그 레벨을 바꿔 민감한 DEBUG 로그를 켜거나 디스크를 채울 수 있어요.
</details>

---

## ✅ 정리
- Actuator = `/actuator/**` 운영 창구. 기본은 health 만, 필요한 것만 열기
- `HealthIndicator` 로 우리만의 검사 — DOWN 이면 503 → 로드밸런서가 빼 줌
- liveness(재시작) vs readiness(손님 잠시 끊기) — liveness 엔 외부 의존 넣지 않기
- 지키기: 노출 최소화, 관리 포트 분리, 시큐리티, show-details 숨기기

---

👈 [04. 구조화 로그](04-구조화로그.md) · 👉 다음: [06. Micrometer 지표](06-Micrometer지표.md)
