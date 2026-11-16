# 03. REST API 설계 — 주소를 "잘" 만드는 규칙

## 🎯 이 문서를 읽으면
- 좋은 API 주소와 나쁜 주소를 구분할 수 있어요
- 프론트 개발자가 **안 물어봐도 쓸 수 있는** API 를 만들 수 있어요

---

## 1. REST 가 뭐예요?

**"주소는 '무엇(명사)'을, HTTP 메서드는 '어떻게(동사)'를 나타내자"** 는 설계 약속이에요.

```
❌ 동사를 주소에 넣음                  ✅ REST 스타일
GET  /getUsers                       GET    /users
POST /createUser                     POST   /users
POST /updateUser?id=3                PUT    /users/3
GET  /deleteUser?id=3                DELETE /users/3
```

📚 **비유**: 도서관에서 "책" 이라는 **장소(주소)** 는 하나고, 거기서 **빌리기/반납/검색(메서드)** 을 하는 거예요.
"책빌리는곳", "책반납하는곳", "책검색하는곳" 을 따로 만들지 않아요.

> 💡 이렇게 규칙을 지키면, 프론트 개발자가 `/users` 만 보고도
> "아 GET 하면 목록, POST 하면 생성이겠구나" 하고 **문서 안 봐도 짐작**할 수 있어요.

---

## 2. 주소(URI) 짓는 규칙

### 규칙 1. 명사, 복수형
```
✅ /users        /posts        /books
❌ /user         /getPost      /bookList
```

### 규칙 2. 계층 관계는 `/` 로
```
GET /users/3/posts          → 3번 유저의 게시글 목록
GET /posts/10/comments      → 10번 게시글의 댓글 목록
POST /posts/10/comments     → 10번 게시글에 댓글 달기
```
> ⚠️ 너무 깊게 하지 마세요. `/schools/1/classes/2/students/3/scores` ❌
> 2단계 정도까지만. 그 이상은 `/scores?studentId=3` 처럼 쿼리로.

### 규칙 3. 소문자 + 하이픈(-)
```
✅ /check-in-records
❌ /checkInRecords    /check_in_records    /CheckInRecords
```

### 규칙 4. 필터·정렬·페이지는 쿼리 스트링으로
```
GET /posts?category=notice          ← 필터
GET /posts?sort=createdAt,desc      ← 정렬
GET /posts?page=0&size=20           ← 페이지
GET /posts?keyword=스프링            ← 검색
```

### 규칙 5. 파일 확장자, 마지막 `/` 넣지 않기
```
❌ /users.json      /users/
✅ /users
```

### 🤔 CRUD 로 표현이 안 되는 동작은?
"로그인", "결제", "좋아요" 같은 건 억지로 명사로 만들거나, 예외적으로 동사를 써요.
```
POST /auth/login             ← 로그인 (흔히 쓰는 예외)
POST /auth/logout
POST /posts/3/likes          ← 좋아요 "생성"
DELETE /posts/3/likes        ← 좋아요 "취소"
POST /orders/5/cancel        ← 주문 취소 (동작이 복잡할 때)
```

---

## 3. 메서드 + 상태코드 조합표

| 동작 | 메서드 + 주소 | 성공 | 대표 실패 |
|---|---|---|---|
| 목록 조회 | `GET /posts` | 200 + 배열 | - |
| 하나 조회 | `GET /posts/1` | 200 + 객체 | 404 |
| 생성 | `POST /posts` | **201** + 생성된 객체 | 400, 409 |
| 전체 수정 | `PUT /posts/1` | 200 + 객체 | 400, 404 |
| 일부 수정 | `PATCH /posts/1` | 200 + 객체 | 400, 404 |
| 삭제 | `DELETE /posts/1` | **204** (본문 없음) | 404 |
| 로그인 안 함 | (아무거나) | - | **401** |
| 남의 글 수정 | `PUT /posts/1` | - | **403** |

> ❌ **모든 응답을 200 으로 보내고 본문에 `{"success": false}` 넣기** — 흔하지만 안 좋은 습관이에요.
> 상태코드를 제대로 쓰면 프론트에서 `statusCode` 하나로 분기할 수 있어요.

---

## 4. 응답 형식 통일하기

### 성공 응답
```json
// 단건
{"id": 1, "title": "공지사항", "createdAt": "2026-11-16T10:00:00"}

// 목록 + 페이지 정보
{
  "content": [ {...}, {...} ],
  "page": 0,
  "size": 20,
  "totalElements": 135,
  "totalPages": 7
}
```

### 에러 응답 — **모든 API 가 같은 모양**이어야 해요
```json
{
  "status": 400,
  "code": "INVALID_INPUT",
  "message": "제목은 필수입니다.",
  "errors": [
    {"field": "title", "reason": "비어 있을 수 없습니다"}
  ]
}
```
> 💡 `code` 를 두면 프론트가 메시지 문장이 바뀌어도 `code` 로 분기할 수 있어요.
> 👉 만드는 법은 [08. 예외 처리와 검증](08-예외처리와검증.md)

### 이름 짓기
- JSON 키는 **camelCase** 가 자바 필드 이름과 그대로 맞아서 편해요: `createdAt`, `userId` (snake_case 를 쓰는 팀도 있으니 **팀 규칙을 하나로 통일**)
- 날짜는 **ISO-8601** 문자열: `"2026-11-16T10:00:00"` (또는 `+09:00` 붙이기)
- 불리언은 `is`/`has` 없이 형용사로도 OK: `"done": true`, `"active": false`

---

## 5. 페이지네이션 — 데이터가 10만 개라면?

`GET /posts` 로 10만 개를 한 번에 주면 서버도 앱도 터져요. 💥 **나눠서** 줘야 해요.

| 방식 | 요청 예시 | 장점 | 단점 |
|---|---|---|---|
| **오프셋** | `?page=3&size=20` | 쉬움, "몇 페이지" 이동 가능 | 뒤로 갈수록 느림, 중간에 글 추가되면 중복/누락 |
| **커서** | `?cursor=1523&size=20` | 빠름, 무한스크롤에 딱 | 특정 페이지로 점프 불가 |

> 💡 게시판(페이지 번호) → 오프셋 / 인스타 피드(무한스크롤) → 커서

---

## 6. 버전 관리

앱은 업데이트 안 한 사람이 있어서, API 를 바꾸면 **옛날 앱이 고장** 나요.
```
/api/v1/users     ← 옛날 앱
/api/v2/users     ← 새 앱 (응답 형식 변경)
```
처음부터 `/api/v1` 을 붙여두면 나중에 편해요.

---

## 7. 🧪 연습 — 이 API 들을 고쳐보세요

| ❌ 나쁜 예 | ✅ 고친 모습 |
|---|---|
| `GET /getAllStudents` | `GET /students` |
| `POST /student/delete?id=5` | `DELETE /students/5` |
| `GET /students/5/getScores` | `GET /students/5/scores` |
| `POST /students/updateName` | `PATCH /students/{id}` + `{"name": "..."}` |
| `GET /searchStudent?name=철수` | `GET /students?name=철수` |
| 생성 성공 시 `200` | `201 Created` |
| 없는 학생 조회 시 `200 {"error":"없음"}` | `404` + 에러 응답 |

---

## 8. API 문서화

프론트 개발자에게 "이 API 어떻게 써요?" 를 알려주는 문서가 필요해요.
- **Swagger (springdoc-openapi)**: 코드에서 자동으로 문서 웹페이지를 만들어 줘요. 가장 많이 씀
- **Spring REST Docs**: 테스트 코드를 기반으로 문서 생성
- **Notion / 표**: 작은 팀에서 많이 씀

---

## ✅ 정리
- 주소 = **명사 복수형**, 동작 = **HTTP 메서드**
- 소문자 + 하이픈, 필터/정렬/페이지는 **쿼리**
- 상태코드를 **제대로**: 생성 201, 삭제 204, 없음 404
- 에러 응답은 **모든 API 에서 같은 모양**
- 목록은 **페이지네이션**, 처음부터 `/api/v1`

---

👈 이전: [02. HTTP](02-HTTP.md) · 👉 다음: [04. 데이터베이스와 SQL](04-데이터베이스와SQL.md)
