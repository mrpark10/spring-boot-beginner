# 🌱 왕초보 스프링 부트 입문

macOS 에서 **설치 → 프로젝트 생성 → 첫 API → CRUD → 계층 구조** 까지
처음부터 끝까지 따라 할 수 있도록 정리한 학습용 프로젝트입니다.

> 🎨 **프론트엔드도 같이**: [frontend-beginner](https://github.com/mrpark10/frontend-beginner) — HTML 부터 React 까지, 이 저장소의 책 API(lesson5)를 화면에서 호출하는 앱까지 만들어요.
>
> 📚 **다섯 갈래로 공부해요**
> - [`자바기초/`](자바기초/00-커리큘럼.md) — 프로그래밍이 처음이라면 **여기부터!** 변수부터 스트림·스레드까지 자바 전체 과정 (24장 + 종합 실습, 장마다 실행 코드)
> - [`강의/`](강의/00-시작하기.md) — 스프링 부트 **사용법** (1~13강: 요청·JSON·CRUD·계층 → DI·검증·**DB(JPA)**·연관관계·페이징 → 테스트·설정·파일 업로드 + 한 장 요약·종합 실습)
> - [`데이터베이스/`](데이터베이스/00-커리큘럼.md) — 🆕 **데이터베이스와 SQL** (14장: SELECT·JOIN·서브쿼리·설계·인덱스·트랜잭션·JDBC·JPA·MySQL 실전, 설치 없이 바로 실행하는 **SQL 놀이터**)
> - [`AWS배포/`](AWS배포/00-커리큘럼.md) — 🆕 **AWS 배포** (12장: 계정 보안·EC2·systemd·RDS·Nginx·HTTPS·Docker·GitHub Actions·S3·운영과 비용 정리)
> - [`백엔드기초/`](백엔드기초/00-로드맵.md) — 언어와 상관없이 백엔드 개발자가 알아야 할 **기초 지식** (HTTP, DB, 인증, 보안, 배포, 캐싱, 확장성 등 24개 주제)

| 항목 | 버전 |
|---|---|
| Java | 21 (OpenJDK, Homebrew) |
| Spring Boot | 4.1.2 |
| 빌드 도구 | Gradle (Groovy) |
| IDE | IntelliJ IDEA 2026.2 |
| OS | macOS (Apple Silicon) |

---

## 📑 목차
0. [☕ 자바가 처음이라면 — 자바 기초 과정](#0--자바가-처음이라면--자바-기초-과정)
1. [전체 과정 한눈에 보기](#1-전체-과정-한눈에-보기)
2. [개발 환경 설치](#2-개발-환경-설치)
3. [프로젝트 만들기](#3-프로젝트-만들기)
4. [IntelliJ 에서 열고 실행하기](#4-intellij-에서-열고-실행하기)
5. [프로젝트 구조](#5-프로젝트-구조)
6. [강의 커리큘럼](#6-강의-커리큘럼)
7. [API 테스트하는 법](#7-api-테스트하는-법)
8. [전체 API 목록](#8-전체-api-목록)
9. [과제](#9-과제)
10. [자주 나는 문제 해결](#10-자주-나는-문제-해결)
11. [백엔드 기초 지식](#11-백엔드-기초-지식)
12. [⭐ API 명세서 잘 쓰는 법](#12--api-명세서-잘-쓰는-법)

> 🎓 **더 배울 과정** (각각 문서 + 실행 코드 + 연습문제 + 과제 채점기)
> | 과정 | 내용 |
> |---|---|
> | 🗄️ [데이터베이스](데이터베이스/00-커리큘럼.md) | SQL, JOIN, 인덱스, 트랜잭션, JPA 와 SQL |
> | 🔐 [스프링 시큐리티](스프링시큐리티/00-커리큘럼.md) | 회원가입·로그인, BCrypt, 세션, **JWT**, 권한, CORS·CSRF |
> | 🟣 [코틀린](코틀린/00-커리큘럼.md) | 자바와 비교하며 코틀린 문법 → 코틀린으로 스프링 API |
> | 🌐 [네트워크](네트워크/00-커리큘럼.md) | IP·포트, TCP/UDP, DNS, HTTP, HTTPS, 프록시, 웹소켓, 장애 대응 |
> | ☁️ [AWS 배포](AWS배포/00-커리큘럼.md) | EC2, RDS, Nginx·HTTPS, Docker, GitHub Actions, S3 |
> | 🐳 [도커와 쿠버네티스](도커와쿠버네티스/00-커리큘럼.md) | Dockerfile·compose → kind 클러스터에 Deployment·Service·Ingress·HPA |
> | ⚡ [Redis와 캐싱](Redis와캐싱/00-커리큘럼.md) | 캐시(@Cacheable)·TTL, 요청 제한·로그인 잠금, 리프레시 토큰, 분산 락·Lua, 순위 |
> | 🧪 [테스트와 JPA 성능](테스트와JPA성능/00-커리큘럼.md) | Mockito·슬라이스·Testcontainers MySQL, **N+1 을 SQL 개수로**, 페이징·벌크·동적 검색·EXPLAIN |
> | 📈 [모니터링과 로그](모니터링과로그/00-커리큘럼.md) | 로그·MDC·JSON 로그, Actuator·Micrometer, Prometheus·Grafana·알림, OpenTelemetry·Jaeger |
> | 📨 [메시지 큐와 Kafka](메시지큐와Kafka/00-커리큘럼.md) | 토픽·파티션·그룹, 재시도·DLT, 멱등성, Transactional Outbox, Testcontainers Kafka |
> | 🏗️ [시스템 설계와 면접](시스템설계와면접/00-커리큘럼.md) | 규모 추정, 안정 해시, URL 단축기·처리율 제한·쿠폰·피드·채팅·알림·결제, 면접 질문 |

---

## 0. ☕ 자바가 처음이라면 — 자바 기초 과정

스프링은 자바로 만든 도구라서, **자바를 모르면 스프링 코드를 외워서 쓰게 돼요.**
[`자바기초/`](자바기초/00-커리큘럼.md) 는 프로그래밍을 한 번도 안 해본 사람도 따라올 수 있게 만든 과정이에요.

| 부 | 장 | 배우는 것 |
|---|---|---|
| 1부. 프로그래밍 기본 | [01](자바기초/01-자바와첫프로그램.md) ~ [07](자바기초/07-메서드.md) | 첫 프로그램, 변수·자료형, 연산자, 조건문, 반복문, 배열, 메서드 |
| 2부. 객체지향 ⭐ | [08](자바기초/08-클래스와객체.md) ~ [12](자바기초/12-다형성과인터페이스.md) | 클래스·객체, 생성자·캡슐화, static·final, 상속, **다형성·인터페이스 (DI 의 원리)** |
| 3부. 필수 도구 | [13](자바기초/13-String과래퍼클래스.md) ~ [18](자바기초/18-enum과record.md) | String·래퍼 클래스, 예외, 컬렉션, 제네릭, equals·hashCode, enum·record |
| 4부. 모던 자바 | [19](자바기초/19-람다.md) ~ [22](자바기초/22-날짜와시간.md) | 람다, 스트림, Optional, 날짜와 시간 |
| 5부. 스프링으로 | [23](자바기초/23-어노테이션과스프링코드읽기.md) ~ [24](자바기초/24-스레드와동시성기초.md), [99](자바기초/99-종합실습.md) | 어노테이션과 **미니 스프링 만들기**, lesson5 코드 한 줄씩 해독, 스레드, 콘솔 도서 관리 프로그램 |

- 📝 **[한 장 요약](자바기초/97-한장요약.md)** — 하나하나 보기 귀찮을 때 이것만 보면 되는 핵심 정리 (문법·규칙·실수 TOP 20·스프링 코드 해독표)
- 📖 **[자바 용어 사전](자바기초/98-용어사전.md)** — 쉬운 뜻 + 비유 + 예시, 헷갈리는 짝, 컴파일 에러 메시지 사전
- 장마다 📚 **문서** + 💻 **실행 코드**(`src/main/java/com/example/demo/javabasics/chXX/`) + ✏️ **연습문제(정답 포함)**
- 📝 **과제 4개 + 자동 채점** — 빈 파일 `homework/javabasics/` 에 풀고 `./gradlew homework -Phw=java` ([과제 하는 법](과제하는법.md))
- 실행 코드는 스프링 서버 없이 `main` 옆 **▶** 버튼으로 바로 실행돼요

---

## 1. 전체 과정 한눈에 보기

```
① 설치            ② 프로젝트 생성        ③ IntelliJ          ④ 공부
─────────        ──────────────       ──────────        ─────────
JDK 21      →    spring init     →    열기 / 실행   →    강의/ 문서
Spring CLI       (Gradle, Web,        ▶ Run              + lesson1~5 코드
IntelliJ 등록     DevTools, Lombok)                       + requests.http
```

---

## 2. 개발 환경 설치

### ❓ 스프링 부트를 "설치"한다는 게 뭐예요?
스프링 부트는 앱처럼 설치하는 프로그램이 아니라 **자바 위에서 돌아가는 도구 모음(프레임워크)** 이에요.
그래서 실제로 설치하는 건 아래 두 가지예요.

| 설치할 것 | 왜 필요해요? |
|---|---|
| **JDK 21** | 자바 코드를 실행하는 엔진. 이게 없으면 아무것도 안 돼요 |
| **Spring Boot CLI** | 터미널에서 `spring init` 으로 프로젝트를 만들어 주는 도구 (선택) |

### 방법 A. 스크립트로 한 번에 설치 (추천)

```bash
chmod +x scripts/setup-macos.sh
./scripts/setup-macos.sh
```

스크립트([`scripts/setup-macos.sh`](scripts/setup-macos.sh))가 아래 2-1 ~ 2-4 를 순서대로 해줘요.
여러 번 실행해도 안전합니다. (이미 된 단계는 건너뜀)

### 방법 B. 직접 하나씩 설치

> 사전 준비: [Homebrew](https://brew.sh) 가 설치되어 있어야 해요. 터미널에 `brew -v` 로 확인.

#### 2-1. JDK 21 설치
```bash
brew install openjdk@21
```
설치 위치: `/opt/homebrew/opt/openjdk@21/libexec/openjdk.jdk/Contents/Home`

#### 2-2. Spring Boot CLI 설치
```bash
brew tap spring-io/tap
brew trust --formula spring-io/tap/spring-boot   # 공식 tap 이지만 brew 가 기본으로 막아둬서 허용
brew install spring-io/tap/spring-boot
```

#### 2-3. 터미널에서 java 를 찾을 수 있게 설정
`~/.zshrc` 맨 아래에 추가:
```bash
# Java 21 (Homebrew openjdk@21) for Spring Boot
export JAVA_HOME=/opt/homebrew/opt/openjdk@21/libexec/openjdk.jdk/Contents/Home
export PATH="$JAVA_HOME/bin:$PATH"
```
**새 터미널을 열고** 확인:
```bash
java -version      # openjdk version "21.x.x"
spring --version   # Spring CLI v4.x.x
```

#### 2-4. IntelliJ 에 JDK 등록
1. IntelliJ → **File → Project Structure** (⌘ ;)
2. 왼쪽 **SDKs** → **+** → **Add JDK from disk...**
3. 경로 선택: `/opt/homebrew/opt/openjdk@21/libexec/openjdk.jdk/Contents/Home`
4. 이름을 **21** 로 두고 OK

> 💡 (선택) 시스템 기본 `/usr/bin/java` 에서도 쓰려면 (관리자 비밀번호 필요):
> ```bash
> sudo ln -sfn /opt/homebrew/opt/openjdk@21/libexec/openjdk.jdk /Library/Java/JavaVirtualMachines/openjdk-21.jdk
> ```

---

## 3. 프로젝트 만들기

### 방법 A. 터미널 (이 프로젝트는 이렇게 만들었어요)
```bash
spring init \
  --type=gradle-project \
  --java-version=21 \
  --dependencies=web,devtools,lombok \
  --group-id=com.example \
  --artifact-id=demo \
  --name=demo \
  --package-name=com.example.demo \
  ~/Desktop/spring-demo
```

| 옵션 | 뜻 |
|---|---|
| `--type=gradle-project` | 빌드 도구로 Gradle 사용 |
| `--java-version=21` | 자바 21 |
| `--dependencies=web` | **Spring Web** — API 서버 만들기 |
| `--dependencies=devtools` | **DevTools** — 코드 저장하면 서버 자동 재시작 |
| `--dependencies=lombok` | **Lombok** — getter/setter 같은 반복 코드 자동 생성 |
| `--package-name` | 자바 코드가 들어갈 기본 폴더 이름 |

### 방법 B. 웹사이트
1. https://start.spring.io 접속
2. Project: **Gradle - Groovy** / Language: **Java** / Java: **21**
3. Dependencies: **Spring Web, Spring Boot DevTools, Lombok** 추가
4. **GENERATE** → 압축 풀기

### 방법 C. IntelliJ
**File → New → Project → Spring Boot** 선택 후 위와 같은 옵션으로 생성
(Ultimate 버전에서 지원)

---

## 4. IntelliJ 에서 열고 실행하기

1. IntelliJ → **Open** → `spring-demo` 폴더 선택
2. **"Trust Project?"** → **Trust Project**
3. 오른쪽 아래 진행바(Gradle 로딩) **끝날 때까지 기다리기** (처음엔 1~2분)
4. `src/main/java/com/example/demo/DemoApplication.java` 열기
5. `main` 옆 **초록 ▶** → **Run**
6. 아래 콘솔에 `Started DemoApplication` 이 보이면 성공!
7. 브라우저에서 http://localhost:8080/hello → `Hello, Spring Boot!`
8. 끌 때: 위쪽 **빨간 ■**

### 터미널에서 실행
```bash
./gradlew bootRun      # 서버 실행 (Ctrl + C 로 종료)
./gradlew build        # 빌드 + 테스트
```

---

## 5. 프로젝트 구조

```
spring-demo/
├── README.md                     ← 📖 지금 이 문서
├── build.gradle                  ← 📦 사용할 라이브러리 목록
├── requests.http                 ← 🧪 API 테스트 파일 (IntelliJ 에서 ▶)
├── API명세서.md                   ← 📄 이 프로젝트의 API 명세서 (작성 예시)
├── 과제하는법.md                   ← 📝 빈 과제 파일 위치 + 자동 채점 방법
├── scripts/
│   └── setup-macos.sh            ← 🛠️ 개발 환경 자동 설치
├── 자바기초/                       ← ☕ 자바 기초 과정 (00-커리큘럼부터, 프로그래밍이 처음이라면 여기부터)
│   ├── 00-커리큘럼.md
│   ├── 01-자바와첫프로그램.md  ~  24-스레드와동시성기초.md
│   ├── 97-한장요약.md            ← 📝 이것만 보면 되는 핵심 정리
│   ├── 98-용어사전.md            ← 📖 자바 용어 사전
│   └── 99-종합실습.md
├── 강의/                          ← 📚 강의 문서 (순서대로 읽기)
│   ├── 00-시작하기.md
│   ├── 01-주문받기.md
│   ├── 02-JSON응답.md
│   ├── 03-상태코드.md
│   ├── 04-CRUD.md
│   ├── 05-역할나누기.md  ~  13-파일업로드.md
│   ├── 97-한장요약.md  98-종합실습.md
│   └── 99-용어사전.md
├── 데이터베이스/                   ← 🗄️ DB·SQL 과정 (00-커리큘럼 ~ 14, 97·98·99)
├── AWS배포/                       ← ☁️ AWS 배포 과정 (00-커리큘럼 ~ 12, 97·98·99)
├── 스프링시큐리티/                 ← 🔐 로그인·권한·JWT 과정 (00 ~ 12, 97·98·99)
├── 코틀린/                         ← 🟣 코틀린 과정 (00 ~ 13, 97·98·99)
├── 네트워크/                       ← 🌐 네트워크 과정 (00 ~ 12, 97·98·99)
├── 도커와쿠버네티스/               ← 🐳 도커(1~8)·쿠버네티스(9~17) 과정 (97·98·99)
├── docker/                       ← 🐳 연습용 Dockerfile (hello-web, 한 단계 빌드 비교)
├── k8s/                          ← ☸️ 쿠버네티스 YAML + up.sh/down.sh (kind 로 한 번에 올리기)
├── homework/infra/               ← 📝 도커·쿠버네티스 과제 빈 파일 (Dockerfile, compose, YAML)
├── Redis와캐싱/                    ← ⚡ Redis 과정 (00 ~ 11, 97·98·99)
├── 테스트와JPA성능/                ← 🧪 테스트·JPA 성능 과정 (00 ~ 11, 97·98·99)
├── 모니터링과로그/                 ← 📈 모니터링 과정 (00 ~ 11, 97·98·99)
├── monitoring/                   ← 📈 Prometheus·Grafana·Jaeger compose, 알림 규칙, 대시보드, load.sh
├── 메시지큐와Kafka/                ← 📨 Kafka 과정 (00 ~ 10, 97·98·99)
├── kafka/                        ← 📨 Kafka 한 대 (KRaft) compose
├── 시스템설계와면접/               ← 🏗️ 시스템 설계·면접 과정 (00 ~ 11, 97·98·99)
├── deploy/                       ← 🚀 EC2 설정·systemd·Nginx·배포 스크립트
├── Dockerfile  docker-compose.yml  .env.example
├── .github/workflows/ci.yml      ← 🤖 push 할 때마다 자동 테스트
├── 백엔드기초/                     ← 📘 백엔드 기초 지식 (00-로드맵부터)
│   ├── 00-로드맵.md
│   ├── 01-인터넷과네트워크.md  ~  15-스프링에필요한자바문법.md
└── src/main/
    ├── kotlin/com/example/demo/  ← 🟣 코틀린 (kotlinbasics/ 예제, kotlinlesson/ 스프링 API, homework/kt/ 과제)
    ├── java/com/example/demo/
    │   ├── DemoApplication.java  ← 🔑 서버 시작점
    │   ├── HelloController.java  ← 첫 예제
    │   ├── lesson1/              ← 1강 코드
    │   ├── lesson2/              ← 2강 코드
    │   ├── lesson3/              ← 3강 코드
    │   ├── lesson4/              ← 4강 코드
    │   ├── lesson5/              ← 5강 코드
    │   ├── lesson6/ ~ lesson13/  ← 6~13강 코드 (DI, 검증, JPA, 대출, 페이징, 설정, 파일)
    │   ├── homework/             ← 📝 과제 빈 파일 (hw1 ~ hw13, security, network, redis, perf, monitoring, kafka, design) — 여기에 풀어요!
    │   ├── security/             ← 🔐 시큐리티 과정 코드 (SecurityConfig, JWT, 메모 API)
    │   ├── network/              ← 🌐 네트워크 실습 (TCP 에코, DNS, 날것의 HTTP, TLS, 웹소켓)
    │   ├── kubernetes/           ← ☸️ GET /k8s/info (어느 Pod 가 대답했나)
    │   ├── redis/                ← ⚡ Redis 실습 (redis 프로필)
    │   ├── perf/                 ← 🧪 /perf/** 쿼리 개수 실험, QueryCounter
    │   ├── monitoring/           ← 📈 요청 ID 필터, 지표, 헬스 체크, /monitoring/**
    │   ├── kafka/                ← 📨 Producer·Consumer·DLT·Outbox (kafka 프로필)
    │   ├── design/               ← 🏗️ Base62·Snowflake·안정 해시·토큰 버킷·LRU, URL 단축기
    │   ├── database/             ← 🗄️ SQL 놀이터 + DB 실험 코드
    │   └── javabasics/           ← ☕ 자바 기초 실행 코드 (ch01 ~ ch24, ch99)
    └── resources/
        ├── application.properties       ← ⚙️ 서버 설정 (내 컴퓨터: H2)
        ├── application-prod.properties  ← ☁️ 운영 설정 (MySQL, 비밀은 환경변수)
        ├── application-aws.properties   ← ☁️ S3 설정
        ├── application-redis·monitoring·jsonlog·kafka.properties ← 과정별 프로필
        ├── db/migration/                ← 🧱 Flyway 테이블 설계도 (V1, V2)
        └── sql/                         ← 📝 데이터베이스 과정 SQL 파일 (homework/ = SQL 과제 빈 파일)
```

---

## 6. 강의 커리큘럼

**각 강마다 📚 문서를 먼저 읽고 → 💻 코드를 열어보고 → 🧪 직접 요청 보내보세요.**

| 강 | 📚 문서 | 💻 코드 | 배우는 것 |
|---|---|---|---|
| 0 | [시작하기](강의/00-시작하기.md) | `DemoApplication.java` | 서버란? 어노테이션이란? 실행법 |
| 1 | [주문 받기](강의/01-주문받기.md) | `lesson1/Lesson1Controller.java` | `@GetMapping`, `@PathVariable`, `@RequestParam` |
| 2 | [JSON 응답](강의/02-JSON응답.md) | `lesson2/Student.java`<br>`lesson2/Lesson2Controller.java` | `record`, 객체 → JSON 자동 변환, List/Map |
| 3 | [상태코드](강의/03-상태코드.md) | `lesson3/Lesson3Controller.java` | 200/400/404, `ResponseEntity`, 입력값 검사 |
| 4 | [CRUD](강의/04-CRUD.md) ⭐ | `lesson4/Todo.java`<br>`lesson4/TodoRequest.java`<br>`lesson4/Lesson4Controller.java` | POST/GET/PUT/DELETE, `@RequestBody`, Lombok |
| 5 | [역할 나누기](강의/05-역할나누기.md) | `lesson5/Book*.java` (5개) | Controller/Service/Repository, **의존성 주입(DI)**, `Optional`, 예외 |
| 6 | [DI와 스프링 컨테이너](강의/06-DI와스프링컨테이너.md) | `lesson6/` | 빈, `@Component`, `@Primary`, `@Qualifier`, `@Bean`, 싱글톤 |
| 7 | [검증과 예외 처리](강의/07-검증과예외처리.md) | `lesson7/` | `@Valid`, `@NotBlank`, 커스텀 예외, `@RestControllerAdvice` |
| 8 | [DB 연결 — JPA](강의/08-데이터베이스연결JPA.md) ⭐ | `lesson8/`, `db/migration/` | H2, Flyway, `@Entity`, `JpaRepository`, `@Transactional`, 변경 감지 |
| 9 | [연관관계와 트랜잭션](강의/09-연관관계와트랜잭션.md) | `lesson9/` | `@ManyToOne`, 대출 API, N+1 과 `JOIN FETCH` |
| 10 | [페이징 · 정렬 · 검색](강의/10-페이징정렬검색.md) | `lesson10/` | `Pageable`, `Page`, 정렬 허용 목록 |
| 11 | [테스트](강의/11-테스트.md) | `src/test/.../lesson11/` | 단위 테스트, `@DataJpaTest`, MockMvc |
| 12 | [설정 · 프로필 · 로그](강의/12-설정프로필로그.md) | `lesson12/` | 프로필, 환경변수, `@ConfigurationProperties`, `@Slf4j` |
| 13 | [파일 업로드](강의/13-파일업로드.md) | `lesson13/` | `MultipartFile`, 안전한 파일 이름, 저장소 교체(로컬 ↔ S3) |
| - | [한 장 요약](강의/97-한장요약.md) · [종합 실습](강의/98-종합실습.md) · [용어 사전](강의/99-용어사전.md) | - | 핵심 정리 / 예약 기능 만들기 / 모르는 단어 |

### 강의별 핵심 한 줄
- **1강** — 주소를 치면 메서드가 실행되고, `return` 한 값이 화면에 나온다
- **2강** — 객체를 `return` 하면 스프링이 알아서 JSON 으로 바꿔준다
- **3강** — 응답에는 상태코드가 같이 가고, `ResponseEntity` 로 직접 정할 수 있다
- **4강** — 주소는 하나, **HTTP 방식(GET/POST/PUT/DELETE)** 으로 동작을 구분한다
- **5강** — 역할을 나누고, 필요한 객체는 `new` 대신 **스프링이 넣어준다**
- **6강** — 스프링이 만들어 보관하는 객체가 **빈**, 인터페이스로 받으면 구현을 갈아 끼울 수 있다
- **7강** — 규칙은 **검증 스티커**로, 에러 응답은 **한 곳(고객센터)** 에서 통일한다
- **8강** — `JpaRepository` 인터페이스만 만들면 DB 저장·조회가 되고, 트랜잭션 안에서 값만 바꾸면 UPDATE 된다
- **9강** — 여러 표를 바꾸는 일은 **한 트랜잭션**, 목록은 **JOIN FETCH** 로 N+1 을 막는다
- **10강** — 목록은 **쪽 단위**로, 정렬 칸은 **허용 목록**으로
- **11강** — 확인은 **테스트 코드**로, `./gradlew test` 한 번에
- **12강** — 비밀과 환경별 값은 **설정·환경변수**로 코드 밖에
- **13강** — 파일 이름은 우리가 짓고, 저장소는 **인터페이스**로 감싼다

---

## 7. API 테스트하는 법

### GET 요청 → 브라우저
주소창에 그냥 입력: http://localhost:8080/lesson1/hello

### POST / PUT / DELETE → `requests.http`
브라우저 주소창은 **GET 만** 보낼 수 있어요.
1. 서버 실행 ▶
2. 프로젝트 루트의 [`requests.http`](requests.http) 열기
3. 요청 왼쪽 **▶** 클릭 → 아래 창에 결과 + 상태코드 표시

### 터미널 (curl)
```bash
curl http://localhost:8080/lesson2/student

curl -X POST http://localhost:8080/lesson4/todos \
  -H "Content-Type: application/json" \
  -d '{"title":"스프링 공부하기","done":false}'
```

---

## 8. 전체 API 목록

| 강 | 방식 | 주소 | 설명 | 응답 예시 |
|---|---|---|---|---|
| - | GET | `/hello` | 첫 예제 | `Hello, Spring Boot!` |
| 1 | GET | `/lesson1/hello` | 인사 | `안녕하세요! 첫 스프링 API 입니다.` |
| 1 | GET | `/lesson1/users/{name}` | 경로 값 꺼내기 | `철수님의 페이지입니다.` |
| 1 | GET | `/lesson1/search?keyword=&page=` | 쿼리 값 꺼내기 | `'스프링' 검색 결과 2페이지` |
| 2 | GET | `/lesson2/student` | 객체 → JSON | `{"name":"박준호",...}` |
| 2 | GET | `/lesson2/students` | List → JSON 배열 | `[{...},{...},{...}]` |
| 2 | GET | `/lesson2/status` | Map → JSON | `{"server":"running","version":1}` |
| 3 | GET | `/lesson3/bmi?height=&weight=` | BMI 계산 | `{"bmi":22.9,"level":"정상"}` / 400 |
| 4 | POST | `/lesson4/todos` | 할 일 만들기 | `{"id":1,"title":"...","done":false}` |
| 4 | GET | `/lesson4/todos` | 전체 조회 | `[...]` |
| 4 | GET | `/lesson4/todos/{id}` | 하나 조회 | 200 / 404 |
| 4 | PUT | `/lesson4/todos/{id}` | 전체 수정 (안 보낸 값은 null 로) | 200 / 400 / 404 |
| 4 | PATCH | `/lesson4/todos/{id}` | 일부 수정 (보낸 값만) | 200 / 404 |
| 4 | DELETE | `/lesson4/todos/{id}` | 삭제 | 204 / 404 |
| 5 | POST | `/lesson5/books` | 책 만들기 | 201 / 400 (제목 없음) |
| 5 | GET | `/lesson5/books` | 전체 조회 | `[...]` |
| 5 | GET | `/lesson5/books/{id}` | 하나 조회 | 200 / 404 |
| 5 | PATCH | `/lesson5/books/{id}` | 일부 수정 (보낸 값만) | 200 / 400 / 404 |
| 5 | DELETE | `/lesson5/books/{id}` | 삭제 | 204 / 404 |

> 📄 요청/응답 필드, 에러까지 전부 적은 상세 버전 → **[API명세서.md](API명세서.md)**

> ⚠️ 4~5강은 DB 없이 메모리(List)에 저장해요. **서버를 끄면 데이터가 사라집니다.**
> 🗄️ 8강부터는 DB(H2 메모리 → 운영은 MySQL)에 저장해요. 6~13강의 API 는 [`requests.http`](requests.http) 에 순서대로 들어 있어요.

---

## 9. 과제

> 📝 **빈 과제 파일 + 자동 채점기** 가 모든 과정에 있어요! 빈 파일에 풀고 `./gradlew homework -Phw=...` 로 채점해요.
>
> | 과정 | 채점 |
> |---|---|
> | ☕ 자바 기초 | `-Phw=java` |
> | 🌱 스프링 1~13강 | `-Phw=1` ~ `-Phw=13` |
> | 🗄️ SQL | `-Phw=sql` |
> | 🔐 시큐리티 · 🟣 코틀린 · 🌐 네트워크 | `-Phw=security` · `kotlin` · `network` |
> | 🐳 도커 · ☸️ 쿠버네티스 | `-Phw=docker` · `k8s` |
> | ⚡ Redis · 🧪 테스트·성능 · 📈 모니터링 · 📨 Kafka · 🏗️ 시스템 설계 | `-Phw=redis` · `perf` · `monitoring` · `kafka` · `design` |
>
> 👉 **[과제 하는 법](과제하는법.md)** (파일 위치, 결과 읽는 법)

예제를 다 봤다면 아래 순서로 직접 만들어 보세요.

| 단계 | 과제 | 참고할 강 |
|---|---|---|
| 1 | `GET /hello/{name}` → `안녕하세요, 철수님!`<br>`GET /greet?name=영희&age=17` → `영희님은 17살입니다` | 1강 |
| 2 | `GET /me` → 내 정보를 JSON 으로 | 2강 |
| 3 | `GET /calc?a=10&b=5&op=plus` 계산기 (0으로 나누면 400) | 3강 |
| 4 ⭐ | **방명록 API** — `/guestbook` 으로 CRUD 전부 | 4강 |
| 5 | 방명록을 Controller / Service / Repository 로 나누기, 없는 id 는 404 | 5강 |

각 강의 문서 맨 아래에도 **✏️ 연습 문제**가 있어요.

### 다음에 배울 것
- **H2 DB + Spring Data JPA** — 서버를 꺼도 데이터가 남게 하기 → [백엔드기초/05](백엔드기초/05-JPA와ORM.md)
- **Validation** (`@Valid`, `@NotBlank`) — 입력값 검사를 어노테이션으로 → [백엔드기초/08](백엔드기초/08-예외처리와검증.md)
- **예외 처리** (`@RestControllerAdvice`) — 에러 응답 형식 통일하기 → [백엔드기초/08](백엔드기초/08-예외처리와검증.md)

---

## 10. 자주 나는 문제 해결

| 증상 | 원인 | 해결 |
|---|---|---|
| `Port 8080 was already in use` | 서버가 이미 켜져 있음 | 실행 중인 것을 ■ 로 끄고 다시 ▶<br>터미널: `lsof -ti :8080 \| xargs kill` |
| 코드에 빨간 밑줄이 잔뜩 | Gradle 로딩 중 / 실패 | 오른쪽 아래 진행바 대기 → 그래도 안 되면 오른쪽 **Gradle 탭 → 🔄 새로고침** |
| `No JDK specified` / SDK 경고 | 프로젝트에 JDK 미지정 | **File → Project Structure → SDK** 에서 **21** 선택 |
| `Unable to locate a Java Runtime` (터미널) | `JAVA_HOME` 미설정 | [2-3](#2-3-터미널에서-java-를-찾을-수-있게-설정) 설정 후 **새 터미널** 열기 |
| 코드 고쳤는데 반영이 안 됨 | 자동 재시작 안 됨 | ■ 끄고 ▶ 다시 실행 |
| Lombok 메서드(`getTitle()`)를 못 찾음 | 어노테이션 처리 꺼짐 | **Settings → Build → Compiler → Annotation Processors → Enable** 체크 |
| `400 Bad Request` | 필수 값 누락 / 타입 틀림 | `?keyword=` 같은 필수 파라미터, JSON 형식 확인 |
| `404 Not Found` (예상 못한) | 주소 오타 | `@RequestMapping` + `@GetMapping` 주소를 합쳐서 확인 |
| `415 Unsupported Media Type` | JSON 헤더 누락 | 요청에 `Content-Type: application/json` 추가 |
| 새 클래스를 만들었는데 인식 안 됨 | `com.example.demo` **밖에** 만듦 | 반드시 `com.example.demo` 패키지 **안에** 만들기 |

---

## 11. 백엔드 기초 지식

스프링 사용법(`강의/`)과 별개로, **어떤 언어로 서버를 만들든 알아야 하는 지식**을 정리했어요.
👉 **[로드맵부터 읽기](백엔드기초/00-로드맵.md)**

| 단계 | # | 문서 | 핵심 내용 |
|---|---|---|---|
| 통신 | 01 | [인터넷과 네트워크](백엔드기초/01-인터넷과네트워크.md) | IP, 포트, DNS, URL 구조, 주소를 치면 일어나는 일 |
| | 02 | [HTTP](백엔드기초/02-HTTP.md) | 요청/응답 구조, 메서드·멱등성, 상태코드, 헤더, 쿠키, Stateless |
| | 03 | [REST API 설계](백엔드기초/03-REST-API설계.md) | URI 규칙, 상태코드 조합, 에러 응답 통일, 페이지네이션, 버전 관리 |
| 데이터 | 04 | [데이터베이스와 SQL](백엔드기초/04-데이터베이스와SQL.md) | 테이블, PK/FK, SQL CRUD, JOIN, 인덱스, 트랜잭션(ACID), NoSQL |
| | 05 | [JPA와 ORM](백엔드기초/05-JPA와ORM.md) | 엔티티, JpaRepository, 쿼리 메서드, 변경 감지, 연관관계, **N+1**, DTO |
| 안전 | 06 | [인증과 인가](백엔드기초/06-인증과인가.md) | 401 vs 403, 세션 vs **JWT**, Access/Refresh 토큰, **BCrypt**, Spring Security, Basic·API 키·OIDC·SAML |
| | 07 | [보안 기초](백엔드기초/07-보안기초.md) | HTTPS, SQL 인젝션, XSS, CSRF, **CORS**, 비밀키 관리, IDOR, 해시 알고리즘, TLS, CSP, **OWASP Top 10**, 서버 보안 |
| | 08 | [예외 처리와 검증](백엔드기초/08-예외처리와검증.md) | `@Valid`, 검증 어노테이션, 커스텀 예외, `@RestControllerAdvice` |
| 실무 | 09 | [테스트](백엔드기초/09-테스트.md) | 단위/통합 테스트, Given-When-Then, JUnit, AssertJ, Mockito, MockMvc |
| | 10 | [로깅과 설정](백엔드기초/10-로깅과설정.md) | `@Slf4j`, 로그 레벨, 프로필(local/prod), 설정 우선순위 |
| | 11 | [배포 기초](백엔드기초/11-배포기초.md) | jar 빌드, 클라우드 종류, **Docker**, GitHub Actions CI/CD, 운영 구조 |
| | 12 | [API 명세서 작성법](백엔드기초/12-API명세서작성법.md) | 명세서 구성, 템플릿, 흔한 실수, 하위 호환, Swagger (요약은 아래 12장) |
| | 13 | [에러 해결과 디버깅](백엔드기초/13-에러해결과디버깅.md) | 스택 트레이스 읽기, 상황별 해결, **IntelliJ 디버거**, 질문하는 법 |
| | 14 | [Git과 협업](백엔드기초/14-Git과협업.md) | 브랜치 → PR → 리뷰 흐름, 커밋 메시지, 충돌 해결, 백엔드 주의사항 |
| | 15 | [스프링에 필요한 자바 문법](백엔드기초/15-스프링에필요한자바문법.md) | 기본 문법, int vs Integer, record, 컬렉션, 스트림, Optional |
| 심화 | 16 | [캐싱](백엔드기초/16-캐싱.md) | `Cache-Control`, **ETag·304**, Redis/Memcached, `@Cacheable`, 캐시 폭주·옛날 데이터 |
| | 17 | [데이터베이스 심화](백엔드기초/17-데이터베이스심화.md) | B-Tree·복합 인덱스, EXPLAIN, **동시성·락**, 격리 수준, 데드락, **Flyway**, 커넥션 풀 |
| | 18 | [DB 확장과 NoSQL](백엔드기초/18-DB확장과NoSQL.md) | 레플리케이션, 샤딩, **CAP**, NoSQL 종류(Redis·MongoDB·Neo4j...), Elasticsearch |
| | 19 | [API 스타일](백엔드기초/19-API스타일.md) | REST vs **GraphQL** vs **gRPC** vs SOAP, OpenAPI(Swagger) |
| | 20 | [웹 서버와 프록시](백엔드기초/20-웹서버와프록시.md) | **Nginx**, 리버스 프록시, 로드 밸런싱, 502/504, Caddy, CDN |
| | 21 | [실시간 통신](백엔드기초/21-실시간통신.md) | 숏/롱 폴링, **SSE**, **WebSocket** (스프링 예제 포함) |
| | 22 | [메시지 브로커](백엔드기초/22-메시지브로커.md) | 동기/비동기, **Kafka vs RabbitMQ**, 멱등성, DLQ, Outbox |
| | 23 | [아키텍처 패턴](백엔드기초/23-아키텍처패턴.md) | 모놀리스, **마이크로서비스**, SOA, 서버리스, Docker/쿠버네티스, 12 Factor |
| | 24 | [확장성과 안정성](백엔드기초/24-확장성과안정성.md) | Scale Up/Out, **관측성**(로그·메트릭·트레이스), 서킷 브레이커, 요청 제한, 부하 테스트 |

> 📖 용어·에러 사전(상태코드 전체, 자바 예외, 스프링 에러): [강의/99-용어사전.md](강의/99-용어사전.md)

> 💡 로드맵 문서 맨 아래에 **학습 체크리스트**가 있어요. 질문 17개에 말로 답할 수 있으면 기초는 끝!

---

## 12. ⭐ API 명세서 잘 쓰는 법

> **API 명세서 = 프론트엔드 개발자를 위한 API 사용 설명서**
> 좋은 명세서는 프론트가 **백엔드에게 한 번도 안 물어보고** 개발할 수 있게 해줘요.
>
> 📄 이 프로젝트의 실제 명세서: **[API명세서.md](API명세서.md)**
> 📘 더 자세한 설명: [백엔드기초/12-API명세서작성법.md](백엔드기초/12-API명세서작성법.md)

### 12-1. 왜 잘 써야 해요?

🍔 명세서는 가게의 **메뉴판**이에요. 메뉴판이 엉망이면 손님(프론트)이 매번 카운터(백엔드)에 와서 물어봐요.

| 명세서가 부실하면 | 명세서가 좋으면 |
|---|---|
| "필드 이름이 `password` 예요 `pw` 예요?" | 표에 정확한 이름이 있음 |
| "실패하면 뭐가 와요?" | 상태코드별 실패 이유가 다 있음 |
| "이거 null 올 수 있어요?" → 앱이 터짐 😱 | null 가능 여부가 칸마다 있음 |
| 백엔드도 하루 종일 답장만 | 서로 **동시에** 개발 가능 🚀 |

### 12-2. 좋은 명세서의 6가지 조건

| # | 조건 | ❌ 나쁜 예 | ✅ 좋은 예 |
|---|---|---|---|
| 1 | **빠짐없이** | 성공 응답만 적음 | 성공 + **모든 실패** 경우 |
| 2 | **정확하게** | "id 를 보냄" | "`id` — Long, 필수, 1 이상" |
| 3 | **예시와 함께** | 필드 설명만 | 복사해서 바로 쓰는 **JSON 예시** |
| 4 | **일관되게** | API 마다 형식이 다름 | 모든 API 가 **같은 틀** |
| 5 | **최신으로** | 코드는 바뀌었는데 문서는 옛날 | 코드 바꿀 때 **같이 수정** + 변경 이력 |
| 6 | **읽기 쉽게** | 긴 문장 | **표** + 짧은 설명 |

### 12-3. API 하나에 꼭 들어가야 하는 7가지

```
① 이름 + 한 줄 설명      "책 일부 수정 — 보낸 필드만 수정합니다"
② Method + URL          PATCH /lesson5/books/{id}
③ 인증 필요 여부         🔒 필요 / 🔓 불필요
④ 요청 (Request)        Path / Query / Header / Body  + JSON 예시
⑤ 성공 응답              상태코드 + 필드 표 + JSON 예시
⑥ 실패 응답              상태코드별로 "언제" 나는지 + 메시지
⑦ 비고                  주의사항 (예: "PUT 은 안 보낸 값을 null 로 덮어씀")
```

### 12-4. 필드 표에 넣을 칸

| 칸 | 왜 필요해요? | 예시 |
|---|---|---|
| **이름** | 대소문자까지 정확히 | `createdAt` |
| **타입** | 문자? 숫자? 날짜? | `String`, `Long`, `Boolean`, `String (ISO-8601)` |
| **필수** | 안 보내도 되는지 (요청) | ✅ / ❌ |
| **null** | null 이 올 수 있는지 (응답) | ⭕ / ❌ |
| **설명** | 무슨 값인지 | 책 제목 |
| **제약** | 길이, 범위, 형식, 허용 값 | 1~200자, 빈칸 불가, `"A" \| "B"` |

> 💡 **null 칸이 특히 중요해요.** 클라이언트가 "항상 값이 있다" 고 믿고 개발했는데 null 이 오면 에러가 나요.
> 명세서에 ⭕ 가 있으면 처음부터 null 을 대비해서 개발할 수 있어요.

### 12-5. ✍️ 템플릿 — 그대로 복사해서 쓰세요

````markdown
### 책 일부 수정

보낸 필드만 수정합니다. 보내지 않은 필드는 그대로 유지됩니다.

| Method | URL | 인증 |
|---|---|---|
| `PATCH` | `/lesson5/books/{id}` | 🔓 |

#### Request
**Path Variable**
| 이름 | 타입 | 필수 | 설명 |
|---|---|---|---|
| `id` | Long | ✅ | 책 ID |

**Body** (모두 선택)
| 이름 | 타입 | 필수 | 설명 | 제약 |
|---|---|---|---|---|
| `title` | String | ❌ | 새 제목 | 보낸다면 빈칸 불가 |
| `author` | String | ❌ | 새 저자 | |

```json
{"author": "남궁성 (개정판)"}
```

#### Response
**✅ 200 OK**
| 이름 | 타입 | null | 설명 |
|---|---|---|---|
| `id` | Long | ❌ | 책 ID |
| `title` | String | ❌ | 제목 |
| `author` | String | ⭕ | 저자 |

```json
{"id": 1, "title": "자바의 정석", "author": "남궁성 (개정판)"}
```

**❌ 실패**
| 상태코드 | 언제 | message |
|---|---|---|
| 400 | title 을 빈칸으로 보냄 | "제목은 빈칸일 수 없습니다." |
| 404 | 해당 id 없음 | "책을 찾을 수 없습니다." |
````

### 12-6. 맨 앞 "공통 규칙" — 한 번만 쓰고 모든 API 에 적용

API 마다 반복하지 말고 명세서 **맨 앞에 한 번** 정리하세요.

| 항목 | 예시 |
|---|---|
| **Base URL** | 로컬 `http://localhost:8080` / 운영 `https://api.example.com` |
| **인증 방법** | 🔒 API 는 `Authorization: Bearer {accessToken}` |
| **공통 헤더** | POST/PUT/PATCH 는 `Content-Type: application/json` |
| **에러 응답 형식** | `{"status", "error", "message", "path"}` — 모든 API 동일 |
| **날짜 형식** | ISO-8601 `"2026-11-16T10:30:00"` + 시간대 |
| **페이지네이션** | `?page=0&size=20` — **page 는 0부터** |
| **enum 값** | `status`: `"PENDING"` \| `"APPROVED"` \| `"REJECTED"` |

> 💡 "page 는 0부터" 같은 한 줄이 프론트 개발자의 30분을 아껴줘요.

### 12-7. 🙅 자주 하는 실수 TOP 8

| 실수 | 결과 | 고치는 법 |
|---|---|---|
| 에러 응답을 안 적음 | 프론트가 에러 처리를 못 함 | **상태코드별로** 언제 나는지 적기 |
| 필드 이름 오타 | 프론트가 그대로 써서 안 됨 | **코드에서 복사**해서 붙여넣기 |
| 타입이 애매함 ("숫자") | int? double? 문자열 "1"? | `Long`, `Double`, `String` 정확히 |
| null 여부를 안 적음 | 앱에서 null 에러 | 응답 표에 **null 칸** |
| 예시가 실제와 다름 | 예시 믿고 개발 → 버그 | **실제로 요청해서 받은 응답**을 붙이기 |
| 날짜 형식을 안 적음 | `"2026-11-16"`? `1731750400`? | 형식 + 시간대 |
| enum 값 목록 누락 | 어떤 값이 올지 모름 | 가능한 값 **전부 나열** |
| 바뀐 걸 알리지 않음 | 어느 날 앱 고장 | **변경 이력** + 팀에 공유 |

### 12-8. 📜 변경 이력과 하위 호환

명세서 맨 아래에 **변경 이력**을 남기세요.

```markdown
| 날짜 | 변경 내용 | 영향 |
|---|---|---|
| 2026-11-16 | PATCH /lesson5/books/{id} 추가 | 신규 (하위 호환 ✅) |
| 2026-11-10 | 응답의 title → name 으로 이름 변경 | ⚠️ 앱 수정 필요 |
```

| ✅ 앱이 안 깨지는 변경 (하위 호환) | ⚠️ 앱이 깨지는 변경 (Breaking Change) |
|---|---|
| 응답에 **새 필드 추가** | 필드 **이름 변경 / 삭제** |
| 새 API 추가 | 필드 **타입 변경** (`Long` → `String`) |
| 선택 요청 필드 추가 | **필수** 요청 필드 추가 |
| | 주소·상태코드 변경 |

> ⚠️ 앱은 업데이트 안 한 사용자가 있어요. 깨지는 변경이 꼭 필요하면 `/api/v2/...` 로 새 버전을 만드세요.

### 12-9. 명세서는 "코드보다 먼저"

```
① 기능 정하기  →  ② 명세서 먼저 쓰기  →  ③ 프론트와 합의 ⭐  →  ④ 백엔드·프론트 동시 개발  →  ⑤ 실제 응답으로 예시 갱신
```
다 만든 뒤에 "필드 이름 바꿔주세요" 하면 **양쪽 다** 고쳐야 해요. ③ 에서 고치는 게 가장 싸요.

### 12-10. 어디에 쓰나요?

| 도구 | 장점 | 추천 상황 |
|---|---|---|
| **Markdown (GitHub)** | 코드와 같이 관리, 변경 이력 자동 | 작은 팀, 학습 (← 이 프로젝트) |
| **Notion** | 쓰기·공유가 쉬움 | 학교·동아리 프로젝트 |
| **Swagger (springdoc-openapi)** | **코드에서 자동 생성**, 웹에서 바로 테스트 | 실무에서 가장 많이 씀 |
| **Spring REST Docs** | 테스트를 통과해야 문서가 생겨서 항상 정확 | 정확성이 중요한 팀 |

### 12-11. ✅ 명세서 체크리스트 — API 하나 쓸 때마다

- [ ] Method 와 URL 이 정확한가?
- [ ] 인증 필요 여부를 적었나?
- [ ] 요청 필드마다 **타입 / 필수 / 제약** 이 있나?
- [ ] 응답 필드마다 **타입 / null 가능 여부** 가 있나?
- [ ] 요청·응답 **JSON 예시**가 있고, **실제 응답과 같은가?**
- [ ] 성공 상태코드가 맞나? (생성 201, 삭제 204)
- [ ] **실패 상태코드별로** 언제 나는지 적었나?
- [ ] 날짜, enum, 페이지 규칙을 적었나?
- [ ] 변경 이력에 기록했나?
