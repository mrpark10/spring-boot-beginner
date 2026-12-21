# 04. ⭐ Dockerfile 작성 — 우리 스프링 앱을 이미지로

## 🎯 이 장을 마치면
- Dockerfile 명령어(`FROM`, `COPY`, `RUN`, `CMD`, `ENTRYPOINT` ...)를 써요
- HTML 한 장짜리 **첫 이미지** 를 만들어요
- 스프링 앱을 **멀티 스테이지** 로 빌드하고, 한 단계 빌드와 크기를 비교해요 (1.85GB vs 647MB)
- **빌드 캐시** 를 잘 쓰는 순서, `.dockerignore`, **non-root** 실행을 알아요

💻 파일: `docker/hello-web/Dockerfile`, 루트 `Dockerfile`, `docker/Dockerfile.single`, `.dockerignore`

---

## 1. 명령어 한눈에

| 명령 | 뜻 | 예 |
|---|---|---|
| `FROM` | 바탕 이미지 (맨 처음) | `FROM eclipse-temurin:21-jre` |
| `WORKDIR` | 이후 명령의 작업 폴더 (없으면 만들어요) | `WORKDIR /app` |
| `COPY` | 내 컴퓨터 → 이미지로 파일 복사 | `COPY src src` |
| `RUN` | 빌드할 때 명령 실행 (결과가 층으로 저장) | `RUN ./gradlew bootJar` |
| `ENV` | 환경변수 | `ENV TZ=Asia/Seoul` |
| `ARG` | 빌드할 때만 쓰는 변수 | `ARG VERSION=1.0` |
| `EXPOSE` | "이 포트를 써요" **설명** (실제로 열지는 않음) | `EXPOSE 8080` |
| `USER` | 이후 명령·실행을 이 사용자로 | `USER spring` |
| `ENTRYPOINT` | 컨테이너가 시작할 때 실행할 프로그램 | `ENTRYPOINT ["java", "-jar", "app.jar"]` |
| `CMD` | 기본 인자 (run 할 때 바꿀 수 있음) | `CMD ["--spring.profiles.active=prod"]` |
| `HEALTHCHECK` | 살아 있나 검사 | `HEALTHCHECK CMD curl -f http://localhost:8080/actuator/health` |

> 💡 **RUN vs CMD/ENTRYPOINT**: `RUN` 은 **이미지를 만들 때** 한 번, `ENTRYPOINT/CMD` 는 **컨테이너를 켤 때마다** 실행돼요.

> 💡 `["java", "-jar", "app.jar"]` 처럼 **대괄호(exec 형식)** 로 쓰세요. `java -jar app.jar` (shell 형식)로 쓰면 `sh` 가 PID 1 이 돼서 `docker stop` 신호가 자바에 안 전달되고, 10초 뒤 강제 종료돼요.

---

## 2. 첫 Dockerfile — HTML 한 장

`docker/hello-web/Dockerfile`
```dockerfile
FROM nginx:1.27-alpine                                  # 1) nginx 가 깔린 작은 리눅스
COPY index.html /usr/share/nginx/html/index.html        # 2) 내 HTML 넣기
EXPOSE 80                                               # 3) 80 포트를 쓴다고 설명
```
```bash
cd docker/hello-web
docker build -t hello-web:1.0 .              # . = 이 폴더(빌드 컨텍스트)를 재료로
docker run -d --rm -p 8095:80 --name hello hello-web:1.0
curl localhost:8095 | grep h1                #   <h1>안녕하세요! 🐳</h1>
docker stop hello
```
- `-t 이름:태그` = 만든 이미지에 이름표
- 마지막 `.` = **빌드 컨텍스트**: 이 폴더의 파일들을 도커 엔진에 보내서 `COPY` 재료로 써요
- 크기: 75.9MB (nginx alpine + HTML 한 장)

---

## 3. ⭐ 스프링 앱 — 멀티 스테이지 빌드

루트의 `Dockerfile`
```dockerfile
# ----- 1단계: 빌드 (JDK 가 있는 큰 상자에서 jar 만들기) -----
FROM eclipse-temurin:21-jdk AS build
WORKDIR /app
COPY gradlew settings.gradle build.gradle ./           # ① 의존성 목록부터
COPY gradle gradle
RUN ./gradlew dependencies --no-daemon -q > /dev/null || true   # ② 라이브러리 미리 받기 (캐시!)
COPY src src                                           # ③ 코드는 나중에
RUN ./gradlew bootJar --no-daemon -x test              # ④ jar 만들기

# ----- 2단계: 실행 (JRE 만 있는 작은 상자에 jar 만 옮기기) -----
FROM eclipse-temurin:21-jre
WORKDIR /app
RUN useradd --system --create-home spring              # ⑤ 일반 사용자 만들기
USER spring                                            #    root 로 실행하지 않기
COPY --from=build /app/build/libs/*-SNAPSHOT.jar app.jar   # ⑥ 1단계에서 jar 만 가져오기
EXPOSE 8080
ENTRYPOINT ["java", "-XX:MaxRAMPercentage=75", "-jar", "app.jar"]
```

```
[1단계: build]                         [2단계: 최종 이미지]
JDK (컴파일러 포함)                     JRE (실행만)
Gradle + 라이브러리 캐시     ──jar만──▶   app.jar
소스 코드                               (나머지는 버려짐)
```
- `AS build` = 1단계에 이름 붙이기 → `COPY --from=build` 로 꺼내 와요
- **최종 이미지에는 마지막 FROM 이후만** 남아요. JDK·소스·Gradle 캐시는 버려져요

### 빌드하고 실행
```bash
docker build -t library-api:1.0 .           # 처음엔 1분 정도 (라이브러리 내려받기)
docker run --rm -p 8096:8080 library-api:1.0
curl localhost:8096/actuator/health          # {"groups":["liveness","readiness"],"status":"UP"}
```
(기본 프로필은 H2 메모리 DB 라서 MySQL 없이도 켜져요. MySQL 과 함께는 6장 compose)

### 한 단계(single-stage)와 비교
`docker/Dockerfile.single`
```dockerfile
FROM eclipse-temurin:21-jdk
WORKDIR /app
COPY . .
RUN ./gradlew bootJar --no-daemon -x test
ENTRYPOINT ["java", "-jar", "build/libs/demo-0.0.1-SNAPSHOT.jar"]
```
```bash
docker build -f docker/Dockerfile.single -t library-api:single .
docker images library-api
```
```
REPOSITORY:TAG       SIZE
library-api:single   1.85GB     😱 JDK + 소스 + Gradle 캐시까지
library-api:1.0      647MB      😊 JRE + jar 만
```
**약 3분의 1.** 서버가 받는 시간도, 보안 점검할 것도 그만큼 줄어요.

---

## 4. ⭐ 빌드 캐시 — 순서가 속도를 정해요

도커는 층마다 "재료가 그대로면 **전에 만든 층을 재사용(CACHED)**" 해요. 한 층이 바뀌면 **그 아래 층은 전부 다시** 만들어요.

코드 한 줄만 바꾸고 다시 빌드하면:
```bash
docker build --progress=plain -t library-api:1.0 .
```
```
#8  [build 3/7] COPY gradlew settings.gradle build.gradle ./   CACHED   ← build.gradle 그대로
#10 [build 4/7] COPY gradle gradle                              CACHED
#11 [build 5/7] RUN ./gradlew dependencies ...                  CACHED   ← 라이브러리 다시 안 받음 👍
#12 [build 6/7] COPY src src                                             ← 코드가 바뀌어서 여기부터 다시
#13 [build 7/7] RUN ./gradlew bootJar ...
```

### 만약 순서가 이렇다면?
```dockerfile
COPY . .                       # ❌ 코드 한 글자만 바뀌어도 이 층이 바뀜
RUN ./gradlew bootJar          #    → 매번 라이브러리를 전부 다시 내려받아요 (수 분)
```

> 💡 규칙: **잘 안 바뀌는 것(의존성 목록)을 위에, 자주 바뀌는 것(소스 코드)을 아래에.** npm 이면 `package.json` 먼저, 파이썬이면 `requirements.txt` 먼저 — 똑같은 원리예요.

---

## 5. `.dockerignore` — 빌드 재료에서 빼기

```
.git
.gradle
.idea
build
uploads
logs
*.md
.env
*.pem
```
- 빌드 컨텍스트가 작아져서 **빨라지고**
- `.env`, 키 파일 같은 **비밀이 실수로 이미지에 들어가는 걸** 막고
- `build` 폴더(내 컴퓨터에서 만든 jar)가 섞이지 않아요

---

## 6. 보안: root 로 실행하지 않기 🔒

컨테이너 안의 기본 사용자는 **root** 예요. 앱에 구멍이 뚫려 해커가 들어오면 컨테이너 안에서 무엇이든 할 수 있고, 설정이 허술하면 호스트까지 위험해요.
```dockerfile
RUN useradd --system --create-home spring
USER spring
```
확인:
```bash
docker run --rm --entrypoint whoami library-api:1.0
# spring
```
> ⚠️ `docker run library-api:1.0 whoami` 처럼 쓰면 안 돼요! ENTRYPOINT 가 있으면 뒤의 글자는 **ENTRYPOINT 의 인자** 가 돼서 `java -jar app.jar whoami` — 그냥 스프링 서버가 켜져요. 다른 프로그램을 실행하려면 `--entrypoint` 로 바꿔야 해요.
```
```
쿠버네티스에서도 `securityContext.runAsNonRoot: true` 로 강제할 수 있어요 (17장).

### 자바 메모리 옵션
`-XX:MaxRAMPercentage=75` = **컨테이너 메모리 제한의 75%** 까지 힙으로 쓰기. 자바는 컨테이너 제한을 알아요:
```bash
docker run --rm -m 256m eclipse-temurin:21-jre java -XX:+PrintFlagsFinal -version | grep " MaxHeapSize"
#   size_t MaxHeapSize = 132120576     ← 256MB 제한이면 기본 힙 최대 약 126MB
```
기본값은 작은 컨테이너에서 너무 보수적이라 75% 정도로 올려 주는 경우가 많아요. 100% 로 하면 힙 밖의 메모리(스레드, 메타스페이스)가 모자라 **OOMKilled** 돼요 (14장).

---

## 7. 다른 방법들 (맛보기)

| 방법 | 설명 |
|---|---|
| `./gradlew bootBuildImage` | 스프링 부트가 Dockerfile 없이 이미지를 만들어 줘요 (Cloud Native Buildpacks) |
| Jib | Google 의 자바 이미지 빌드 도구. 도커 없이도 빌드 |
| distroless 바탕 | 쉘조차 없는 초소형 바탕 이미지 → 보안 ↑, 디버깅은 어려움 |

처음엔 직접 Dockerfile 을 써 보는 게 원리 이해에 가장 좋아요.

---

## ⚠️ 자주 하는 실수

| 증상 | 원인 |
|---|---|
| `COPY failed: file not found` | 빌드 컨텍스트 밖의 파일, 또는 `.dockerignore` 에 걸림 |
| 매번 빌드가 몇 분씩 | `COPY . .` 를 의존성 받기보다 먼저 |
| `./gradlew: Permission denied` | gradlew 실행 권한 없음 → `git update-index --chmod=+x gradlew` 또는 `RUN chmod +x gradlew` |
| `docker stop` 이 10초씩 걸림 | shell 형식 ENTRYPOINT → exec 형식(대괄호)으로 |
| 이미지에 `.env` 가 들어감 | `.dockerignore` |
| Mac(M 칩)에서 만든 이미지가 EC2(인텔)에서 `exec format error` | CPU 종류가 다름 → 7장 멀티 아키텍처 |

---

## ✏️ 연습문제

**1.** 아래 Dockerfile 의 문제점 3가지를 찾고 고치세요.
```dockerfile
FROM eclipse-temurin:latest
COPY . .
RUN ./gradlew bootJar
ENTRYPOINT java -jar build/libs/demo-0.0.1-SNAPSHOT.jar
```

<details>
<summary>정답 보기</summary>

① `latest` → `eclipse-temurin:21-jdk` 처럼 버전 고정 ② `COPY . .` 후 빌드 → 캐시를 못 씀 + 최종 이미지에 JDK·소스가 남음 → 의존성 먼저 COPY + 멀티 스테이지 ③ shell 형식 ENTRYPOINT → `["java", "-jar", "app.jar"]` (그리고 root 실행 → `USER` 추가). 정답 모양은 루트 `Dockerfile` 과 같아요.
</details>

**2.** `hello-web` 에 `about.html` 을 추가해서 `http://localhost:8095/about.html` 로 보이게 하려면?

<details>
<summary>정답 보기</summary>

`docker/hello-web/about.html` 을 만들고 Dockerfile 에 `COPY about.html /usr/share/nginx/html/about.html` (또는 `COPY *.html /usr/share/nginx/html/`) 추가 → 다시 `docker build` → `docker run`.
</details>

**3.** `EXPOSE 8080` 만 있고 `docker run` 에 `-p` 가 없으면 내 컴퓨터에서 `localhost:8080` 으로 접속될까요?

<details>
<summary>정답 보기</summary>

안 돼요. `EXPOSE` 는 "이 포트를 써요" 라는 **설명서** 일 뿐이고, 실제로 내 컴퓨터와 연결하는 건 `-p 8080:8080` 이에요.
</details>

**4.** 코드만 바꿨는데 `RUN ./gradlew dependencies` 단계부터 다시 실행됐어요. 무엇이 바뀌었을 가능성이 클까요?

<details>
<summary>정답 보기</summary>

그 위의 `COPY gradlew settings.gradle build.gradle ./` 나 `COPY gradle gradle` 의 재료가 바뀐 거예요. 보통 **build.gradle 을 고쳤을 때** (의존성 추가 등). 정상이에요.
</details>

---

## ✅ 정리
- `FROM` → `WORKDIR` → `COPY` → `RUN` → `USER` → `EXPOSE` → `ENTRYPOINT ["..."]`
- **멀티 스테이지**: JDK 로 빌드, JRE 에 jar 만 → 1.85GB → 647MB
- **캐시**: 잘 안 바뀌는 것 위, 자주 바뀌는 것 아래
- `.dockerignore` 로 비밀·쓰레기 빼기, **non-root**, exec 형식 ENTRYPOINT, `MaxRAMPercentage`

---

👈 [03. 이미지와 레이어](03-이미지와레이어.md) · 👉 다음: [05. 볼륨과 네트워크](05-볼륨과네트워크.md)
