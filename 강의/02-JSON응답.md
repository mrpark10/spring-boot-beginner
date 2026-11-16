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

Flutter 에서 `jsonDecode(response.body)['name']` 으로 꺼내던 그거예요!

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
[자바 객체]  ──Jackson 번역──▶  [JSON 글자]  ──인터넷──▶  [Flutter 앱]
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

## ✏️ 연습 문제
1. `record Food(String name, int price)` 를 만들고 `/lesson2/food` 에서 떡볶이 정보를 돌려주세요
2. `/lesson2/foods` 에서 음식 3개를 목록으로 돌려주세요
3. `/lesson2/me` 에서 **본인 정보**를 JSON 으로 돌려주세요

---

👈 이전: [1강](01-주문받기.md) · 👉 다음: [3강. 상태코드](03-상태코드.md)
