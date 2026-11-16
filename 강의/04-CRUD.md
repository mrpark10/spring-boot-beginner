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
| **U**pdate | 고치기 | 게시글 수정 | **PUT** |
| **D**elete | 지우기 | 게시글 삭제 | **DELETE** |

**거의 모든 앱 기능이 이 4개의 조합**이에요. 이것만 알면 웬만한 서버는 만들 수 있어요!

### ⭐ 핵심 포인트
**주소는 `/todos` 하나로 똑같고, "방식(GET/POST/PUT/DELETE)"으로 무슨 일인지 구분해요.**

```
POST    /lesson4/todos      → 할 일 만들기
GET     /lesson4/todos      → 할 일 전부 보기
GET     /lesson4/todos/1    → 1번 할 일 보기
PUT     /lesson4/todos/1    → 1번 할 일 고치기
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

### 4-6. [D] 지우기 — `DELETE /{id}`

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
| 6 | DELETE 1번 | **204** |
| 7 | GET 1번 | **404** (지웠으니까!) |

> 💡 서버를 껐다 켜면 데이터가 사라져서 번호가 다시 1부터 시작해요.

---

## ✏️ 연습 문제 (= 방명록 과제!)
이 Todo 코드를 **보면서** 방명록을 만들어 보세요.
- `Guestbook` (id, name, message)
- `GuestbookRequest` (name, message)
- `GuestbookController` — `/guestbook` 주소로 CRUD 전부

---

👈 이전: [3강](03-상태코드.md) · 👉 다음: [5강. 역할 나누기](05-역할나누기.md)
