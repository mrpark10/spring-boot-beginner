# 06. ⭐ docker compose — 여러 컨테이너를 파일 하나로

## 🎯 이 장을 마치면
- `docker-compose.yml` 을 한 줄씩 읽고 써요
- `up`, `down`, `logs`, `ps`, `exec` 로 MySQL + 스프링 앱을 한 번에 다뤄요
- `healthcheck` + `depends_on` 으로 **켜지는 순서** 를 지켜요
- 환경변수와 `.env` 로 비밀을 파일 밖에 둬요

💻 파일: 루트 `docker-compose.yml`, `.env.example`

---

## 1. 왜 compose?

5장까지 하면 MySQL + 앱을 띄우는 데 명령이 이만큼 필요해요.
```bash
docker network create library-net
docker volume create db-data
docker run -d --name db --network library-net -v db-data:/var/lib/mysql -e MYSQL_DATABASE=library -e ... mysql:8.4
docker build -t library-api .
docker run -d --name app --network library-net -p 8080:8080 -e SPRING_PROFILES_ACTIVE=prod -e DB_URL=... library-api
```
**compose** = 이걸 YAML 파일 하나에 적어 두고 `docker compose up` 한 줄로.

---

## 2. 파일 한 줄씩

```yaml
services:
  db:                                   # 서비스 이름 = 네트워크 안 주소 (db:3306)
    image: mysql:8.4
    environment:
      MYSQL_DATABASE: library
      MYSQL_USER: ${DB_USERNAME}        # ← .env 파일의 값으로 바뀜
      MYSQL_PASSWORD: ${DB_PASSWORD}
      MYSQL_ROOT_PASSWORD: ${DB_ROOT_PASSWORD}
      TZ: Asia/Seoul
    command: ["--character-set-server=utf8mb4", "--collation-server=utf8mb4_0900_ai_ci"]
    ports:
      - "3306:3306"                     # DBeaver 등으로 보려고 (운영에선 빼기 — 5장)
    volumes:
      - db-data:/var/lib/mysql          # 데이터 남기기
    healthcheck:                        # "MySQL 준비됐어?" 5초마다 확인
      test: ["CMD", "mysqladmin", "ping", "-h", "localhost"]
      interval: 5s
      retries: 20

  app:
    build: .                            # 이 폴더의 Dockerfile 로 이미지 만들기
    depends_on:
      db:
        condition: service_healthy      # ⭐ db 가 healthy 가 된 다음에 시작
    environment:
      SPRING_PROFILES_ACTIVE: prod
      DB_URL: jdbc:mysql://db:3306/library?serverTimezone=Asia/Seoul&characterEncoding=UTF-8
      DB_USERNAME: ${DB_USERNAME}
      DB_PASSWORD: ${DB_PASSWORD}
      JWT_SECRET: ${JWT_SECRET}
    ports:
      - "8080:8080"
    healthcheck:                        # 앱도 살아 있나 확인 (curl 은 temurin 이미지에 들어 있어요)
      test: ["CMD", "curl", "-fs", "http://localhost:8080/actuator/health"]
      interval: 10s
      timeout: 3s
      start_period: 40s                 # 켜지는 동안 40초는 실패해도 봐줌
      retries: 3

volumes:
  db-data:                              # 네임드 볼륨 선언
```
| 키 | 뜻 | 5장의 docker run 옵션 |
|---|---|---|
| `image` / `build` | 받을 이미지 / 직접 빌드 | 이미지 이름 / `docker build` |
| `environment` | 환경변수 | `-e` |
| `ports` | 포트 연결 | `-p` |
| `volumes` | 볼륨 | `-v` |
| `depends_on` | 켜는 순서 | — |
| (자동) | 네트워크 하나 만들어서 모두 연결 | `--network` |

### 앱은 어떻게 설정을 받아요?
`SPRING_PROFILES_ACTIVE: prod` → `application-prod.properties` 가 켜지고, 그 안의 `${DB_URL}`, `${DB_PASSWORD}` 가 이 환경변수로 채워져요 (스프링 강의 12강). **이미지는 하나, 설정은 환경변수로** — 같은 이미지를 개발·운영에서 그대로 써요.

---

## 3. 실행하기

```bash
cp .env.example .env          # 비밀번호 파일 만들기 (.env 는 .gitignore 에 있어서 Git 에 안 올라가요)
docker compose up -d --build  # 빌드 + 뒤에서 실행
```
```
 Container spring-demo-db-1  Healthy
 Container spring-demo-app-1 Started
```
```bash
docker compose ps
```
```
NAME                STATUS                    PORTS
spring-demo-app-1   Up 4 seconds              0.0.0.0:8080->8080/tcp
spring-demo-db-1    Up 10 seconds (healthy)   0.0.0.0:3306->3306/tcp, 33060/tcp
```
```bash
curl localhost:8080/actuator/health     # {"groups":["liveness","readiness"],"status":"UP"}
curl localhost:8080/lesson8/books       # [{"id":1,"title":"자바의 정석",...}]  ← MySQL 에서 꺼낸 책
```

### 무슨 일이 일어났나 — 로그
```bash
docker compose logs app | grep -E "Flyway|Started"
```
```
FlywayExecutor : Database: jdbc:mysql://db:3306/library?... (MySQL 8.4)
DbMigrate      : Successfully applied 3 migrations to schema `library`, now at version v3
DemoApplication: Started DemoApplication in 3.03 seconds
```
→ Flyway 가 V1(도서관), V2(샘플 책), V3(시큐리티 계정) 테이블을 **진짜 MySQL** 에 만들었어요.

### DB 안 들여다보기
```bash
docker compose exec db mysql -ulibrary -p library -e "SHOW TABLES;"
```
```
books  flyway_schema_history  loans  members  memos  users
```

> 💡 prod 프로필이라 시큐리티 연습 계정(user@/admin@example.com)은 **안 만들어져요** (`@Profile("!prod")` — [시큐리티 0장](../스프링시큐리티/00-커리큘럼.md)). `/security/auth/signup` 으로 가입해서 써요.

### 끄기
```bash
docker compose stop       # 끄기만 (다시 start)
docker compose down       # 컨테이너·네트워크 지우기 (볼륨=데이터는 남음)
docker compose down -v    # ⚠️ 볼륨까지 = DB 데이터 삭제
```

---

## 4. ⭐ depends_on + healthcheck — 순서 지키기

```
depends_on: [db]                       → db 컨테이너가 "켜지기만" 하면 app 시작
                                         MySQL 은 켜진 뒤 준비에 10초+ 걸려서 → app 이 DB 연결 실패 💥
depends_on: db: condition: service_healthy → healthcheck 가 성공할 때까지 기다렸다가 app 시작 ✅
```
쿠버네티스에서는 이걸 **initContainer** 와 **readinessProbe** 로 해요 (14·15장).

---

## 5. 자주 쓰는 명령

| 명령 | 뜻 |
|---|---|
| `docker compose up -d` | 뒤에서 전부 실행 |
| `docker compose up -d --build` | 이미지 다시 빌드하고 실행 (코드 바꾼 뒤) |
| `docker compose ps` | 상태 |
| `docker compose logs -f app` | app 로그 실시간 |
| `docker compose exec db sh` | db 컨테이너 안으로 |
| `docker compose restart app` | app 만 재시작 |
| `docker compose down [-v]` | 정리 [볼륨까지] |
| `docker compose config` | `.env` 를 채운 최종 설정 미리 보기 |
| `docker compose -f 파일 up` | 다른 파일 쓰기 (과제 2번: `homework/infra/compose.yaml`) |

> 💡 compose 는 **서버 한 대** 용이에요. 여러 서버, 자동 복구, 무중단 배포가 필요해지면 → 2부 쿠버네티스.

---

## ⚠️ 자주 하는 실수

| 증상 | 원인 |
|---|---|
| `variable is not set. Defaulting to a blank string` | `.env` 가 없음 → `cp .env.example .env` |
| app 이 `Communications link failure` 로 죽음 | db 준비 전에 시작 → `condition: service_healthy` |
| 코드를 고쳤는데 반영 안 됨 | 이미지를 다시 안 만듦 → `up --build` |
| 데이터가 다 사라짐 | `down -v` |
| `port is already allocated` (8080) | 내 컴퓨터에서 이미 8080 사용 → `"8089:8080"` 처럼 왼쪽만 바꾸기 |
| YAML 에러 | 들여쓰기는 **스페이스 2칸**, 탭 금지 |

---

## ✏️ 연습문제

**1.** compose 에 Redis 를 추가하세요. (이미지 `redis:7-alpine`, 데이터 `/data` 를 `redis-data` 볼륨에)

<details>
<summary>정답 보기</summary>

```yaml
services:
  # ... db, app ...
  redis:
    image: redis:7-alpine
    volumes:
      - redis-data:/data
volumes:
  db-data:
  redis-data:
```
앱에서는 `redis:6379` 로 접속해요.
</details>

**2.** 내 컴퓨터에서 8080 을 이미 쓰고 있어요. 앱을 8089 로 열려면 어디를 바꿀까요?

<details>
<summary>정답 보기</summary>

`ports: - "8089:8080"`. 왼쪽(내 컴퓨터)만 바꾸고, 오른쪽(컨테이너 안 스프링 포트)은 그대로.
</details>

**3.** `depends_on: [db]` 만 쓰면 어떤 문제가 생길 수 있을까요?

<details>
<summary>정답 보기</summary>

db 컨테이너가 "시작" 만 하면 app 이 켜져요. MySQL 이 아직 초기화 중이면 스프링이 DB 연결에 실패해서 죽어요. healthcheck + `condition: service_healthy` 로 해결.
</details>

**4.** `.env` 를 Git 에 올리면 안 되는 이유와, 대신 올리는 파일은?

<details>
<summary>정답 보기</summary>

진짜 비밀번호가 들어 있어서요 (공개 저장소면 전 세계에 공개). 대신 값 자리만 적은 `.env.example` 을 올리고, 각자 복사해서 채워요.
</details>

---

## ✅ 정리
- compose = 여러 `docker run` 을 YAML 하나로. 네트워크는 자동, **서비스 이름 = 주소**
- `up -d --build` / `ps` / `logs -f` / `exec` / `down [-v]`
- 켜는 순서는 `healthcheck` + `depends_on.condition: service_healthy`
- 비밀은 `.env` (Git 제외), 설정은 환경변수 → 같은 이미지를 어디서나

---

👈 [05. 볼륨과 네트워크](05-볼륨과네트워크.md) · 👉 다음: [07. 레지스트리와 CI](07-레지스트리와CI.md)
