# 21. Optional — null 대신 쓰는 "있을 수도 없을 수도 있는 상자"

## 🎯 이 장을 마치면
- null 이 왜 위험한지, Optional 이 어떻게 도와주는지 알아요
- `Optional.of`, `empty`, `ofNullable` 로 만들 수 있어요
- `orElse`, `orElseGet`, `orElseThrow`, `map`, `ifPresent` 로 꺼낼 수 있어요
- 스프링 `findById(id).orElseThrow(...)` 를 완벽히 이해해요
- Optional 을 **쓰면 안 되는 곳**도 알아요

💻 실행 코드: `javabasics/ch21/Ch21Optional.java`

---

## 1. null 의 문제

```java
Book book = findByTitle("없는 책");    // 못 찾으면 null 을 돌려줌
System.out.println(book.getTitle());  // 💥 NullPointerException
```
- 메서드 이름만 봐서는 **null 이 나올 수 있는지 모름**
- 확인을 깜빡하면 **실행 중에** 터짐
- null 을 만든 사람은 "**10억 달러짜리 실수**" 라고 사과했어요 😅

## 2. Optional — 상자에 담아서 돌려주기

```java
Optional<Book> result = findByTitle("자바의 정석");
```
🎁 **선물 상자 비유**:
```
 Optional<Book>
 ┌──────────────┐        ┌──────────────┐
 │   📕 Book     │   또는  │    (비어 있음)  │
 └──────────────┘        └──────────────┘
   값이 있는 상자            빈 상자 (empty)
```
- 반환 타입에 `Optional` 이 적혀 있으면 → **"비어 있을 수 있으니 꼭 확인하세요"** 라는 표시
- 상자를 **열어야(꺼내야)** 쓸 수 있으니, 확인을 **강제**하는 효과

---

## 3. 만들기

```java
Optional<String> a = Optional.of("자바");        // 값이 확실히 있을 때 (null 넣으면 💥)
Optional<String> b = Optional.empty();           // 빈 상자
Optional<String> c = Optional.ofNullable(name);  // null 일 수도 있는 값 → null 이면 empty
```
| 메서드 | 넣는 값 | 결과 |
|---|---|---|
| `Optional.of(값)` | null 아님 확실 | 값 상자 (null 이면 NPE) |
| `Optional.empty()` | - | 빈 상자 |
| `Optional.ofNullable(값)` | null 일 수도 | null → 빈 상자, 아니면 값 상자 |

### 메서드에서 돌려주기
```java
static Optional<Book> findByTitle(List<Book> books, String title) {
    for (Book b : books) {
        if (b.getTitle().equals(title)) {
            return Optional.of(b);        // 찾음
        }
    }
    return Optional.empty();              // 못 찾음 (null 대신!)
}
```

---

## 4. 꺼내기 — 상황별로

### 4-1. orElseThrow — 없으면 예외 ⭐⭐⭐ (스프링 단골)
```java
Book book = findByTitle(books, "자바의 정석")
        .orElseThrow(() -> new IllegalArgumentException("책이 없습니다"));
```
"**없으면 그건 에러야**" 일 때. 우리 `lesson5/BookService` 가 이렇게 생겼죠:
```java
return bookRepository.findById(id)
        .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "책을 찾을 수 없습니다."));
```
읽는 법: **"id 로 찾아보고, 없으면 404 예외를 던져라"**

### 4-2. orElse — 없으면 기본값
```java
String nickname = findNickname(userId).orElse("익명");
```

### 4-3. orElseGet — 없으면 기본값을 "만들어서"
```java
Book book = findByTitle(books, "새 책").orElseGet(() -> new Book("기본 책", 0));
```
### 😵 orElse vs orElseGet 차이
```java
.orElse(makeDefault())          // makeDefault() 는 값이 있어도 "항상" 실행됨
.orElseGet(() -> makeDefault()) // 값이 없을 때만 실행됨
```
→ 기본값이 **단순한 값**(`"익명"`, `0`)이면 `orElse`, **만드는 데 비용이 드는 것**(DB 조회, 객체 생성)이면 `orElseGet`.

### 4-4. ifPresent — 있을 때만 무언가 하기
```java
findByTitle(books, "자바의 정석").ifPresent(b -> System.out.println("찾음: " + b.getTitle()));

findByTitle(books, "없는 책").ifPresentOrElse(
        b -> System.out.println("찾음: " + b.getTitle()),
        () -> System.out.println("못 찾음"));
```

### 4-5. isPresent / isEmpty — 확인만
```java
Optional<Book> r = findByTitle(books, "자바");
if (r.isPresent()) { ... }
if (r.isEmpty()) { ... }
```

### 4-6. get() — 쓰지 마세요 🙅
```java
Optional<Book> r = Optional.empty();
r.get();     // 💥 NoSuchElementException — null 체크 없이 .getTitle() 하는 것과 똑같이 위험
```
> 💡 `get()` 을 쓸 거면 Optional 을 쓰는 의미가 없어요. `orElseThrow()` (인자 없이도 가능) 를 쓰세요.

---

## 5. 상자째로 가공하기 — map, filter

상자를 열지 않고 **안의 값을 변환**할 수 있어요. (스트림과 비슷!)
```java
Optional<Book> book = findByTitle(books, "자바의 정석");

Optional<String> title = book.map(Book::getTitle);           // Optional<Book> → Optional<String>
int price = book.map(Book::getPrice).orElse(0);              // 있으면 가격, 없으면 0

Optional<Book> expensive = book.filter(b -> b.getPrice() > 50000);   // 조건 안 맞으면 empty
```
```
 [📕 Book] ──map(Book::getTitle)──▶ ["자바의 정석"]
 [ 비어있음 ] ──map(Book::getTitle)──▶ [ 비어있음 ]    ← 빈 상자는 그대로 빈 상자 (에러 안 남!)
```

### null 체크 지옥 탈출
```java
// ❌ null 체크 지옥
String city = null;
if (member != null) {
    Address addr = member.getAddress();
    if (addr != null) {
        city = addr.getCity();
    }
}
if (city == null) city = "미입력";

// ✅ Optional 체인
String city = Optional.ofNullable(member)
        .map(Member::getAddress)
        .map(Address::getCity)
        .orElse("미입력");
```

---

## 6. 한눈에 — 어떤 걸 쓸까?

| 하고 싶은 것 | 메서드 |
|---|---|
| 없으면 **에러** | **`orElseThrow(() -> new ...)`** ⭐ |
| 없으면 **기본값** | `orElse(값)` |
| 없으면 기본값을 **만들어서** | `orElseGet(() -> ...)` |
| 있으면 **무언가 실행** | `ifPresent(x -> ...)` |
| 안의 값 **변환** | `map(...)` |
| 조건 검사 | `filter(...)` |
| ~~그냥 꺼내기~~ | ~~`get()`~~ ❌ |

---

## 7. ⚠️ Optional 을 쓰면 안 되는 곳

Optional 은 **"메서드 반환값"** 용으로 만들어졌어요.
| ❌ 이렇게 쓰지 마세요 | 이유 / 대안 |
|---|---|
| **필드** `private Optional<String> nickname;` | 직렬화 안 됨, 무거움 → 그냥 `String` + null 허용 |
| **메서드 매개변수** `void save(Optional<String> name)` | 부르는 쪽이 불편 → 오버로딩 또는 null 허용 |
| **컬렉션을 Optional 로** `Optional<List<Book>>` | 빈 리스트 `List.of()` 를 돌려주면 됨 |
| `Optional` 변수에 **null 을 넣기** | 😱 상자 자체가 null 이면 의미가 없음 |

> 💡 규칙: **"결과가 없을 수 있는 메서드의 반환 타입"** 에만 Optional. 목록은 **빈 리스트**를 돌려주세요.

---

## 8. 🌱 스프링에서 Optional

```java
public interface BookRepository extends JpaRepository<Book, Long> {
    Optional<Book> findByIsbn(String isbn);    // 하나 찾기 → Optional
    List<Book> findByAuthor(String author);     // 여러 개 → List (없으면 빈 리스트)
    boolean existsByTitle(String title);        // 있는지만 → boolean
}
```
```java
@Service
@RequiredArgsConstructor
public class BookService {
    private final BookRepository bookRepository;

    public BookResponse findById(Long id) {
        Book book = bookRepository.findById(id)
                .orElseThrow(() -> new BookNotFoundException(id));    // 없으면 → 404
        return BookResponse.from(book);
    }

    public void register(BookRequest request) {
        bookRepository.findByIsbn(request.isbn()).ifPresent(b -> {    // 이미 있으면 → 409
            throw new IllegalStateException("이미 등록된 책입니다.");
        });
        bookRepository.save(request.toEntity());
    }
}
```

---

## ✏️ 연습문제

> 📝 **직접 풀고 자동 채점까지:** 빈 과제 파일 [`JavaHw4Modern.java`](../src/main/java/com/example/demo/homework/javabasics/JavaHw4Modern.java) → `./gradlew homework -Phw=java` ([과제 하는 법](../과제하는법.md))

**1.** 이름으로 학생을 찾는 `Optional<Student> findByName(List<Student> list, String name)` 을 만드세요.

<details>
<summary>정답 보기</summary>

```java
static Optional<Student> findByName(List<Student> list, String name) {
    for (Student s : list) {
        if (s.name().equals(name)) {
            return Optional.of(s);
        }
    }
    return Optional.empty();
}

// 스트림으로 한 줄에
static Optional<Student> findByName2(List<Student> list, String name) {
    return list.stream().filter(s -> s.name().equals(name)).findFirst();
}
```
</details>

**2.** 1번을 써서 다음을 하세요.
(a) "철수" 의 점수를 꺼내되, 없으면 0
(b) "없는사람" 을 찾되, 없으면 `IllegalArgumentException("학생 없음")` 을 던지기
(c) "영희" 가 있으면 "영희 찾음!" 출력

<details>
<summary>정답 보기</summary>

```java
int score = findByName(students, "철수").map(Student::score).orElse(0);            // (a)

Student s = findByName(students, "없는사람")
        .orElseThrow(() -> new IllegalArgumentException("학생 없음"));                // (b)

findByName(students, "영희").ifPresent(st -> System.out.println("영희 찾음!"));       // (c)
```
</details>

**3.** 다음 코드의 문제점을 고치세요.
```java
Optional<Book> r = repository.findById(id);
if (r.isPresent()) {
    return r.get().getTitle();
} else {
    return "제목 없음";
}
```

<details>
<summary>정답 보기</summary>

동작은 하지만 null 체크와 다를 게 없어요. Optional 답게:
```java
return repository.findById(id)
        .map(Book::getTitle)
        .orElse("제목 없음");
```
</details>

---

## ✅ 정리
- **Optional** = 값이 **있을 수도 없을 수도** 있는 상자 → 확인을 강제
- 만들기: `of`(확실히 있음), `empty`(없음), `ofNullable`(null 일 수도)
- 꺼내기: **`orElseThrow`** ⭐, `orElse`, `orElseGet`, `ifPresent` / **`get()` ❌**
- 가공: `map`, `filter` — 빈 상자는 그대로 빈 상자
- **반환 타입에만** 사용. 필드·매개변수 ❌, 목록은 **빈 리스트**
- 스프링: `findById(id).orElseThrow(() -> new XxxNotFoundException(id))` = "찾고, 없으면 404"

---

👈 이전: [20. 스트림](20-스트림.md) · 👉 다음: [22. 날짜와 시간](22-날짜와시간.md)
