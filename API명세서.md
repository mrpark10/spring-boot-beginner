# 📄 API 명세서 — spring-demo

> 이 문서는 [12. API 명세서 잘 쓰는 법](백엔드기초/12-API명세서작성법.md) 의 **실제 예시**예요.
> 응답 예시는 모두 서버에 실제로 요청해서 받은 값입니다.

## 📑 목차
- [공통 규칙](#공통-규칙)
- [API 한눈에 보기](#api-한눈에-보기)
- [1강 — 기본](#1강--기본)
- [2강 — JSON](#2강--json)
- [3강 — BMI](#3강--bmi)
- [4강 — 할 일 (Todo)](#4강--할-일-todo)
- [5강 — 책 (Book)](#5강--책-book)
- [변경 이력](#변경-이력)

---

## 공통 규칙

### Base URL
| 환경 | 주소 |
|---|---|
| 로컬 | `http://localhost:8080` |

### 인증
현재 모든 API 는 🔓 **인증 불필요**합니다.

### 공통 헤더
`POST` / `PUT` / `PATCH` 요청은 본문이 JSON 이므로 아래 헤더가 **필수**입니다. 빠지면 `415` 가 응답됩니다.
```
Content-Type: application/json
```

### 데이터 저장
4강·5강 데이터는 **서버 메모리**에 저장됩니다. 서버를 재시작하면 모두 사라지고 id 는 1부터 다시 시작합니다.

### 에러 응답 형식
스프링 기본 에러 형식을 사용합니다. (스택트레이스는 숨김 처리)
```json
{
  "timestamp": "2026-11-16T13:34:31.976Z",
  "status": 404,
  "error": "Not Found",
  "message": "책을 찾을 수 없습니다.",
  "path": "/lesson5/books/9"
}
```
| 필드 | 타입 | 설명 |
|---|---|---|
| `timestamp` | String (ISO-8601, UTC) | 에러 발생 시각 |
| `status` | Integer | HTTP 상태코드 |
| `error` | String | 상태코드 이름 |
| `message` | String | 에러 이유 (사용자에게 보여줄 수 있는 문장) |
| `path` | String | 요청한 경로 |

> ⚠️ **예외**: 4강 API 의 `404` 는 **본문 없이** 상태코드만 옵니다. 3강 BMI 의 `400` 은 `{"error": "..."}` 형식입니다.

### 공통 에러 (모든 API)
| 상태코드 | 언제 |
|---|---|
| `400` | JSON 문법 오류, 숫자 자리에 글자(`/todos/abc`), 필수 쿼리 파라미터 누락 |
| `404` | 존재하지 않는 주소 |
| `405` | 주소는 있지만 지원하지 않는 메서드 |
| `415` | `Content-Type: application/json` 누락 |
| `500` | 서버 내부 오류 |

---

## API 한눈에 보기

| 강 | Method | URL | 설명 | 성공 |
|---|---|---|---|---|
| - | GET | `/hello` | 인사 | 200 |
| 1 | GET | `/lesson1/hello` | 인사 | 200 |
| 1 | GET | `/lesson1/users/{name}` | 이름 페이지 | 200 |
| 1 | GET | `/lesson1/search` | 검색 | 200 |
| 2 | GET | `/lesson2/student` | 학생 1명 | 200 |
| 2 | GET | `/lesson2/students` | 학생 목록 | 200 |
| 2 | GET | `/lesson2/status` | 서버 상태 | 200 |
| 3 | GET | `/lesson3/bmi` | BMI 계산 | 200 |
| 4 | POST | `/lesson4/todos` | 할 일 생성 | 200 |
| 4 | GET | `/lesson4/todos` | 할 일 목록 | 200 |
| 4 | GET | `/lesson4/todos/{id}` | 할 일 단건 | 200 |
| 4 | PUT | `/lesson4/todos/{id}` | 할 일 전체 수정 | 200 |
| 4 | PATCH | `/lesson4/todos/{id}` | 할 일 일부 수정 | 200 |
| 4 | DELETE | `/lesson4/todos/{id}` | 할 일 삭제 | 204 |
| 5 | POST | `/lesson5/books` | 책 생성 | **201** |
| 5 | GET | `/lesson5/books` | 책 목록 | 200 |
| 5 | GET | `/lesson5/books/{id}` | 책 단건 | 200 |
| 5 | PATCH | `/lesson5/books/{id}` | 책 일부 수정 | 200 |
| 5 | DELETE | `/lesson5/books/{id}` | 책 삭제 | 204 |

---

## 1강 — 기본

### 이름 페이지
| Method | URL | 인증 |
|---|---|---|
| `GET` | `/lesson1/users/{name}` | 🔓 |

**Path Variable**
| 이름 | 타입 | 필수 | 설명 |
|---|---|---|---|
| `name` | String | ✅ | 사용자 이름 |

**✅ 200 OK** — `text/plain`
```
철수님의 페이지입니다.
```

### 검색
| Method | URL | 인증 |
|---|---|---|
| `GET` | `/lesson1/search` | 🔓 |

**Query Parameter**
| 이름 | 타입 | 필수 | 기본값 | 설명 |
|---|---|---|---|---|
| `keyword` | String | ✅ | - | 검색어 |
| `page` | Integer | ❌ | `1` | 페이지 번호 |

**요청 예시**: `GET /lesson1/search?keyword=스프링&page=2`

**✅ 200 OK** — `text/plain`
```
'스프링' 검색 결과 2페이지
```

**❌ 실패**
| 상태코드 | 언제 |
|---|---|
| 400 | `keyword` 누락, `page` 가 숫자가 아님 |

---

## 2강 — JSON

### 학생 1명
| Method | URL | 인증 |
|---|---|---|
| `GET` | `/lesson2/student` | 🔓 |

**✅ 200 OK**
| 필드 | 타입 | null | 설명 |
|---|---|---|---|
| `name` | String | ❌ | 이름 |
| `school` | String | ❌ | 학교 |
| `grade` | Integer | ❌ | 학년 |

```json
{"name": "박준호", "school": "대덕소프트웨어마이스터고", "grade": 1}
```

### 학생 목록
| Method | URL | 인증 |
|---|---|---|
| `GET` | `/lesson2/students` | 🔓 |

**✅ 200 OK** — 위 학생 객체의 **배열**
```json
[
  {"name": "김철수", "school": "대마고", "grade": 1},
  {"name": "이영희", "school": "대마고", "grade": 2},
  {"name": "박민수", "school": "대마고", "grade": 3}
]
```

---

## 3강 — BMI

### BMI 계산
| Method | URL | 인증 |
|---|---|---|
| `GET` | `/lesson3/bmi` | 🔓 |

**Query Parameter**
| 이름 | 타입 | 필수 | 설명 | 제약 |
|---|---|---|---|---|
| `height` | Double | ✅ | 키 (cm) | 0 보다 커야 함 |
| `weight` | Double | ✅ | 몸무게 (kg) | 0 보다 커야 함 |

**요청 예시**: `GET /lesson3/bmi?height=175&weight=70`

**✅ 200 OK**
| 필드 | 타입 | null | 설명 |
|---|---|---|---|
| `bmi` | Double | ❌ | BMI (소수점 첫째 자리) |
| `level` | String | ❌ | `"저체중"` \| `"정상"` \| `"과체중"` \| `"비만"` |

```json
{"bmi": 22.9, "level": "정상"}
```

| `level` | BMI 범위 |
|---|---|
| 저체중 | 18.5 미만 |
| 정상 | 18.5 이상 23 미만 |
| 과체중 | 23 이상 25 미만 |
| 비만 | 25 이상 |

**❌ 400 Bad Request** — ⚠️ 이 API 만 에러 형식이 다릅니다
```json
{"error": "키와 몸무게는 0보다 커야 합니다."}
```
| 언제 |
|---|
| `height` 또는 `weight` 가 0 이하 |
| `height` 또는 `weight` 누락 / 숫자가 아님 (이 경우는 공통 에러 형식) |

---

## 4강 — 할 일 (Todo)

### Todo 객체
| 필드 | 타입 | null | 설명 |
|---|---|---|---|
| `id` | Long | ❌ | 할 일 ID (서버가 1부터 자동 부여) |
| `title` | String | ⭕ | 제목 (PUT 으로 비우면 null 가능) |
| `done` | Boolean | ❌ | 완료 여부 |

---

### 할 일 생성
| Method | URL | 인증 |
|---|---|---|
| `POST` | `/lesson4/todos` | 🔓 |

**Body**
| 필드 | 타입 | 필수 | 설명 |
|---|---|---|---|
| `title` | String | ❌ | 제목 |
| `done` | Boolean | ✅ | 완료 여부 — **누락 시 400** |

```json
{"title": "스프링 공부하기", "done": false}
```

**✅ 200 OK** — 생성된 Todo
```json
{"id": 1, "title": "스프링 공부하기", "done": false}
```
> 💡 REST 규칙상 생성은 `201` 이 더 알맞습니다. (5강 책 생성은 201 로 구현됨)

---

### 할 일 목록
| Method | URL | 인증 |
|---|---|---|
| `GET` | `/lesson4/todos` | 🔓 |

**✅ 200 OK** — Todo 배열 (없으면 `[]`)
```json
[{"id": 1, "title": "스프링 공부하기", "done": true}]
```

---

### 할 일 단건 조회
| Method | URL | 인증 |
|---|---|---|
| `GET` | `/lesson4/todos/{id}` | 🔓 |

**Path Variable**: `id` (Long, 필수)

**✅ 200 OK** — Todo

**❌ 실패**
| 상태코드 | 언제 | 본문 |
|---|---|---|
| 404 | 해당 id 없음 | **없음** |

---

### 할 일 전체 수정 (PUT)
| Method | URL | 인증 |
|---|---|---|
| `PUT` | `/lesson4/todos/{id}` | 🔓 |

> ⚠️ **전체 교체**입니다. 보내지 않은 `title` 은 **null 로 덮어써집니다.**

**Body**
| 필드 | 타입 | 필수 | 설명 |
|---|---|---|---|
| `title` | String | ❌ | 새 제목 — **안 보내면 null 이 됨** |
| `done` | Boolean | ✅ | 완료 여부 — **누락 시 400** |

**실제 동작**
| 요청 본문 | 결과 |
|---|---|
| `{"title": "새 제목", "done": true}` | `200` 둘 다 변경 |
| `{"done": true}` | `200` `{"id":2, "title": null, "done": true}` ← title 사라짐 |
| `{"title": "새 제목"}` | `400` `"Cannot map null into type boolean"` |

**❌ 실패**
| 상태코드 | 언제 |
|---|---|
| 400 | `done` 누락 |
| 404 | 해당 id 없음 (본문 없음) |

---

### 할 일 일부 수정 (PATCH)
| Method | URL | 인증 |
|---|---|---|
| `PATCH` | `/lesson4/todos/{id}` | 🔓 |

보낸 필드만 수정하고, **보내지 않은 필드는 그대로** 유지합니다.

**Body** (모두 선택)
| 필드 | 타입 | 필수 | 설명 |
|---|---|---|---|
| `title` | String | ❌ | 새 제목 |
| `done` | Boolean | ❌ | 완료 여부 |

**요청 예시** — 1번이 `{"title":"스프링 공부하기","done":true}` 인 상태에서
```json
{"title": "스프링 복습하기"}
```

**✅ 200 OK**
```json
{"id": 1, "title": "스프링 복습하기", "done": true}
```

**❌ 실패**
| 상태코드 | 언제 |
|---|---|
| 404 | 해당 id 없음 (본문 없음) |

---

### 할 일 삭제
| Method | URL | 인증 |
|---|---|---|
| `DELETE` | `/lesson4/todos/{id}` | 🔓 |

**✅ 204 No Content** — 본문 없음

**❌ 실패**
| 상태코드 | 언제 |
|---|---|
| 404 | 해당 id 없음 (본문 없음) |

---

## 5강 — 책 (Book)

### Book 객체
| 필드 | 타입 | null | 설명 |
|---|---|---|---|
| `id` | Long | ❌ | 책 ID (서버가 1부터 자동 부여) |
| `title` | String | ❌ | 제목 |
| `author` | String | ⭕ | 저자 |

---

### 책 생성
| Method | URL | 인증 |
|---|---|---|
| `POST` | `/lesson5/books` | 🔓 |

**Body**
| 필드 | 타입 | 필수 | 설명 | 제약 |
|---|---|---|---|---|
| `title` | String | ✅ | 제목 | 빈칸·공백 불가 |
| `author` | String | ❌ | 저자 | |

```json
{"title": "자바의 정석", "author": "남궁성"}
```

**✅ 201 Created**
```json
{"id": 1, "title": "자바의 정석", "author": "남궁성"}
```

**❌ 실패**
| 상태코드 | 언제 | message |
|---|---|---|
| 400 | `title` 누락 / 빈칸 | `"제목은 필수입니다."` |

---

### 책 목록
| Method | URL | 인증 |
|---|---|---|
| `GET` | `/lesson5/books` | 🔓 |

**✅ 200 OK** — Book 배열 (없으면 `[]`)

---

### 책 단건 조회
| Method | URL | 인증 |
|---|---|---|
| `GET` | `/lesson5/books/{id}` | 🔓 |

**✅ 200 OK** — Book

**❌ 실패**
| 상태코드 | 언제 | message |
|---|---|---|
| 404 | 해당 id 없음 | `"책을 찾을 수 없습니다."` |

---

### 책 일부 수정 (PATCH)
| Method | URL | 인증 |
|---|---|---|
| `PATCH` | `/lesson5/books/{id}` | 🔓 |

보낸 필드만 수정합니다.

**Body** (모두 선택)
| 필드 | 타입 | 필수 | 설명 | 제약 |
|---|---|---|---|---|
| `title` | String | ❌ | 새 제목 | **보낸다면** 빈칸 불가 |
| `author` | String | ❌ | 새 저자 | |

```json
{"author": "남궁성 (개정판)"}
```

**✅ 200 OK**
```json
{"id": 1, "title": "자바의 정석", "author": "남궁성 (개정판)"}
```

**❌ 실패**
| 상태코드 | 언제 | message |
|---|---|---|
| 400 | `title` 을 빈칸(`""`)으로 보냄 | `"제목은 빈칸일 수 없습니다."` |
| 404 | 해당 id 없음 | `"책을 찾을 수 없습니다."` |

---

### 책 삭제
| Method | URL | 인증 |
|---|---|---|
| `DELETE` | `/lesson5/books/{id}` | 🔓 |

**✅ 204 No Content** — 본문 없음

**❌ 실패**
| 상태코드 | 언제 | message |
|---|---|---|
| 404 | 해당 id 없음 | `"책을 찾을 수 없습니다."` |

---

## 변경 이력
| 날짜 | 변경 내용 | 영향 |
|---|---|---|
| 2026-11-16 | `PATCH /lesson4/todos/{id}`, `PATCH /lesson5/books/{id}` 추가 | 신규 (하위 호환 ✅) |
| 2026-11-16 | 1~5강 API 최초 작성 | 신규 |
