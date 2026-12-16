# 14. MySQL 실전 — 진짜 DB 설치하고 운영하기

## 🎯 이 장을 마치면
- 내 Mac 에 **MySQL** 을 설치해요 (Docker 또는 Homebrew)
- **DB · 계정 · 권한** 을 만들고 스프링을 MySQL 에 연결해요
- 한글이 깨지지 않게 **utf8mb4**, 시간이 어긋나지 않게 **시간대** 를 맞춰요
- **백업 · 복구**, **느린 쿼리 찾기**, **Flyway 운영 규칙** 을 알아요

💻 실습 파일: 저장소 루트의 `docker-compose.yml`, `.env.example`, `src/main/resources/application-prod.properties`

> 💡 지금까지는 놀이터(H2)였어요. 이 장부터는 **진짜 MySQL** — AWS RDS(배포 7장)도 MySQL 이라 여기서 익힌 게 그대로 쓰여요.

---

## 1. 설치 — 둘 중 하나

### 방법 A. Docker (추천 ⭐ — 깔끔하게 지우기 쉬워요)
1. [Docker Desktop](https://www.docker.com/products/docker-desktop/) 설치 후 실행
2. 저장소 폴더에서
```bash
cp .env.example .env          # 비밀번호 바꾸기 (이 파일은 Git 에 안 올라가요)
docker compose up -d db       # MySQL 만 먼저 켜기
docker compose ps             # db 가 healthy 인지 확인
docker compose exec db mysql -u library -p library    # 접속 (.env 의 DB_PASSWORD 입력)
```
`docker-compose.yml` 의 db 부분:
```yaml
db:
  image: mysql:8.4
  environment:
    MYSQL_DATABASE: library            # DB 자동 생성
    MYSQL_USER: ${DB_USERNAME}         # 계정 자동 생성 (.env 에서)
    MYSQL_PASSWORD: ${DB_PASSWORD}
    MYSQL_ROOT_PASSWORD: ${DB_ROOT_PASSWORD}
    TZ: Asia/Seoul
  command: ["--character-set-server=utf8mb4", "--collation-server=utf8mb4_0900_ai_ci"]
  ports: ["3306:3306"]
  volumes: [db-data:/var/lib/mysql]    # 컨테이너를 지워도 데이터는 남게
```

### 방법 B. Homebrew
```bash
brew install mysql@8.4
brew services start mysql@8.4
echo 'export PATH="/opt/homebrew/opt/mysql@8.4/bin:$PATH"' >> ~/.zshrc && source ~/.zshrc
mysql_secure_installation          # root 비밀번호 설정, 익명 계정 삭제 등 (질문에 y)
mysql -u root -p
```

### 접속 도구 (GUI)
| 도구 | 특징 |
|---|---|
| **IntelliJ Database 탭** | 이미 쓰는 IDE 안에서 (Ultimate) |
| DBeaver | 무료, 대부분의 DB |
| MySQL Workbench | MySQL 공식, ERD 그리기 |
| `mysql` 명령어 | 서버에서는 결국 이것 |

---

## 2. DB · 계정 · 권한 만들기 (Homebrew 로 설치했다면)

```sql
-- root 로 접속해서
CREATE DATABASE library CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;

CREATE USER 'library'@'localhost' IDENTIFIED BY '여기에-긴-비밀번호';
GRANT SELECT, INSERT, UPDATE, DELETE, CREATE, ALTER, INDEX, DROP, REFERENCES
    ON library.* TO 'library'@'localhost';

SHOW GRANTS FOR 'library'@'localhost';
```
| 부분 | 뜻 |
|---|---|
| `'library'@'localhost'` | 계정 이름 @ **어디서 접속하는지** (`'%'` = 어디서든 — 운영에선 조심!) |
| `GRANT ... ON library.*` | library DB 의 모든 표에만 |
| 앱 계정에 root ❌ | 앱이 해킹당해도 피해를 그 DB 로 한정 (최소 권한 원칙) |

> 💡 운영에선 계정을 나누기도 해요: 앱용(SELECT/INSERT/UPDATE/DELETE), 마이그레이션용(+CREATE/ALTER), 읽기 전용(분석용 SELECT).

---

## 3. ⭐ 스프링을 MySQL 에 연결하기

코드는 그대로, **환경변수** 만 바꿔서 prod 프로필로 켜요 ([스프링 12강](../강의/12-설정프로필로그.md)).
```bash
export DB_URL='jdbc:mysql://localhost:3306/library?serverTimezone=Asia/Seoul&characterEncoding=UTF-8'
export DB_USERNAME=library
export DB_PASSWORD='여기에-긴-비밀번호'
./gradlew bootRun --args='--spring.profiles.active=prod'
```
켜지면서 Flyway 가 V1, V2 를 MySQL 에 실행해요. 확인:
```sql
USE library;
SHOW TABLES;                                   -- books, loans, members, flyway_schema_history
SELECT version, description, success FROM flyway_schema_history;
```
| JDBC URL 옵션 | 뜻 |
|---|---|
| `serverTimezone=Asia/Seoul` | 자바 ↔ DB 사이 시간 변환 기준 |
| `characterEncoding=UTF-8` | 글자 주고받는 방식 |
| (필요할 때) `useSSL=true` | 운영(RDS)에서 암호화 연결 |

> 🐳 Docker 로 앱까지 한 번에: `docker compose up --build` → `http://localhost:8080/actuator/health` ([AWS 배포 9장](../AWS배포/09-Docker.md))

---

## 4. ⭐ 한글과 이모지 — utf8mb4

| 문자셋 | 한 글자 최대 | 이모지 😀 |
|---|---|---|
| `utf8` (= `utf8mb3`, 옛날 이름) | 3바이트 | ❌ 저장 안 됨 → `Incorrect string value` 에러 |
| **`utf8mb4`** ⭐ | 4바이트 | ✅ |

MySQL 8 은 기본이 utf8mb4 지만, **옛날 설정을 복사해 오면** utf8 이 섞여요. 확인:
```sql
SHOW VARIABLES LIKE 'character_set%';
SHOW CREATE TABLE books;     -- 맨 끝 DEFAULT CHARSET=utf8mb4 인지
```
**콜레이션(collation)** = 글자 비교·정렬 규칙. `utf8mb4_0900_ai_ci` 의 `ci` = **대소문자 구분 안 함** (`'ABC' = 'abc'` 가 참!). 이메일 UNIQUE 에는 오히려 좋아요.

---

## 5. 시간대 — 9시간 어긋나는 사고

서버(EC2)는 기본이 **UTC**, 한국은 **UTC+9**. 하나라도 어긋나면 "오늘 대출" 이 어제로 찍혀요.
| 맞출 곳 | 방법 |
|---|---|
| DB 서버 | `TZ=Asia/Seoul` (docker), RDS 는 파라미터 그룹 `time_zone` |
| JDBC | `serverTimezone=Asia/Seoul` |
| 앱 서버 | `sudo timedatectl set-timezone Asia/Seoul` (AWS `setup-ec2.sh`) |
> 💡 큰 서비스는 반대로 **전부 UTC 로 저장** 하고 화면에서만 한국 시간으로 바꿔요. 중요한 건 **한 가지로 통일** 하는 것!

---

## 6. 백업과 복구

```bash
# 백업: DB 를 SQL 파일로 (서비스를 멈추지 않고 일관된 시점으로)
mysqldump -u library -p --single-transaction --routines library > backup_$(date +%Y%m%d).sql

# 복구
mysql -u library -p library < backup_20261201.sql
```
| 규칙 | 이유 |
|---|---|
| 정기 백업 (매일) | 실수(WHERE 없는 DELETE), 해킹, 고장 |
| **복구 연습** | 백업 파일이 진짜 되는지 모르면 백업이 아니에요 |
| 다른 곳에 보관 | 서버가 통째로 날아가도 (S3 등) |
| 백업 파일도 비밀 | 개인정보가 다 들어 있어요 |
AWS RDS 는 **자동 백업 + 시점 복구(PITR)** 를 켜 두면 돼요 ([AWS 배포 7장](../AWS배포/07-RDS.md)).

---

## 7. 느린 쿼리 찾기 — slow query log

```sql
SET GLOBAL slow_query_log = 'ON';
SET GLOBAL long_query_time = 1;            -- 1초 넘는 쿼리를 기록
SHOW VARIABLES LIKE 'slow_query_log_file'; -- 기록 파일 위치
```
찾은 쿼리 → `EXPLAIN` ([10장](10-인덱스.md)) → 인덱스 / 쿼리 수정 → 다시 측정.
지금 실행 중인 쿼리 보기: `SHOW PROCESSLIST;` (오래 걸리는 게 있으면 `KILL 번호;`)

---

## 8. ⭐ Flyway 운영 규칙 (스프링 `db/migration`)

| 규칙 | 이유 |
|---|---|
| 이름: `V{번호}__{설명}.sql` (밑줄 **두 개**) | Flyway 가 순서·설명을 읽어요 |
| **실행된 파일은 절대 수정 ❌** | 체크섬이 달라져 서버가 안 켜져요 → 새 V 파일로 |
| 운영은 `ddl-auto=validate` (또는 none) | JPA 가 몰래 표를 바꾸지 않게 |
| 큰 표 ALTER 는 사람 적은 시간에 | 표 잠금 |
| 칸 삭제는 2단계로 | ① 코드에서 안 쓰게 배포 → ② 다음 배포에서 DROP COLUMN (되돌리기 쉬움) |
| 실패하면 `flyway_schema_history` 확인 | MySQL 의 DDL 은 롤백이 안 돼서 **반쯤 실행** 될 수 있어요 → 수동 정리 후 `flyway repair` |

---

## 9. 🔍 H2 놀이터 vs MySQL 차이 (알고 넘어가기)

| | H2 (놀이터·스프링 로컬) | MySQL |
|---|---|---|
| `DATEDIFF` | `DATEDIFF('DAY', 시작, 끝)` (놀이터가 자동 변환) | `DATEDIFF(끝, 시작)` |
| 페이징 SQL | `offset ? rows fetch first ? rows only` | `limit ?, ?` |
| `LENGTH('한글')` | 글자 수 | 바이트 수 |
| 대소문자 비교 | 구분함 | 콜레이션 `_ci` 면 구분 안 함 |
| 격리 수준 기본 | READ COMMITTED | REPEATABLE READ |
| 데이터 | 메모리 (껐다 켜면 초기화) | 디스크에 계속 |
> 💡 그래서 **최종 확인은 MySQL 로** 해요. 실무에서는 테스트도 진짜 MySQL 을 Docker 로 띄워서 돌려요 (Testcontainers).

---

## 😱 자주 하는 실수 & 에러

| 에러 / 증상 | 원인 | 해결 |
|---|---|---|
| `Communications link failure` | MySQL 이 안 켜짐 / 주소·포트 틀림 | `docker compose ps`, `brew services list`, URL 확인 |
| `Access denied for user 'library'@'...'` | 비밀번호 틀림 / 접속 위치(@) 권한 없음 | 비밀번호, `CREATE USER ...@'%'` 또는 해당 IP |
| `Public Key Retrieval is not allowed` | MySQL 8 인증 방식 + SSL 없음 | 로컬 개발에서만 URL 에 `allowPublicKeyRetrieval=true` |
| `Incorrect string value: '\xF0\x9F...'` | utf8(3바이트)에 이모지 | utf8mb4 |
| 시간이 9시간 차이 | 시간대 불일치 | 5절 |
| `Unknown database 'library'` | DB 를 안 만듦 | `CREATE DATABASE` |
| 3306 포트 사용 중 | 다른 MySQL 이 켜져 있음 | 끄거나 `"3307:3306"` 으로 |

---

## ✏️ 연습문제

**1.** 읽기만 할 수 있는 분석용 계정 `analyst` 를 만들어 보세요 (로컬에서만 접속).

<details>
<summary>정답 보기</summary>

```sql
CREATE USER 'analyst'@'localhost' IDENTIFIED BY '긴-비밀번호';
GRANT SELECT ON library.* TO 'analyst'@'localhost';
```
이 계정으로 `DELETE` 를 하면 `DELETE command denied` 가 나와요.
</details>

**2.** 스프링을 MySQL 에 연결해서 `POST /lesson8/books` 로 책을 만들고, 서버를 껐다 켠 뒤에도 남아 있는지 확인해 보세요. H2 때와 무엇이 다른가요?

<details>
<summary>정답 보기</summary>

MySQL 은 디스크에 저장해서 **남아 있어요.** H2 메모리 모드는 껐다 켜면 V2 연습 데이터로 초기화됐죠. 그리고 두 번째로 켤 때 Flyway 는 V1·V2 를 **다시 실행하지 않아요** (`flyway_schema_history` 에 기록돼 있어서).
</details>

**3.** 매일 새벽 3시에 백업하는 crontab 한 줄을 써 보세요. (비밀번호는 `~/.my.cnf` 에 있다고 가정)

<details>
<summary>정답 보기</summary>

```
0 3 * * * mysqldump --single-transaction library > /home/ec2-user/backup/library_$(date +\%Y\%m\%d).sql
```
crontab 에서는 `%` 를 `\%` 로 써야 해요. 오래된 백업을 지우는 줄, 다른 곳(S3)에 올리는 줄도 같이 두면 좋아요. AWS RDS 라면 자동 백업을 켜는 게 더 쉬워요.
</details>

---

## ✅ 정리
- 설치: **Docker** (`docker compose up -d db`) 또는 Homebrew `mysql@8.4`
- 앱 계정은 그 DB 에만, 필요한 권한만 (root ❌)
- 스프링은 **코드 그대로 + 환경변수(DB_URL 등) + prod 프로필**
- 문자셋 **utf8mb4**, 시간대 한 가지로 통일
- 백업은 `mysqldump --single-transaction` + **복구 연습**
- 느린 쿼리: slow query log → EXPLAIN → 인덱스
- Flyway: 실행된 V 파일 수정 금지, 새 파일로

---

👈 이전: [13. JPA와 SQL](13-JPA와SQL.md) · 👉 다음: [97. 한 장 요약](97-한장요약.md) · 🧩 [99. 종합 실습](99-종합실습.md)
