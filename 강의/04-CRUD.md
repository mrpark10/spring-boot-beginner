# 4강. CRUD — 만들고, 보고, 고치고, 지우기 ⭐

📄 **예제 파일** (lesson4 폴더)
- `Todo.java` — 할 일 데이터
- `TodoRequest.java` — 손님이 보내는 주문서
- `Lesson4Controller.java` — 주문 받는 직원

## 🎯 이번 시간 목표
- **서버에 데이터를 저장**하고 꺼내 쓰기
- 세상 거의 모든 앱의 기본, **CRUD** 익히기

---

## 1. CRUD가 뭐예요?

인스타그램 게시글을 생각해 보세요.

| 글자 | 뜻 | 인스타에서 | HTTP 방식 |
|---|---|---|---|
| **C**reate | 만들기 | 게시글 올리기 | **POST** |
| **R**ead | 읽기 | 피드 보기 | **GET** |
| **U**pdate | 고치기 | 게시글 수정 | **PUT** (전체) / **PATCH** (일부) |
| **D**elete | 지우기 | 게시글 삭제 | **DELETE** |

**거의 모든 앱 기능이 이 4개의 조합**이에요. 이것만 알면 웬만한 서버는 만들 수 있어요!

### ⭐ 핵심 포인트
**주소는 `/todos` 하나로 똑같고, "방식(GET/POST/PUT/DELETE)"으로 무슨 일인지 구분해요.**

```
POST    /lesson4/todos      → 할 일 만들기
GET     /lesson4/todos      → 할 일 전부 보기
GET     /lesson4/todos/1    → 1번 할 일 보기
PUT     /lesson4/todos/1    → 1번 할 일 통째로 고치기
PATCH   /lesson4/todos/1    → 1번 할 일 일부만 고치기
DELETE  /lesson4/todos/1    → 1번 할 일 지우기
```

📮 **비유**: 같은 우체국 창구(`/todos`)인데, "보내기 / 찾기 / 주소변경 / 취소" 서류 종류(방식)가 다른 거예요.

---

## 2. 📄 Todo.java — 할 일 한 개

```java
@Getter
@Setter
@AllArgsConstructor
public class Todo {
    private Long id;
    private String title;
    private boolean done;
}
```

### 칸 3개
| 칸 | 뜻 | 예시 |
|---|---|---|
| `id` | **번호표** (서버가 자동으로 붙임) | 1, 2, 3... |
| `title` | 할 일 내용 | "스프링 공부하기" |
| `done` | 했는지 안 했는지 | `true` / `false` |

### 위에 붙은 스티커들 (Lombok)
원래 자바는 값을 꺼내고 바꾸려면 메서드를 **직접 잔뜩** 써야 해요.

```java
// 😩 Lombok 없으면 이걸 다 손으로 써야 해요
public Long getId() { return id; }
public String getTitle() { return title; }
public void setTitle(String title) { this.title = title; }
public boolean isDone() { return done; }
public void setDone(boolean done) { this.done = done; }
public Todo(Long id, String title, boolean done) { ... }
```

**Lombok 스티커**를 붙이면 이걸 자동으로 만들어 줘요.

| 스티커 | 자동으로 만들어 주는 것 |
|---|---|
| `@Getter` | 값 **꺼내는** 메서드 — `getTitle()`, `isDone()` |
| `@Setter` | 값 **바꾸는** 메서드 — `setTitle(...)`, `setDone(...)` |
| `@AllArgsConstructor` | 모든 칸을 한 번에 채우는 생성자 — `new Todo(1L, "공부", false)` |

> ❓ **2강처럼 record 쓰면 안 돼요?**
> record 는 **못 바꿔요.** 수정(PUT) 기능 때문에 바꿀 수 있는 일반 클래스로 만들었어요.

> ⚠️ `@Getter` 는 꼭 있어야 해요! JSON 번역가(Jackson)가 **getter 를 보고** 칸을 찾거든요.

---

## 3. 📄 TodoRequest.java — 손님이 쓰는 주문서

```java
public record TodoRequest(String title, boolean done) {
}
```

### ❓ Todo 가 있는데 왜 또 만들어요?

**`id` 가 없죠?** 이게 핵심이에요.

🎫 **비유**: 은행 번호표는 **은행이** 뽑아주지, 손님이 "저 1번 할게요" 하면 안 되잖아요.

- 손님(앱)이 보낼 수 있는 것: `title`, `done`
- 서버가 정하는 것: `id`

그래서 **손님용 주문서(TodoRequest)** 를 따로 만들었어요.

---

## 4. 📄 Lesson4Controller.java — 한 줄씩 보기

### 4-1. 저장 공간 준비

```java
private final List<Todo> todos = new ArrayList<>();
private long nextId = 1;
```

| 코드 | 쉬운 설명 |
|---|---|
| `List<Todo> todos` | 할 일들을 넣어둘 **서랍** 🗄️ |
| `new ArrayList<>()` | 빈 서랍 하나 만들기 |
| `nextId = 1` | 다음 번호표. 1번부터 시작 |

> ⚠️ **진짜 DB가 아니에요!** 서버를 끄면 서랍이 통째로 사라져요.
> (진짜 DB는 나중에 배워요. 지금은 원리만!)

---

### 4-2. [C] 만들기 — `POST`

```java
@PostMapping
public Todo create(@RequestBody TodoRequest request) {
    Todo todo = new Todo(nextId, request.title(), request.done());
    nextId++;
    todos.add(todo);
    return todo;
}
```

| 줄 | 쉬운 설명 |
|---|---|
| `@PostMapping` | **POST** 방식 주문이 오면 나! |
| `@RequestBody TodoRequest request` | 손님이 보낸 **JSON 주문서를 자바 객체로** 받기 |
| `new Todo(nextId, ...)` | 번호표 붙여서 할 일 만들기 |
| `nextId++` | 다음 번호표 준비 (1 → 2) |
| `todos.add(todo)` | 서랍에 넣기 |
| `return todo` | "이렇게 저장됐어요" 하고 **번호까지 포함해서** 돌려주기 |

#### ✨ `@RequestBody` 의 마법 (2강의 반대 방향!)
```
[손님이 보낸 JSON]              ──Jackson 번역──▶   [자바 객체]
{"title":"공부","done":false}                      TodoRequest("공부", false)
```
2강은 **자바 → JSON**, 이번엔 **JSON → 자바**예요.

> ❓ **GET 은 주소에 값을 넣었는데, POST 는?**
> POST 는 주소가 아니라 **본문(Body)** 에 데이터를 담아 보내요.
> 📮 GET = 엽서(겉에 다 보임) / POST = 봉투(안에 내용물)

---

### 4-3. [R] 전부 보기 — `GET`

```java
@GetMapping
public List<Todo> findAll() {
    return todos;
}
```
서랍째로 돌려주기. 끝! (2강에서 배운 List → JSON 배열)

---

### 4-4. [R] 하나만 보기 — `GET /{id}`

```java
@GetMapping("/{id}")
public ResponseEntity<Todo> findOne(@PathVariable Long id) {
    for (Todo todo : todos) {
        if (todo.getId().equals(id)) {
            return ResponseEntity.ok(todo);
        }
    }
    return ResponseEntity.notFound().build();
}
```

| 줄 | 쉬운 설명 |
|---|---|
| `@PathVariable Long id` | 주소의 `/1` 에서 **1** 꺼내기 (1강!) |
| `for (Todo todo : todos)` | 서랍 안을 **하나씩** 꺼내보기 |
| `if (todo.getId().equals(id))` | 번호가 같으면? |
| `return ResponseEntity.ok(todo)` | 찾았다! **200** + 그 할 일 |
| `return ResponseEntity.notFound().build()` | 끝까지 다 봤는데 없으면 **404** (3강!) |

> ⚠️ 숫자 비교인데 왜 `==` 가 아니라 `.equals()`?
> `Long`(대문자) 은 객체라서 `==` 로 비교하면 가끔 틀려요. **객체 비교는 항상 `.equals()`**!

---

### 4-5. [U] 고치기 — `PUT /{id}`

```java
@PutMapping("/{id}")
public ResponseEntity<Todo> update(@PathVariable Long id, @RequestBody TodoRequest request) {
    for (Todo todo : todos) {
        if (todo.getId().equals(id)) {
            todo.setTitle(request.title());
            todo.setDone(request.done());
            return ResponseEntity.ok(todo);
        }
    }
    return ResponseEntity.notFound().build();
}
```

"하나만 보기"랑 거의 똑같아요! 찾은 다음에 **`setXxx()` 로 내용을 바꾸는 것**만 추가됐어요.
- 몇 번을 고칠지 → 주소에서 (`@PathVariable`)
- 뭘로 고칠지 → 본문에서 (`@RequestBody`)

---

### 4-6. [U] 일부만 고치기 — `PATCH /{id}` 🆕

PUT 은 **통째로 갈아끼우기**, PATCH 는 **보낸 것만 바꾸기**예요.

👕 **비유**
- **PUT** = 옷을 **한 벌 통째로** 갈아입기. 바지를 안 챙겨오면? 바지 없이 나가요 😱
- **PATCH** = **셔츠만** 갈아입기. 바지는 그대로

#### 실제로 해보면 (1번: `{"title":"스프링 공부하기","done":true}` 상태에서)
| 요청 | 결과 |
|---|---|
| `PATCH` `{"title":"스프링 복습하기"}` | `{"title":"스프링 복습하기", "done": true}` ← done **그대로** ✅ |
| `PUT` `{"done": true}` | `{"title": null, "done": true}` ← title 이 **사라짐** 😱 |
| `PUT` `{"title":"새 제목"}` | **400 에러** (아래 설명) |

#### 📄 TodoPatchRequest.java — PATCH 전용 주문서
```java
public record TodoPatchRequest(String title, Boolean done) {
}
```
`TodoRequest` 와 딱 하나 달라요: **`boolean` → `Boolean`** (대문자!)

| 타입 | 값을 안 보내면 | PATCH 에 쓸 수 있나? |
|---|---|---|
| `boolean` (소문자) | `null` 을 못 담음 → 스프링 부트 4 는 **400 에러** | ❌ "안 보냈음" 을 표현 못 함 |
| `Boolean` (대문자) | `null` 이 들어감 | ✅ `null` = "안 보냈으니 그대로 둬" |

> 💡 그래서 위 표에서 `PUT {"title":"새 제목"}` 이 400 이었던 거예요.
> `TodoRequest` 의 `done` 은 소문자 `boolean` 이라, 안 보내면 "값이 없어요!" 하고 거절해요.

#### 컨트롤러 코드
```java
@PatchMapping("/{id}")
public ResponseEntity<Todo> patch(@PathVariable Long id, @RequestBody TodoPatchRequest request) {
    for (Todo todo : todos) {
        if (todo.getId().equals(id)) {
            if (request.title() != null) {     // 보냈을 때만
                todo.setTitle(request.title());
            }
            if (request.done() != null) {      // 보냈을 때만
                todo.setDone(request.done());
            }
            return ResponseEntity.ok(todo);
        }
    }
    return ResponseEntity.notFound().build();
}
```

| 줄 | 쉬운 설명 |
|---|---|
| `@PatchMapping("/{id}")` | **PATCH** 방식 주문 담당 |
| `if (request.title() != null)` | 제목을 **보냈으면** 바꾸고, 안 보냈으면(null) **건너뛰기** |

#### 🤔 PUT 과 PATCH, 뭘 써요?
| 상황 | 추천 |
|---|---|
| 프로필 수정 화면처럼 **모든 칸을 한 번에** 저장 | PUT |
| 체크박스 하나, 좋아요 하나처럼 **일부만** 변경 | **PATCH** |
| 실무에서 더 많이 쓰는 것 | **PATCH** (실수로 데이터 날릴 일이 적어서) |

> ⚠️ PATCH 의 한계: `null` 을 "안 보냄" 으로 쓰니까, **"값을 진짜 null 로 지우고 싶다"** 는 표현이 안 돼요.
> 그럴 땐 빈 문자열을 쓰거나, 지우기 전용 API 를 따로 만들어요. (지금은 몰라도 돼요!)

---

### 4-7. [D] 지우기 — `DELETE /{id}`

```java
@DeleteMapping("/{id}")
public ResponseEntity<Void> delete(@PathVariable Long id) {
    boolean removed = todos.removeIf(todo -> todo.getId().equals(id));
    if (removed) {
        return ResponseEntity.noContent().build();
    }
    return ResponseEntity.notFound().build();
}
```

| 줄 | 쉬운 설명 |
|---|---|
| `todos.removeIf(조건)` | 서랍에서 **조건에 맞는 걸 빼버리기**. 뺐으면 `true` |
| `todo -> todo.getId().equals(id)` | "번호가 id 랑 같은 애" 라는 조건 (람다라고 불러요, 지금은 모양만 기억!) |
| `noContent()` | **204** — "지웠어요. 돌려줄 건 없어요" |
| `ResponseEntity<Void>` | `Void` = 내용물 **없음** |

---

## 5. 🧪 실습 — requests.http 로 해보기

**POST/PUT/DELETE 는 브라우저 주소창으로 못 해요!** (주소창은 GET 만 돼요)

1. 서버 켜기 ▶
2. 프로젝트의 `requests.http` 열기
3. `4강` 부분을 **위에서부터 순서대로** ▶ 클릭

| 순서 | 요청 | 기대 결과 |
|---|---|---|
| 1 | POST 만들기 | `{"id":1, ...}` 200 |
| 2 | POST 하나 더 | `{"id":2, ...}` 200 |
| 3 | GET 전체 | 2개 목록 |
| 4 | GET 1번 | 1번만 |
| 5 | PUT 1번 | `"done": true` 로 바뀜 |
| 6 | PATCH 1번 (제목만) | 제목만 바뀌고 `done` 은 그대로 |
| 7 | PUT 2번 (done 만) | `title` 이 **null** 로 덮어써짐 |
| 8 | PUT 2번 (title 만) | **400** (`boolean` 은 null 불가) |
| 9 | DELETE 1번 | **204** |
| 10 | GET 1번 | **404** (지웠으니까!) |

> 💡 서버를 껐다 켜면 데이터가 사라져서 번호가 다시 1부터 시작해요.

---

## 6. 🔍 더 깊이

### 6-1. HTTP 메서드 5총사 한눈에
| 메서드 | CRUD | 주소 예 | 성공 코드 | 몸통(body) | 같은 요청을 두 번 보내면? |
|---|---|---|---|---|---|
| `POST` | Create | `/todos` | **201** | 있음 | 두 개 생김 ⚠️ |
| `GET` | Read | `/todos`, `/todos/1` | 200 | 없음 | 똑같음 |
| `PUT` | Update(전체) | `/todos/1` | 200 | 있음 (전부) | 똑같음 |
| `PATCH` | Update(일부) | `/todos/1` | 200 | 있음 (바꿀 것만) | 대개 똑같음 |
| `DELETE` | Delete | `/todos/1` | **204** | 없음 | 두 번째는 404 |

> 💡 "두 번 보내도 결과가 같다" 를 **멱등성** 이라고 해요. 결제 버튼을 두 번 눌렀을 때 두 번 결제되면 안 되겠죠? POST 는 멱등하지 않아서 조심해야 해요.

### 6-2. 주소 설계 규칙 (REST 스타일)
| ❌ 이렇게 말고 | ✅ 이렇게 |
|---|---|
| `GET /getTodos` | `GET /todos` (동작은 메서드가 말해 줘요) |
| `POST /todos/create` | `POST /todos` |
| `POST /deleteTodo?id=1` | `DELETE /todos/1` |
| `GET /todo/1` (단수) | `GET /todos/1` (복수형 명사) |

→ 주소는 **명사(무엇)**, 동작은 **HTTP 메서드(어떻게)**. 더 자세한 건 [백엔드기초 03. REST API 설계](../백엔드기초/03-REST-API설계.md)

### 6-3. 이 코드의 숨은 문제 3가지 (그래서 다음 강의들이 있어요)
| 문제 | 무슨 일이? | 해결하는 강의 |
|---|---|---|
| 서버를 끄면 데이터가 사라져요 | `List` 는 메모리에만 있어요 | **8강 DB 연결** |
| 제목이 빈칸이어도 저장돼요 | 검사를 안 해요 | 5강 Service 규칙, **7강 @Valid** |
| 두 사람이 동시에 만들면 id 가 겹칠 수 있어요 | `nextId++` 는 한 번에 처리되지 않아요 | 7강 `AtomicLong`, 8강 DB 의 AUTO_INCREMENT |

### 6-4. `@RequestBody` 가 JSON 을 객체로 바꾸는 조건
- 요청 헤더에 `Content-Type: application/json` 이 있어야 해요 (없으면 **415 Unsupported Media Type**)
- JSON 칸 이름 = record 칸 이름. 다르면 그 칸은 `null`(또는 0/false) 이 돼요
- JSON 문법이 틀리면 (쉼표 빠짐 등) **400**

---

## 😱 자주 하는 실수

| 증상 | 원인 | 해결 |
|---|---|---|
| **415** Unsupported Media Type | `Content-Type: application/json` 헤더 빠짐 | `requests.http` 에 헤더 줄 추가 |
| **405** Method Not Allowed | 주소는 맞는데 메서드가 틀림 (GET 주소에 POST) | `@PostMapping` 등 확인 |
| 보낸 값이 전부 `null` | `@RequestBody` 를 빼먹음 / JSON 칸 이름 오타 | 매개변수 앞에 `@RequestBody`, 이름 맞추기 |
| `id` 를 `Long` 으로 비교했는데 못 찾음 | `todo.getId() == id` 로 비교 | **`equals`** 로 비교 (자바기초 13장 — `Long` 은 객체!) |
| PUT 했더니 안 보낸 칸이 사라짐 | PUT 은 "전체 교체" | 일부만 바꿀 땐 PATCH |
| 반복문 안에서 `remove` 하다가 에러 | `ConcurrentModificationException` | `removeIf` 사용 (자바기초 15장) |

---

## ✏️ 연습 문제 (= 방명록 과제!)

> 📝 **과제 파일**: `src/main/java/com/example/demo/homework/hw4/Hw4GuestbookController.java` 에 빈칸이 준비돼 있어요. 문제와 주소(`/lessonN` 대신 `/hwN`)는 파일 맨 위에 적혀 있어요. 풀고 나서 `./gradlew homework -Phw=4` 로 채점! ([과제 하는 법](../과제하는법.md))

**1.** 이 Todo 코드를 **보면서** 방명록을 만들어 보세요.
- `Guestbook` (id, name, message)
- `GuestbookRequest` (name, message)
- `GuestbookController` — `/guestbook` 주소로 CRUD 전부

<details>
<summary>정답 보기</summary>

```java
// Guestbook.java
@Getter
@Setter
@AllArgsConstructor
public class Guestbook {
    private Long id;
    private String name;
    private String message;
}

// GuestbookRequest.java
public record GuestbookRequest(String name, String message) {
}

// GuestbookController.java
@RestController
@RequestMapping("/guestbook")
public class GuestbookController {

    private final List<Guestbook> entries = new ArrayList<>();
    private long nextId = 1;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Guestbook create(@RequestBody GuestbookRequest request) {
        Guestbook entry = new Guestbook(nextId++, request.name(), request.message());
        entries.add(entry);
        return entry;
    }

    @GetMapping
    public List<Guestbook> findAll() {
        return entries;
    }

    @GetMapping("/{id}")
    public ResponseEntity<Guestbook> findOne(@PathVariable Long id) {
        return entries.stream()
                .filter(e -> e.getId().equals(id))
                .findFirst()
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}")
    public ResponseEntity<Guestbook> update(@PathVariable Long id, @RequestBody GuestbookRequest request) {
        for (Guestbook e : entries) {
            if (e.getId().equals(id)) {
                e.setName(request.name());
                e.setMessage(request.message());
                return ResponseEntity.ok(e);
            }
        }
        return ResponseEntity.notFound().build();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        return entries.removeIf(e -> e.getId().equals(id))
                ? ResponseEntity.noContent().build()
                : ResponseEntity.notFound().build();
    }
}
```
`findOne` 은 스트림 + Optional 로 짧게 써 봤어요 (자바기초 20·21장). 반복문 버전도 정답이에요.
</details>

**2.** `GET /lesson4/todos?done=true` 처럼 **완료된 것만** 거르는 기능을 `findAll` 에 추가하세요. (`done` 을 안 보내면 전부)

<details>
<summary>정답 보기</summary>

```java
@GetMapping
public List<Todo> findAll(@RequestParam(required = false) Boolean done) {
    if (done == null) {
        return todos;
    }
    return todos.stream()
            .filter(todo -> todo.isDone() == done)
            .toList();
}
```
`boolean` 은 `null` 이 될 수 없어서 "안 보냄" 을 표현하려고 **`Boolean`** 을 썼어요.
</details>

**3.** `DELETE /lesson4/todos` (id 없음) 로 **완료된 할 일만 한꺼번에** 지우고, 지운 개수를 `{"deleted": 2}` 로 돌려주세요.

<details>
<summary>정답 보기</summary>

```java
@DeleteMapping
public Map<String, Integer> deleteDone() {
    int before = todos.size();
    todos.removeIf(Todo::isDone);
    return Map.of("deleted", before - todos.size());
}
```
</details>

**4.** 다음 요청의 상태코드를 맞혀 보세요. (todos 에는 1번만 있어요)
① `GET /lesson4/todos/1` ② `GET /lesson4/todos/9` ③ `DELETE /lesson4/todos/1` ④ 다시 `DELETE /lesson4/todos/1` ⑤ `POST /lesson4/todos` 를 Content-Type 없이

<details>
<summary>정답 보기</summary>

① 200 ② 404 ③ 204 ④ 404 (이미 없어요) ⑤ 415
</details>

---

## ✅ 정리
- **C**reate=POST(201) · **R**ead=GET(200) · **U**pdate=PUT/PATCH(200) · **D**elete=DELETE(204)
- `@RequestBody` = 들어온 JSON → 자바 객체 (2강의 반대 방향)
- 주소는 복수 명사(`/todos`), 동작은 HTTP 메서드로
- PUT = 전체 교체, PATCH = 보낸 칸만 (안 보낸 칸은 `null` → 그대로 두기)
- 지금 코드는 메모리 저장 → 8강에서 **진짜 DB** 로!

---

👈 이전: [3강](03-상태코드.md) · 👉 다음: [5강. 역할 나누기](05-역할나누기.md)
