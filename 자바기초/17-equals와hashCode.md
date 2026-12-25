# 17. equals, hashCode, toString — 객체를 비교하고 보여주기

## 🎯 이 장을 마치면
- `toString()` 을 오버라이딩해서 객체를 보기 좋게 출력해요
- `equals()` 로 **내용이 같은 객체**를 같다고 판단하게 만들 수 있어요
- `hashCode()` 를 왜 **equals 와 같이** 만들어야 하는지 알아요
- `HashSet`/`HashMap` 이 내 객체를 다룰 때 생기는 함정을 알아요

💻 실행 코드: `javabasics/ch17/Ch17ObjectMethods.java`

> 💡 11장에서 배운 것처럼 모든 클래스는 `Object` 를 상속해요. 이 장은 `Object` 의 세 메서드를 **제대로 오버라이딩**하는 법이에요.

---

## 1. toString() — 객체를 문자열로

### 오버라이딩 안 하면
```java
Book book = new Book(1L, "자바의 정석", 30000);
System.out.println(book);          // Book@6d06d69c   😵 (클래스이름@해시값)
```

### 오버라이딩 하면
```java
class Book {
    private Long id;
    private String title;
    private int price;

    @Override
    public String toString() {
        return "Book{id=" + id + ", title='" + title + "', price=" + price + "}";
    }
}

System.out.println(book);          // Book{id=1, title='자바의 정석', price=30000}  ✅
System.out.println("책: " + book);  // 문자열 + 객체 → 자동으로 toString() 호출
System.out.println(List.of(book)); // [Book{id=1, ...}] — 리스트도 안의 toString() 을 씀
```
### 언제 도움이 돼요?
- **디버깅** — 출력·로그로 객체 상태를 바로 확인
- IntelliJ 디버거에서 변수에 마우스를 올리면 toString() 결과가 보여요

> ⚠️ 비밀번호 같은 **민감 정보는 toString 에 넣지 마세요.** 로그에 그대로 찍혀요.
> 💡 IntelliJ: **Command + N → toString()** 으로 자동 생성

---

## 2. equals() — 내용이 같으면 같다

### 문제: 기본 equals 는 `==` 와 같아요
```java
Book a = new Book(1L, "자바의 정석", 30000);
Book b = new Book(1L, "자바의 정석", 30000);

a == b          // false (다른 객체)
a.equals(b)     // false 😮 (Object 의 기본 equals 는 == 와 똑같이 동작)
```
같은 책인데 다르다고 나와요. **"무엇이 같으면 같은 객체로 볼지"** 는 클래스를 만든 사람이 정해야 해요.

### 오버라이딩
```java
@Override
public boolean equals(Object o) {
    if (this == o) return true;                         // ① 같은 객체면 당연히 같음
    if (o == null || getClass() != o.getClass()) {      // ② null 이거나 다른 클래스면 다름
        return false;
    }
    Book other = (Book) o;                              // ③ 형변환
    return Objects.equals(id, other.id);                // ④ 무엇을 비교할지 — 여기선 id
}
```
```java
a.equals(b)     // true ✅
```

### 무엇을 비교할지가 핵심이에요
| 기준 | 예 | 언제 |
|---|---|---|
| **id 만** | 같은 id 면 같은 책 | DB 엔티티 (제목이 바뀌어도 같은 책) |
| **모든 필드** | 제목·가격까지 같아야 같음 | 값 객체 (`Money`, `Point(x, y)`) |

> 💡 `Objects.equals(a, b)` 는 null 이어도 안전하게 비교해줘요 ([13장](13-String과래퍼클래스.md)).

### equals 의 약속 (지켜야 할 규칙)
| 규칙 | 뜻 |
|---|---|
| 반사성 | `a.equals(a)` 는 항상 true |
| 대칭성 | `a.equals(b)` 면 `b.equals(a)` 도 |
| 추이성 | a=b, b=c 면 a=c |
| null | `a.equals(null)` 은 항상 false |

→ IntelliJ 자동 생성을 쓰면 이 규칙들이 다 지켜져요.

---

## 3. hashCode() — equals 의 짝꿍

### hashCode 가 뭐예요?
> **객체를 정수 하나로 요약한 "번호표".** `HashSet`, `HashMap` 이 객체를 **빠르게 찾을 때** 써요.

### 🏫 사물함 비유
```
HashSet / HashMap 의 내부 = 번호 붙은 서랍장

① 넣을 때: hashCode() 로 서랍 번호를 계산 → 그 서랍에 넣음
② 찾을 때: hashCode() 로 서랍 번호를 계산 → 그 서랍만 열어봄 → 안에서 equals() 로 확인
```
→ 100만 개 중에서도 **서랍 하나만** 열어보면 되니까 엄청 빨라요 ⚡

### 😱 equals 만 만들고 hashCode 를 안 만들면
```java
// equals 는 id 로 비교하게 만들었지만 hashCode 는 안 만듦
Set<Book> set = new HashSet<>();
set.add(new Book(1L, "자바의 정석", 30000));
set.add(new Book(1L, "자바의 정석", 30000));

System.out.println(set.size());    // 2 😱 (중복이 안 걸러짐!)
set.contains(new Book(1L, "자바의 정석", 30000));   // false 😱
```
**왜?** hashCode 가 기본값(객체마다 다름)이라 **서로 다른 서랍**에 들어가요. 다른 서랍은 열어보지도 않으니 equals 를 비교할 기회조차 없어요.

### ✅ 같이 만들기
```java
@Override
public int hashCode() {
    return Objects.hash(id);       // equals 에서 비교한 필드와 똑같이!
}
```
```java
set.size()    // 1 ✅
```

### 🚨 황금 규칙
> **equals 를 오버라이딩하면 hashCode 도 반드시 오버라이딩한다.**
> **equals 가 true 인 두 객체는 hashCode 도 같아야 한다.**

| equals | hashCode | 결과 |
|---|---|---|
| 같다 | **반드시** 같아야 함 | ✅ |
| 다르다 | 같아도 됨 (서랍이 겹칠 뿐) | 괜찮음 (조금 느려질 뿐) |

> 💡 IntelliJ: **Command + N → equals() and hashCode()** 로 둘을 **같이** 생성해요. 손으로 쓰지 마세요!

---

## 4. 😱 HashSet/HashMap 키를 바꾸면 안 돼요

```java
class Point {
    int x, y;
    // equals/hashCode 를 x, y 로 만듦
}

Set<Point> set = new HashSet<>();
Point p = new Point(1, 2);
set.add(p);

p.x = 100;                       // 😱 넣은 뒤에 hashCode 에 쓰인 값을 바꿈
set.contains(p);                 // false — 다른 서랍을 찾아봄
```
→ **Map 의 키나 Set 에 넣는 객체는 불변으로** 만드는 게 안전해요. (그래서 `String`, `Integer`, `record` 가 키로 좋아요)

---

## 5. record 는 셋 다 자동으로 만들어줘요 ✨

```java
record Point(int x, int y) { }

Point a = new Point(1, 2);
Point b = new Point(1, 2);

System.out.println(a);           // Point[x=1, y=2]       ← toString 자동
System.out.println(a.equals(b)); // true                  ← 모든 필드로 equals 자동
System.out.println(a.hashCode() == b.hashCode());   // true ← hashCode 자동
```
→ 데이터를 담는 클래스라면 **record 가 제일 편하고 안전**해요. → [18장](18-enum과record.md)

### Lombok 으로도
```java
@EqualsAndHashCode(of = "id")    // id 로 equals/hashCode
@ToString
public class Book { ... }
```

---

## 6. 🌱 JPA 엔티티에서는 조심!

```java
@Entity
public class Book {
    @Id @GeneratedValue
    private Long id;          // 저장하기 전엔 null!
}
```
- 저장 전에는 `id` 가 null 이라 id 기반 equals 가 애매해요
- 연관관계 필드까지 toString/equals 에 넣으면 **서로를 계속 불러서** 💥 StackOverflowError
- 그래서 엔티티엔 Lombok `@Data` 를 쓰지 말라고 하는 거예요 (equals/hashCode/toString 이 전부 자동 생성되니까)

> 💡 지금은 "엔티티는 equals/hashCode 를 조심해서 만든다" 정도만 기억하세요.

---

## ✏️ 연습문제

> 📝 **직접 풀고 자동 채점까지:** 빈 과제 파일 [`HwStudent.java`](../src/main/java/com/example/demo/homework/javabasics/HwStudent.java) → `./gradlew homework -Phw=java` ([과제 하는 법](../과제하는법.md))

**1.** `Member` 클래스 (`email`, `name`) 에서 **이메일이 같으면 같은 회원**이 되도록 `equals`/`hashCode` 를 만들고, `toString` 도 만드세요.

<details>
<summary>정답 보기</summary>

```java
class Member {
    private final String email;
    private final String name;

    Member(String email, String name) {
        this.email = email;
        this.name = name;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Member other = (Member) o;
        return Objects.equals(email, other.email);
    }

    @Override
    public int hashCode() {
        return Objects.hash(email);
    }

    @Override
    public String toString() {
        return "Member{email='" + email + "', name='" + name + "'}";
    }
}
```
</details>

**2.** 1번의 Member 로 `HashSet` 에 `("a@a.com", "철수")`, `("a@a.com", "김철수")`, `("b@b.com", "영희")` 를 넣으면 size 는? hashCode 를 지우면?

<details>
<summary>정답 보기</summary>

- 둘 다 있으면: **2** — 이메일이 같은 앞의 두 명은 같은 회원으로 취급돼서 하나만 남아요
- hashCode 를 지우면: **3** (대부분) — 서로 다른 서랍에 들어가서 equals 를 비교할 기회가 없어요
</details>

**3.** 다음 중 맞는 말은?
(a) equals 가 true 면 hashCode 는 같아야 한다
(b) hashCode 가 같으면 equals 는 반드시 true 다
(c) equals 를 만들었으면 hashCode 도 만들어야 한다

<details>
<summary>정답 보기</summary>

**(a), (c)**
(b) 는 틀려요. 서로 다른 객체가 우연히 같은 hashCode (같은 서랍) 를 가질 수 있어요. 그래서 서랍 안에서 equals 로 한 번 더 확인하는 거예요.
</details>

---

## ✅ 정리
- **toString()** = 객체를 보기 좋은 문자열로 (디버깅·로그), 민감 정보 ❌
- 기본 **equals()** 는 `==` 와 같음 → "무엇이 같으면 같은지" 직접 정해서 오버라이딩
- **hashCode()** = HashSet/HashMap 의 **서랍 번호**
- 🚨 **equals 를 만들면 hashCode 도 같은 필드로** — 안 그러면 Set/Map 에서 중복·검색이 깨짐
- Set/Map 에 넣은 뒤 **키 값을 바꾸지 말 것** (불변 객체가 안전)
- **record** 는 셋 다 자동, IntelliJ **Command + N** 으로 자동 생성
- JPA 엔티티는 조심 (`@Data` ❌)

---

👈 이전: [16. 제네릭](16-제네릭.md) · 👉 다음: [18. enum과 record](18-enum과record.md)
