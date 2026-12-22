# 05. Testcontainers 로 MySQL — H2 에선 되는데 운영에선 안 될 때

## 🎯 이 장을 마치면
- H2 와 MySQL 이 **실제로 다르게 동작하는 예** 를 직접 확인해요
- `MySQLContainer` + `@ServiceConnection` 으로 테스트 때 진짜 MySQL 을 띄워요
- H2 와 Testcontainers 를 언제 섞어 쓸지 정해요

💻 코드: `MySqlContainerTest.java`, `H2CaseSensitivityTest.java`

---

## 1. H2 의 "MySQL 흉내" 는 흉내일 뿐

이 프로젝트는 H2 를 `MODE=MySQL` 로 쓰고 있어요 (8강). 대부분 비슷하지만 **똑같지 않아요.**

### 실제로 확인한 차이 — 대소문자
같은 SQL, 같은 데이터:
```sql
INSERT ... title = 'Clean Code'
SELECT COUNT(*) FROM books WHERE title = 'clean code';
```
| DB | 결과 | 이유 |
|---|---|---|
| **H2** (이 프로젝트 설정) | **0** | 대소문자를 구별 |
| **MySQL 8.4** | **1** | 기본 정렬 규칙 `utf8mb4_0900_ai_ci` 의 `ci` = case-insensitive (대소문자 무시) |

```java
// H2CaseSensitivityTest
assertThat(count).as("H2: 'clean code' != 'Clean Code'").isZero();
// MySqlContainerTest
assertThat(count).as("utf8mb4_0900_ai_ci: 'clean code' = 'Clean Code'").isEqualTo(1);
```
→ "이메일 중복 검사가 H2 테스트에선 통과했는데 운영에서 `Chulsoo@...` 와 `chulsoo@...` 를 같은 걸로 봐서 유니크 에러" 같은 일이 실제로 생겨요.

### 그 밖의 흔한 차이
| 항목 | H2 | MySQL |
|---|---|---|
| 일부 함수 | `DATEDIFF` 인자 순서 등 다름 ([데이터베이스 과정 놀이터가 번역해 줘요](../데이터베이스/00-커리큘럼.md)) | |
| 잠금·격리 수준 동작 | 다름 | InnoDB 의 갭 락 등 |
| 실행 계획 (EXPLAIN) | 완전히 다름 | 10장 |
| JSON 칸, 전문 검색 | 지원이 다르거나 없음 | |

---

## 2. Testcontainers MySQL

```groovy
testImplementation 'org.springframework.boot:spring-boot-testcontainers'
testImplementation 'org.testcontainers:testcontainers-junit-jupiter'
testImplementation 'org.testcontainers:testcontainers-mysql'
```
```java
@Testcontainers(disabledWithoutDocker = true)
@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)   // ⭐ H2 로 바꾸지 마!
class MySqlContainerTest {

    @Container
    @ServiceConnection                          // 컨테이너의 주소·계정을 DataSource 에 자동 연결
    static MySQLContainer mysql = new MySQLContainer("mysql:8.4");

    @Test
    void Flyway_마이그레이션이_MySQL_에서도_된다() {
        Integer version = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM flyway_schema_history WHERE success = 1", Integer.class);
        assertThat(version).isEqualTo(3);                 // V1, V2, V3 모두 성공
        assertThat(bookJpaRepository.count()).isEqualTo(5);
    }
}
```
| 줄 | 뜻 |
|---|---|
| `@AutoConfigureTestDatabase(replace = NONE)` | `@DataJpaTest` 는 기본으로 DB 를 H2 로 **바꿔치기** 해요. 그걸 막아요 |
| `static` 컨테이너 | 클래스 안 테스트들이 컨테이너 하나를 같이 써요 (매 테스트마다 띄우면 느려요) |
| `@ServiceConnection` | `spring.datasource.url/username/password` 를 컨테이너 값으로 자동 설정 |

```bash
./gradlew test --tests '*MySqlContainerTest*'
# 3 tests completed, 0 failed   (처음엔 mysql:8.4 이미지를 받느라 1분쯤)
```

> 💡 Flyway 가 MySQL 에서 V1~V3 를 실제로 돌려 보니 **마이그레이션 SQL 이 MySQL 문법에 맞는지** 까지 확인돼요. [AWS 7장](../AWS배포/07-RDS.md)에서 RDS 에 처음 배포할 때 깨지는 걸 미리 막아요.

---

## 3. 더 빠르게 — 컨테이너 재사용

컨테이너를 띄우는 데 수 초가 걸려요. 테스트 클래스가 많으면:
| 방법 | 설명 |
|---|---|
| 공통 부모 클래스에 `static` 컨테이너 | 여러 테스트 클래스가 하나를 공유 (싱글톤 컨테이너 패턴) |
| `@ImportTestcontainers` / 테스트 설정 Bean | 스프링 컨텍스트 캐시와 함께 재사용 |
| `testcontainers.reuse.enable=true` | 테스트가 끝나도 안 지우고 다음에 재사용 (로컬 개발용) |

### 개발할 때도 컨테이너로 — 스프링 부트 Testcontainers 개발 모드
```java
// src/test/java/.../TestDemoApplication.java
public static void main(String[] args) {
    SpringApplication.from(DemoApplication::main).with(MyContainersConfig.class).run(args);
}
```
`./gradlew bootTestRun` 으로 MySQL 컨테이너와 함께 앱이 켜져요. "로컬에 MySQL 설치" 가 필요 없어요.

---

## 4. H2 vs Testcontainers 어떻게 섞을까

| | H2 | Testcontainers |
|---|---|---|
| 속도 | 아주 빠름 | 컨테이너 시작 수 초 |
| 도커 필요 | ❌ | ⭕ |
| 운영과 같음 | △ | ⭕ |
| 추천 | 단순 CRUD·쿼리 메서드 많은 테스트 | 마이그레이션, DB 전용 기능, 잠금, 성능, 중요한 쿼리 |

이 저장소: 대부분 H2 (빠르게), DB 차이가 중요한 테스트만 MySQL 컨테이너. CI(GitHub Actions)에는 도커가 있어서 둘 다 돌아요.

---

## ⚠️ 자주 하는 실수

| 증상 | 원인 |
|---|---|
| 컨테이너를 띄웠는데 H2 로 테스트됨 | `@AutoConfigureTestDatabase(replace = NONE)` 빠짐 |
| 테스트가 skipped | 도커가 꺼져 있음 / colima 위치 ([Redis 11장](../Redis와캐싱/11-테스트와운영.md)의 build.gradle 설정) |
| 매 테스트가 느림 | 컨테이너가 `static` 이 아님 |
| `Communications link failure` | 컨테이너가 준비되기 전에 연결 — `@ServiceConnection` + `@Container` 면 기다려 줘요 |

---

## ✏️ 연습문제

**1.** 회원 이메일 `Chulsoo@Example.com` 이 있을 때 `existsByEmail("chulsoo@example.com")` 은 H2 와 MySQL 에서 각각 무엇일까요? 어떤 문제가 생길 수 있나요?

<details>
<summary>정답 보기</summary>

H2(이 설정) false, MySQL true. H2 테스트에서는 "가입 가능" 으로 통과했는데 운영 MySQL 에서는 중복으로 처리되거나 유니크 제약 에러가 나요. 이메일은 저장 전에 소문자로 맞추고, 중요한 검증은 MySQL 컨테이너로 테스트해요.
</details>

**2.** `@DataJpaTest` 에 MySQLContainer 를 붙였는데 테스트 로그에 `jdbc:h2:mem:` 이 보여요. 왜일까요?

<details>
<summary>정답 보기</summary>

`@DataJpaTest` 가 기본으로 DB 를 H2 로 바꿔치기해서예요. `@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)` 을 붙여요.
</details>

---

## ✅ 정리
- H2 MySQL 모드 ≠ MySQL (실측: 대소문자 비교 결과가 0 vs 1)
- `MySQLContainer` + `@ServiceConnection` + `replace = NONE` = 테스트 때 진짜 MySQL
- Flyway 마이그레이션도 MySQL 에서 검증
- 빠른 건 H2, 중요한 건 Testcontainers

---

👈 [04. 슬라이스 테스트](04-슬라이스테스트.md) · 👉 다음: [06. 외부 API 테스트](06-외부API테스트.md)
