# 🌱 왕초보 스프링 부트 입문

macOS 에서 **설치 → 프로젝트 생성 → 첫 API → CRUD → 계층 구조** 까지
처음부터 끝까지 따라 할 수 있도록 정리한 학습용 프로젝트입니다.

> 📚 **두 갈래로 공부해요**
> - [`강의/`](강의/00-시작하기.md) — 스프링 부트 **사용법** (코드와 함께, 1~5강)
> - [`백엔드기초/`](백엔드기초/00-로드맵.md) — 언어와 상관없이 백엔드 개발자가 알아야 할 **기초 지식** (HTTP, DB, 인증, 보안, 배포 등 11개 주제)

| 항목 | 버전 |
|---|---|
| Java | 21 (OpenJDK, Homebrew) |
| Spring Boot | 4.1.2 |
| 빌드 도구 | Gradle (Groovy) |
| IDE | IntelliJ IDEA 2026.2 |
| OS | macOS (Apple Silicon) |

---

## 📑 목차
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
├── scripts/
│   └── setup-macos.sh            ← 🛠️ 개발 환경 자동 설치
├── 강의/                          ← 📚 강의 문서 (순서대로 읽기)
│   ├── 00-시작하기.md
│   ├── 01-주문받기.md
│   ├── 02-JSON응답.md
│   ├── 03-상태코드.md
│   ├── 04-CRUD.md
│   ├── 05-역할나누기.md
│   └── 99-용어사전.md
├── 백엔드기초/                     ← 📘 백엔드 기초 지식 (00-로드맵부터)
│   ├── 00-로드맵.md
│   ├── 01-인터넷과네트워크.md  ~  11-배포기초.md
└── src/main/
    ├── java/com/example/demo/
    │   ├── DemoApplication.java  ← 🔑 서버 시작점
    │   ├── HelloController.java  ← 첫 예제
    │   ├── lesson1/              ← 1강 코드
    │   ├── lesson2/              ← 2강 코드
    │   ├── lesson3/              ← 3강 코드
    │   ├── lesson4/              ← 4강 코드
    │   └── lesson5/              ← 5강 코드
    └── resources/
        └── application.properties ← ⚙️ 서버 설정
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
| - | [용어 사전](강의/99-용어사전.md) | - | 모르는 단어 찾아보기 |

### 강의별 핵심 한 줄
- **1강** — 주소를 치면 메서드가 실행되고, `return` 한 값이 화면에 나온다
- **2강** — 객체를 `return` 하면 스프링이 알아서 JSON 으로 바꿔준다
- **3강** — 응답에는 상태코드가 같이 가고, `ResponseEntity` 로 직접 정할 수 있다
- **4강** — 주소는 하나, **HTTP 방식(GET/POST/PUT/DELETE)** 으로 동작을 구분한다
- **5강** — 역할을 나누고, 필요한 객체는 `new` 대신 **스프링이 넣어준다**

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
| 4 | PUT | `/lesson4/todos/{id}` | 수정 | 200 / 404 |
| 4 | DELETE | `/lesson4/todos/{id}` | 삭제 | 204 / 404 |
| 5 | POST | `/lesson5/books` | 책 만들기 | 201 / 400 (제목 없음) |
| 5 | GET | `/lesson5/books` | 전체 조회 | `[...]` |
| 5 | GET | `/lesson5/books/{id}` | 하나 조회 | 200 / 404 |
| 5 | DELETE | `/lesson5/books/{id}` | 삭제 | 204 / 404 |

> ⚠️ 4~5강은 DB 없이 메모리(List)에 저장해요. **서버를 끄면 데이터가 사라집니다.**

---

## 9. 과제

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
| 안전 | 06 | [인증과 인가](백엔드기초/06-인증과인가.md) | 401 vs 403, 세션 vs **JWT**, Access/Refresh 토큰, **BCrypt**, Spring Security |
| | 07 | [보안 기초](백엔드기초/07-보안기초.md) | HTTPS, SQL 인젝션, XSS, CSRF, **CORS**, 비밀키 관리, IDOR |
| | 08 | [예외 처리와 검증](백엔드기초/08-예외처리와검증.md) | `@Valid`, 검증 어노테이션, 커스텀 예외, `@RestControllerAdvice` |
| 실무 | 09 | [테스트](백엔드기초/09-테스트.md) | 단위/통합 테스트, Given-When-Then, JUnit, AssertJ, Mockito, MockMvc |
| | 10 | [로깅과 설정](백엔드기초/10-로깅과설정.md) | `@Slf4j`, 로그 레벨, 프로필(local/prod), 설정 우선순위 |
| | 11 | [배포 기초](백엔드기초/11-배포기초.md) | jar 빌드, 클라우드 종류, **Docker**, GitHub Actions CI/CD, 운영 구조 |

> 💡 로드맵 문서 맨 아래에 **학습 체크리스트**가 있어요. 질문 13개에 말로 답할 수 있으면 기초는 끝!
