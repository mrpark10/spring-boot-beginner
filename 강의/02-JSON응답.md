# 2강. JSON으로 응답하기

📄 **예제 파일**
- `src/main/java/com/example/demo/lesson2/Student.java`
- `src/main/java/com/example/demo/lesson2/Lesson2Controller.java`

## 🎯 이번 시간 목표
- 글자 말고 **데이터 묶음(JSON)** 을 돌려주기

---

## 1. JSON이 뭐예요?

1강에서는 `"철수님의 페이지입니다."` 같은 **문장**을 돌려줬죠.
그런데 앱이 받고 싶은 건 보통 **정리된 데이터**예요.

```json
{
  "name": "박준호",
  "school": "대덕소프트웨어마이스터고",
  "grade": 1
}
```

📋 **비유**: 문장 = 편지 / JSON = **표로 정리된 신청서**
앱은 신청서처럼 "이름 칸", "학교 칸"이 나뉘어 있어야 꺼내 쓰기 편해요.

웹·앱·다른 서버 할 것 없이 **거의 모든 API 가 JSON 으로** 데이터를 주고받아요.

---

## 2. 📄 Student.java — 데이터 담는 그릇

```java
public record Student(String name, String school, int grade) {
}
```

**이 한 줄이 전부예요.** 😮

| 부분 | 쉬운 설명 |
|---|---|
| `record` | "**데이터만 담는 그릇**을 만들 거야" 라는 자바 문법 |
| `Student` | 그릇 이름 |
| `(String name, String school, int grade)` | 그릇에 들어갈 **칸 3개** |

### 이 한 줄로 자동으로 생기는 것들
```java
Student s = new Student("철수", "대마고", 1);   // 만들기
s.name();    // "철수"   꺼내기
s.grade();   // 1        꺼내기
```

> 💡 record 로 만든 그릇은 **한 번 만들면 내용을 못 바꿔요.** (읽기 전용)
> 바꿔야 하는 경우는 4강에서 다른 방법을 배워요.

---

## 3. 📄 Lesson2Controller.java

### 3-1. 객체 하나 돌려주기

```java
@GetMapping("/student")
public Student student() {
    return new Student("박준호", "대덕소프트웨어마이스터고", 1);
}
```

| 코드 | 쉬운 설명 |
|---|---|
| `public Student student()` | 이번엔 `String` 이 아니라 **`Student` 를 돌려줘요** |
| `return new Student(...)` | 그릇에 데이터를 담아서 돌려주기 |

### ✨ 마법이 일어나는 곳
우리는 자바 객체를 돌려줬을 뿐인데, 브라우저에는 이렇게 나와요.
```json
{"name":"박준호","school":"대덕소프트웨어마이스터고","grade":1}
```

**스프링이 자바 객체 → JSON 으로 자동 번역**해 준 거예요.
(뒤에서 **Jackson** 이라는 번역가 라이브러리가 일해요)

```
[자바 객체]  ──Jackson 번역──▶  [JSON 글자]  ──인터넷──▶  [클라이언트]
 Student                      {"name":...}
```

🧪 **해보기**: `http://localhost:8080/lesson2/student`

---

### 3-2. 여러 개 돌려주기 (List)

```java
@GetMapping("/students")
public List<Student> students() {
    return List.of(
            new Student("김철수", "대마고", 1),
            new Student("이영희", "대마고", 2),
            new Student("박민수", "대마고", 3)
    );
}
```

| 코드 | 쉬운 설명 |
|---|---|
| `List<Student>` | "Student 여러 개를 **줄 세워 놓은 목록**" |
| `List.of(a, b, c)` | a, b, c 로 목록 만들기 |

결과 — **대괄호 `[ ]`** 로 감싸진 배열이 나와요:
```json
[
  {"name":"김철수","school":"대마고","grade":1},
  {"name":"이영희","school":"대마고","grade":2},
  {"name":"박민수","school":"대마고","grade":3}
]
```

| 자바 | JSON |
|---|---|
| 객체 하나 | `{ }` 중괄호 |
| List | `[ ]` 대괄호 |

🧪 **해보기**: `http://localhost:8080/lesson2/students`

---

### 3-3. 그릇 없이 급하게 만들기 (Map)

```java
@GetMapping("/status")
public Map<String, Object> status() {
    return Map.of(
            "server", "running",
            "version", 1
    );
}
```

`Map` = **"이름표 → 값"** 쌍을 모아둔 것. 그릇(record)을 따로 안 만들어도 돼요.

결과: `{"server":"running","version":1}`

> ⚠️ 편하지만 `"sever"` 처럼 **오타를 내도 아무도 안 알려줘요.**
> 그래서 실무에서는 record/클래스를 더 많이 써요.

---

## 4. 🔍 더 깊이 — JSON 번역 규칙

### 4-1. 자바 타입 → JSON 모양 표
| 자바 | JSON | 예 |
|---|---|---|
| `String` | 글자 (큰따옴표) | `"철수"` |
| `int`, `long`, `double` | 숫자 (따옴표 없음) | `17`, `3.5` |
| `boolean` | `true` / `false` | `true` |
| `null` | `null` | `null` |
| record / 클래스 | `{ }` 객체 | `{"name":"철수"}` |
| `List`, 배열 | `[ ]` 배열 | `[1, 2, 3]` |
| `Map<String, ?>` | `{ }` 객체 | `{"server":"running"}` |
| `LocalDate` | 글자 (`년-월-일`) | `"2026-12-16"` |

### 4-2. 그릇 안에 그릇 (중첩)
```java
public record Address(String city, String street) {}
public record Person(String name, Address address, List<String> hobbies) {}

return new Person("철수", new Address("대전", "가정북로"), List.of("축구", "독서"));
```
```json
{
  "name": "철수",
  "address": { "city": "대전", "street": "가정북로" },
  "hobbies": ["축구", "독서"]
}
```
> 💡 자바 객체 모양이 그대로 JSON 모양이 돼요. 화면(앱·웹)이 원하는 JSON 모양을 먼저 정하고, 거꾸로 record 를 설계하면 편해요.

### 4-3. Jackson 은 "무엇" 을 보고 칸 이름을 정할까?
- **record**: 칸 이름 그대로 (`name`, `school`, `grade`)
- **클래스**: **getter** 를 보고 정해요. `getName()` → `"name"`, `isDone()` → `"done"`
  - 그래서 4강의 `Todo` 클래스에는 `@Getter` 가 꼭 필요해요. getter 가 없으면 `{}` 빈 JSON 이 나와요! 😱

### 4-4. 칸 이름을 바꾸고 싶다면
JSON 규칙은 보통 `camelCase`(`studentName`) 를 써요. 다른 이름이 꼭 필요하면 `@JsonProperty` 를 붙여요.
```java
public record Student(@JsonProperty("student_name") String name, String school, int grade) {}
// → {"student_name":"철수", ...}
```

### 4-5. 응답 헤더 들여다보기
`requests.http` 로 요청하면 결과 창 맨 위에 이런 줄이 보여요.
```http
HTTP/1.1 200
Content-Type: application/json
```
`Content-Type: application/json` = "**이 상자 안에는 JSON 이 들어 있어요**" 라는 라벨이에요. 앱·웹은 이 라벨을 보고 JSON 으로 읽어요.

---

## 😱 자주 하는 실수

| 증상 | 원인 | 해결 |
|---|---|---|
| 응답이 `{}` 로 비어 있음 | 클래스에 getter 가 없음 | `@Getter` 를 붙이거나 record 사용 |
| `No serializer found for class ...` 에러 | 위와 같은 이유 | 위와 같음 |
| 숫자가 `"17"` 처럼 따옴표 안에 나옴 | 칸 타입을 `String` 으로 만듦 | 숫자는 `int`/`long` 으로 |
| 한글이 깨져 보임 | 오래된 브라우저/도구 문제 | 요즘 스프링은 UTF-8 이 기본. `requests.http` 로 확인 |
| `Map.of` 에 값 11개 넣었더니 에러 | `Map.of` 는 10쌍까지만 | record 를 만들거나 `new HashMap<>()` |

---

## ✏️ 연습 문제

> 📝 **과제 파일**: `src/main/java/com/example/demo/homework/hw2/Homework2Controller.java` 에 빈칸이 준비돼 있어요. 문제와 주소(`/lessonN` 대신 `/hwN`)는 파일 맨 위에 적혀 있어요. 풀고 나서 `./gradlew homework -Phw=2` 로 채점! ([과제 하는 법](../과제하는법.md))

**1.** `record Food(String name, int price)` 를 만들고 `/lesson2/food` 에서 떡볶이 정보를 돌려주세요.

<details>
<summary>정답 보기</summary>

```java
// Food.java
public record Food(String name, int price) {
}

// Lesson2Controller.java 안에
@GetMapping("/food")
public Food food() {
    return new Food("떡볶이", 4500);
}
```
결과: `{"name":"떡볶이","price":4500}`
</details>

**2.** `/lesson2/foods` 에서 음식 3개를 목록으로 돌려주세요.

<details>
<summary>정답 보기</summary>

```java
@GetMapping("/foods")
public List<Food> foods() {
    return List.of(
            new Food("떡볶이", 4500),
            new Food("김밥", 3000),
            new Food("라면", 4000)
    );
}
```
결과는 `[ {...}, {...}, {...} ]` 대괄호 배열이에요.
</details>

**3.** `/lesson2/me` 에서 본인 정보(이름, 학교, 취미 목록)를 JSON 으로 돌려주세요. 취미는 여러 개예요.

<details>
<summary>정답 보기</summary>

```java
public record Me(String name, String school, List<String> hobbies) {
}

@GetMapping("/me")
public Me me() {
    return new Me("박준호", "대덕소프트웨어마이스터고", List.of("코딩", "농구"));
}
```
결과: `{"name":"박준호","school":"...","hobbies":["코딩","농구"]}`
</details>

**4.** 아래 JSON 을 돌려주려면 record 를 어떻게 만들어야 할까요?
```json
{"title": "자바의 정석", "price": 30000, "tags": ["자바", "입문"], "author": {"name": "남궁성"}}
```

<details>
<summary>정답 보기</summary>

```java
public record Author(String name) {}
public record BookInfo(String title, int price, List<String> tags, Author author) {}
```
`{ }` 는 record, `[ ]` 는 List, 안쪽 `{ }` 는 또 다른 record 예요.
</details>

---

## ✅ 정리
- 메서드가 **객체를 돌려주면** 스프링(Jackson)이 **JSON 으로 번역**해요
- `record` = 데이터 그릇 한 줄 정의. 클래스는 **getter** 가 있어야 JSON 이 돼요
- 객체 → `{ }`, List → `[ ]`, 중첩 객체 → `{ { } }`
- `Map` 은 급할 때만. 오타를 못 잡아서 실무는 record
- 응답 라벨: `Content-Type: application/json`

---

👈 이전: [1강](01-주문받기.md) · 👉 다음: [3강. 상태코드](03-상태코드.md)
