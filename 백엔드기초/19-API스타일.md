# 19. API 스타일 — REST 말고 다른 방법도 있어요

## 🎯 이 문서를 읽으면
- REST, GraphQL, gRPC, SOAP 이 **뭐가 다른지** 알아요
- 각각 **언제 쓰는지** 알아요
- **OpenAPI** 가 뭔지, 스프링에서 어떻게 만드는지 알아요

> 💡 우리가 지금까지 만든 건 전부 **REST + JSON** 이에요. 실무 API 의 대부분도 이거예요.
> 나머지는 "이런 게 있고, 이럴 때 쓴다" 정도로 알아두면 충분해요.

---

## 1. 한눈에 비교

| | **REST** ⭐ | **GraphQL** | **gRPC** | **SOAP** |
|---|---|---|---|---|
| 한 줄 요약 | 주소(자원) + 메서드 | 클라이언트가 **원하는 필드만** 요청 | **함수 호출**처럼 빠른 통신 | XML 로 된 엄격한 규약 |
| 데이터 형식 | JSON (보통) | JSON | **Protobuf** (이진, 작고 빠름) | **XML** |
| 주소 | 여러 개 (`/books`, `/users`) | **하나** (`/graphql`) | 함수 이름 | 하나 |
| 주로 누가 | 앱/웹 ↔ 서버 | 앱/웹 ↔ 서버 (화면이 복잡할 때) | **서버 ↔ 서버** | 은행, 공공기관 옛 시스템 |
| 배우기 | 쉬움 | 중간 | 중간 | 어려움 |
| 🍽️ 비유 | 정해진 **세트 메뉴** | **뷔페** — 먹고 싶은 것만 | **사내 전화** — 빠르고 짧게 | **공문서** — 양식 엄격 |

---

## 2. REST + JSON — 복습

```http
GET /books/1
→ 200 OK
{ "id": 1, "title": "자바의 정석", "author": "남궁성", "price": 30000, "publishedAt": "..." }
```
- 자원(명사) 주소 + HTTP 메서드(동사) → [03. REST API 설계](03-REST-API설계.md)
- **JSON API** = 데이터를 JSON 으로 주고받는 API. REST 와 거의 같이 쓰여요.

### REST 의 아쉬운 점 2가지
| 문제 | 예시 |
|---|---|
| **오버패칭 (Over-fetching)** — 필요 이상으로 받음 | 목록 화면엔 제목만 필요한데 `price`, `publishedAt`... 다 옴 |
| **언더패칭 (Under-fetching)** — 부족해서 여러 번 요청 | 책 + 저자 정보 + 리뷰 → `GET /books/1`, `GET /authors/3`, `GET /books/1/reviews` 3번 |

→ 이걸 해결하려고 나온 게 **GraphQL** 이에요.

---

## 3. GraphQL — 원하는 것만, 한 번에

Facebook 이 만들었어요. **클라이언트가 응답 모양을 직접 정해요.**

### 요청 (주소는 항상 `POST /graphql` 하나)
```graphql
query {
  book(id: 1) {
    title
    author {
      name
    }
    reviews(first: 2) {
      rating
    }
  }
}
```
### 응답 — 요청한 모양 그대로
```json
{
  "data": {
    "book": {
      "title": "자바의 정석",
      "author": { "name": "남궁성" },
      "reviews": [ { "rating": 5 }, { "rating": 4 } ]
    }
  }
}
```
→ 오버패칭 ❌, 요청 3번 → **1번** ✅

### 용어
| 용어 | 뜻 | REST 로 치면 |
|---|---|---|
| **Query** | 조회 | GET |
| **Mutation** | 생성·수정·삭제 | POST / PUT / PATCH / DELETE |
| **Subscription** | 실시간 구독 | WebSocket |
| **Schema** | 어떤 타입·필드가 있는지 정의 | API 명세서 |

### 👍 👎
| 👍 장점 | 👎 단점 |
|---|---|
| 필요한 것만 → 모바일 데이터 절약 | **HTTP 캐싱 어려움** (항상 POST 하나) |
| 화면이 바뀌어도 서버 수정 없이 필드만 바꿈 | 깊은 중첩 요청으로 서버 부하 (악성 쿼리 제한 필요) |
| 스키마가 곧 문서 | 에러도 **200 OK** 로 오는 경우가 많아 헷갈림 |
| | 서버 구현이 더 복잡, N+1 생기기 쉬움 |

> 스프링: `spring-boot-starter-graphql` (Spring for GraphQL) 로 만들 수 있어요.

---

## 4. gRPC — 서버끼리 빠르게

Google 이 만들었어요. **다른 서버의 함수를 내 함수처럼** 호출해요.

### `.proto` 파일로 약속 정하기
```protobuf
syntax = "proto3";

service BookService {
  rpc GetBook (BookRequest) returns (BookReply);
}

message BookRequest {
  int64 id = 1;
}

message BookReply {
  int64 id = 1;
  string title = 2;
}
```
→ 이 파일로 **자바, Go, Python 코드가 자동 생성**돼요. 그럼 그냥 함수처럼:
```java
BookReply reply = bookStub.getBook(BookRequest.newBuilder().setId(1).build());
```

### 왜 빨라요?
| | JSON (REST) | Protobuf (gRPC) |
|---|---|---|
| 모양 | `{"id":1,"title":"자바"}` 글자 | `08 01 12 06 ...` **이진 데이터** |
| 크기 | 큼 | **3~10배 작음** |
| 통신 | HTTP/1.1 (보통) | **HTTP/2** (한 연결로 여러 요청 동시에) |
| 스트리밍 | 어려움 | 양방향 스트리밍 기본 지원 |

### 👍 👎
| 👍 | 👎 |
|---|---|
| 빠르고 작음 | **브라우저에서 바로 못 씀** (gRPC-Web 같은 우회 필요) |
| `.proto` 로 타입이 엄격 → 실수 ↓ | 사람이 눈으로 못 읽음 (디버깅 불편) |
| 여러 언어 코드 자동 생성 | curl 로 테스트 불편 |

> 💡 그래서 **마이크로서비스 내부 통신** (주문 서버 ↔ 결제 서버) 에 많이 써요. → [23. 아키텍처 패턴](23-아키텍처패턴.md)

---

## 5. SOAP — 옛날 방식 (알아만 두기)

```xml
<soap:Envelope xmlns:soap="http://www.w3.org/2003/05/soap-envelope">
  <soap:Body>
    <GetBook>
      <Id>1</Id>
    </GetBook>
  </soap:Body>
</soap:Envelope>
```
- **XML** + 엄격한 규약(WSDL 이라는 명세 파일)
- 보안·트랜잭션 표준이 잘 정해져 있어서 **은행, 보험, 공공기관** 옛 시스템에 남아 있어요
- 새로 만들 일은 거의 없지만, **외부 기관 연동** 하다 보면 만날 수 있어요 😅

---

## 6. 그래서 뭘 써요?

```
새 서비스, 앱/웹이 쓰는 API         → REST + JSON  ⭐ (기본값)
화면이 복잡하고 클라이언트가 여러 종류  → GraphQL 고려
서버끼리 대량·고속 통신               → gRPC
옛 기관 시스템과 연동                → SOAP (어쩔 수 없이)
실시간 양방향                        → WebSocket → [21. 실시간 통신](21-실시간통신.md)
```
> 💡 하나만 고르는 게 아니라 **섞어 써요.** 외부엔 REST, 내부 서버끼리는 gRPC 처럼.

---

## 7. OpenAPI — REST API 명세의 표준 형식

### 뭐예요?
REST API 를 **기계도 읽을 수 있는 형식(YAML/JSON)** 으로 적는 **표준 규칙**이에요.
옛 이름이 **Swagger** 라서 지금도 섞어 불러요.
```yaml
openapi: 3.0.0
info:
  title: Book API
  version: 1.0.0
paths:
  /books/{id}:
    get:
      summary: 책 단건 조회
      parameters:
        - name: id
          in: path
          required: true
          schema: { type: integer }
      responses:
        '200': { description: 성공 }
        '404': { description: 책 없음 }
```

### 이걸로 뭘 할 수 있어요?
| 활용 | 설명 |
|---|---|
| **Swagger UI** | 이 파일로 **브라우저에서 API 문서 + 테스트 버튼** 자동 생성 |
| **코드 생성** | 클라이언트 코드(앱 쪽 API 호출 코드)를 자동 생성 |
| **목 서버** | 백엔드 개발 전에 가짜 서버로 프론트가 먼저 작업 |
| **검증** | 실제 응답이 명세와 같은지 테스트 |

### 스프링에서 자동으로 만들기 (springdoc)
```groovy
implementation 'org.springdoc:springdoc-openapi-starter-webmvc-ui:<스프링 부트 버전에 맞는 최신 버전>'
```
- 서버 켜고 `http://localhost:8080/swagger-ui.html` → 컨트롤러를 읽어서 문서 자동 생성 ✨
- `/v3/api-docs` → OpenAPI JSON

> 📘 명세서를 **잘** 쓰는 법은 → [12. API 명세서 작성법](12-API명세서작성법.md)

---

## ✅ 정리
- **REST + JSON** ⭐ 기본. 단점: 오버패칭 / 언더패칭
- **GraphQL** = 원하는 필드만, 주소 하나. 캐싱 어렵고 서버 복잡
- **gRPC** = Protobuf + HTTP/2, 빠름 → **서버 ↔ 서버**
- **SOAP** = XML, 옛 기관 시스템
- **OpenAPI(Swagger)** = REST 명세 표준 형식 → Swagger UI, 코드 생성

---

👈 이전: [18. DB 확장과 NoSQL](18-DB확장과NoSQL.md) · 👉 다음: [20. 웹 서버와 프록시](20-웹서버와프록시.md)
