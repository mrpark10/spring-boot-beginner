# 09. Docker — "내 컴퓨터에선 되는데요?" 끝내기

## 🎯 이 장을 마치면
- **이미지 · 컨테이너** 를 설명해요
- 저장소의 **Dockerfile** 을 한 줄씩 읽어요 (멀티 스테이지 빌드)
- **docker compose** 로 MySQL + 스프링을 한 번에 띄워요
- EC2 에서 도커로 실행하는 방법과, 더 나아간 **ECR · ECS** 를 맛봐요

💻 실습 파일: `Dockerfile`, `.dockerignore`, `docker-compose.yml`, `.env.example`
> ⚠️ [Docker Desktop](https://www.docker.com/products/docker-desktop/) 설치가 필요해요. (이 저장소의 CI 는 도커 없이 테스트해요)

---

## 1. 도커가 해결하는 문제

6장에서는 서버에 **자바를 설치** 하고 jar 를 올렸죠. 그런데...
- 서버 자바 버전이 다르면? 😵 / 새 서버를 만들 때마다 설치를 반복? / MySQL 도 따로 설치?

도커 = **실행 환경(자바 + 앱 + 설정)을 통째로 상자에 담기**
```
📦 이미지 (설계도 + 재료가 든 밀키트)       ▶ docker run ▶   🍱 컨테이너 (실제로 만든 요리, 실행 중)
   eclipse-temurin:21-jre + app.jar                         같은 이미지로 여러 개 띄울 수 있어요
```
| 용어 | 뜻 | 비유 |
|---|---|---|
| **이미지** | 실행 환경 + 앱을 굳힌 것 (읽기 전용) | 밀키트 |
| **컨테이너** | 이미지를 실행한 것 | 조리된 요리 |
| **Dockerfile** | 이미지 만드는 설명서 | 레시피 |
| **레지스트리** | 이미지 저장소 (Docker Hub, AWS **ECR**) | 냉장 창고 |
| **볼륨** | 컨테이너가 지워져도 남는 저장 공간 | 외장 하드 |
> 💡 가상 머신(EC2)은 OS 전체를 흉내 내서 무겁고, 컨테이너는 OS 를 공유해서 **가볍고 몇 초 만에** 떠요.

---

## 2. 📄 Dockerfile 한 줄씩 — 멀티 스테이지 빌드

```dockerfile
# ----- 1단계: 빌드 (JDK 가 있는 큰 상자에서 jar 만들기) -----
FROM eclipse-temurin:21-jdk AS build
WORKDIR /app
COPY gradlew settings.gradle build.gradle ./
COPY gradle gradle
RUN ./gradlew dependencies --no-daemon -q > /dev/null || true
COPY src src
RUN ./gradlew bootJar --no-daemon -x test

# ----- 2단계: 실행 (JRE 만 있는 작은 상자에 jar 만 옮기기) -----
FROM eclipse-temurin:21-jre
WORKDIR /app
RUN useradd --system --create-home spring
USER spring
COPY --from=build /app/build/libs/*-SNAPSHOT.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-XX:MaxRAMPercentage=75", "-jar", "app.jar"]
```
| 줄 | 뜻 |
|---|---|
| `FROM ... AS build` | 자바 21 **JDK**(컴파일러 포함) 이미지에서 시작, 이 단계 이름은 build |
| `WORKDIR /app` | 상자 안의 작업 폴더 |
| `COPY` build.gradle 먼저 → `dependencies` | ⭐ **캐시** — 코드만 바뀌면 라이브러리 다운로드 단계는 재사용 → 빌드가 빨라요 |
| `COPY src` → `bootJar` | 코드 복사하고 jar 만들기 |
| 두 번째 `FROM ...jre` | **새 상자** — 실행에 필요한 JRE 만 (JDK·Gradle·소스는 버림) → 이미지가 작아요 |
| `useradd` + `USER spring` | root 가 아닌 사용자로 실행 (보안) |
| `COPY --from=build` | 1단계 상자에서 **jar 만** 꺼내 오기 |
| `EXPOSE 8080` | "이 컨테이너는 8080 을 써요" (문서 역할) |
| `-XX:MaxRAMPercentage=75` | 컨테이너 메모리의 75% 까지만 자바 힙으로 |

`.dockerignore` — 상자에 넣지 않을 것: `.git`, `build`, `.env`, `*.pem`, `uploads` ... (빨라지고 비밀이 안 새요)

### 직접 빌드·실행
```bash
docker build -t library-api .                  # 이미지 만들기 (처음엔 몇 분)
docker images                                  # library-api 확인
docker run --rm -p 8080:8080 library-api       # 기본 프로필(H2)로 실행
curl localhost:8080/actuator/health
```
| 옵션 | 뜻 |
|---|---|
| `-p 8080:8080` | **내 컴퓨터 8080 → 컨테이너 8080** 연결 (8080 이 사용 중이면 `-p 8089:8080`) |
| `--rm` | 끄면 컨테이너 자동 삭제 |
| `-e DB_URL=...` | 환경변수 넣기 |
| `-d` | 뒤에서 실행 (터미널 안 붙잡음) |

---

## 3. ⭐ docker compose — 여러 컨테이너를 한 번에

`docker-compose.yml` 은 "MySQL 하나 + 앱 하나, 이렇게 연결해서 띄워" 라는 설명서예요.
```yaml
services:
  db:
    image: mysql:8.4
    environment: { MYSQL_DATABASE: library, MYSQL_USER: ${DB_USERNAME}, ... }
    volumes: [db-data:/var/lib/mysql]
    healthcheck: { test: ["CMD", "mysqladmin", "ping", "-h", "localhost"] ... }
  app:
    build: .                                  # 위의 Dockerfile 로
    depends_on:
      db: { condition: service_healthy }      # DB 가 준비된 다음에
    environment:
      SPRING_PROFILES_ACTIVE: prod
      DB_URL: jdbc:mysql://db:3306/library?serverTimezone=Asia/Seoul&characterEncoding=UTF-8
      #                    ^^ 서비스 이름이 곧 주소!
    ports: ["8080:8080"]
volumes:
  db-data:
```
```bash
cp .env.example .env            # 비밀번호 바꾸기
docker compose up --build       # 둘 다 빌드·실행 (로그가 섞여서 보여요)
# 다른 터미널
curl localhost:8080/lesson8/books
docker compose logs -f app      # 앱 로그만
docker compose down             # 끄기 (데이터는 볼륨에 남음)
docker compose down -v          # 데이터까지 삭제
```
> 💡 컨테이너끼리는 **서비스 이름(`db`)** 으로 서로 찾아요. `localhost` 는 "컨테이너 자기 자신" 이라서 `jdbc:mysql://localhost` 로 쓰면 못 찾아요!

---

## 4. EC2 에서 도커로 실행하기 (6장 방식의 대안)

```bash
# EC2 (Amazon Linux 2023)
sudo dnf install -y docker
sudo systemctl enable --now docker
sudo usermod -aG docker ec2-user     # sudo 없이 docker (다시 로그인)

# 이미지 전달 방법 ①: 서버에서 직접 빌드 (메모리 1GB 에선 힘들어요 — 스왑 필수)
# 방법 ②: 내 컴퓨터에서 빌드 → 레지스트리(ECR)에 push → 서버에서 pull ⭐
docker run -d --name library --restart always -p 8080:8080 --env-file ~/app/app.env library-api
```
`--restart always` 가 systemd 의 `Restart=always` 역할을 해요.

### ⚠️ Mac(M 칩)에서 빌드한 이미지가 EC2 에서 안 돌아요?
M1~M4 Mac 은 ARM, `t3` EC2 는 x86 이에요. 빌드할 때 플랫폼을 지정해요.
```bash
docker build --platform linux/amd64 -t library-api .
```
(또는 EC2 를 ARM `t4g` 로 만들면 그대로 돼요)

---

## 5. 🔍 맛보기 — ECR 과 ECS

| 서비스 | 하는 일 |
|---|---|
| **ECR** (Elastic Container Registry) | AWS 의 이미지 창고. `docker push` 해 두면 EC2·ECS 가 가져가요 |
| **ECS** (Elastic Container Service) | "이 이미지로 컨테이너 2개 항상 띄워 줘" — 죽으면 다시, 배포는 하나씩 교체(무중단) |
| **Fargate** | ECS 의 서버 없는 모드 — EC2 관리 없이 컨테이너만 |
| App Runner / Elastic Beanstalk | 더 간단한 "올리기만 하면 되는" 서비스 |
```
내 코드 → docker build → ECR (push) → ECS/Fargate 가 실행 + 로드밸런서 → https
```
EC2 + systemd 를 해 본 다음에 이걸 보면 "아, 이 부분을 대신해 주는구나" 가 보여요. 다음 단계 공부거리로!

---

## 😱 자주 하는 실수 & 에러
| 증상 | 원인 | 해결 |
|---|---|---|
| `Cannot connect to the Docker daemon` | Docker Desktop 안 켬 / 서버에서 docker 서비스 꺼짐 | 켜기 / `systemctl start docker` |
| `port is already allocated` | 그 포트를 이미 누가 씀 | `-p 8089:8080` |
| 앱이 DB 를 못 찾음 (`Communications link failure`) | URL 에 `localhost` | 서비스 이름 `db` |
| 앱이 DB 보다 먼저 켜져서 실패 | 준비 순서 | `depends_on` + `healthcheck` (이미 설정) |
| `exec format error` | ARM ↔ x86 이미지 불일치 | `--platform linux/amd64` |
| 이미지가 1GB 넘음 | JDK·소스까지 포함 | 멀티 스테이지 + JRE |
| `.env` 가 이미지에 들어감 😱 | `.dockerignore` 누락 | 추가 (이미 있어요) |

---

## ✏️ 연습문제

**1.** 같은 이미지로 컨테이너를 두 개 띄워 8081, 8082 로 접속해 보세요.

<details>
<summary>정답 보기</summary>

```bash
docker run -d --name app1 -p 8081:8080 library-api
docker run -d --name app2 -p 8082:8080 library-api
curl localhost:8081/actuator/health; curl localhost:8082/actuator/health
docker rm -f app1 app2
```
각 컨테이너는 **따로** H2 메모리 DB 를 가져요 — 한쪽에 만든 책이 다른 쪽엔 없어요. 그래서 여러 대를 띄울 땐 공용 DB(RDS)가 필요해요.
</details>

**2.** `docker compose down` 후 다시 `up` 하면 만들었던 책이 남아 있을까요? `down -v` 후에는?

<details>
<summary>정답 보기</summary>

`down` → 남아 있어요 (MySQL 데이터가 볼륨 `db-data` 에). `down -v` → 볼륨까지 지워서 사라지고, 다시 켜면 Flyway 가 V1·V2 부터 새로 만들어요.
</details>

---

## ✅ 정리
- 이미지 = 실행 환경 통째 밀키트, 컨테이너 = 실행 중인 것
- Dockerfile **멀티 스테이지**: JDK 로 빌드 → JRE 에 jar 만 → 작고 안전 (non-root)
- `docker compose up --build` = MySQL + 앱. 컨테이너끼리는 **서비스 이름** 으로
- Mac(ARM) → EC2(x86) 는 `--platform linux/amd64`
- 다음 단계: ECR(이미지 창고) + ECS/Fargate(컨테이너 운영)


> 🐳 **더 깊게**: 이미지 레이어·캐시·볼륨·네트워크, 그리고 쿠버네티스(kind)까지 → [도커와 쿠버네티스 과정](../도커와쿠버네티스/00-커리큘럼.md)

---

👈 이전: [08. Nginx · 도메인 · HTTPS](08-Nginx도메인HTTPS.md) · 👉 다음: [10. GitHub Actions CI/CD](10-GitHubActions.md)
