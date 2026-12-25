# 18. enum과 record — 정해진 값 목록, 데이터 상자

## 🎯 이 장을 마치면
- **enum** 으로 "정해진 몇 가지 값" 을 안전하게 표현해요
- enum 에 필드·메서드를 넣고 `switch` 와 함께 쓸 수 있어요
- **record** 로 데이터 클래스를 한 줄로 만들 수 있어요
- 스프링에서 DTO 를 record 로 만드는 이유를 알아요

💻 실행 코드: `javabasics/ch18/Ch18EnumRecord.java`

---

# 1부. enum — 정해진 값 목록

## 1. 왜 필요해요?

주문 상태를 문자열로 관리하면?
```java
String status = "PAID";
status = "PAYED";          // 😱 오타. 에러 안 남
status = "결제완료";         // 😱 누구는 한글, 누구는 영어
status = "바나나";           // 😱 말도 안 되는 값도 들어감

if (status.equals("paid")) { }   // 😱 대소문자 틀려서 영원히 false
```
정수로 하면?
```java
int status = 2;     // 2 가 뭐였지? 😵
```

## 2. enum 만들기

```java
enum OrderStatus {
    PENDING,      // 주문 접수
    PAID,         // 결제 완료
    SHIPPING,     // 배송 중
    DELIVERED,    // 배송 완료
    CANCELLED     // 취소
}

OrderStatus status = OrderStatus.PAID;
status = OrderStatus.PAYED;     // ❌ 컴파일 에러! 오타를 바로 잡아줌 ✨
status = "PAID";                // ❌ 문자열은 못 넣음
```
🚦 **신호등 비유**: 신호등 색은 빨강·노랑·초록 **딱 세 개**뿐이죠. "보라색 신호" 는 존재할 수 없어요. enum 도 **정해진 값만** 가질 수 있어요.

| 문자열/숫자 | enum |
|---|---|
| 오타가 나도 모름 | **컴파일 에러** |
| 아무 값이나 들어감 | **정해진 값만** |
| IntelliJ 자동완성 ❌ | `OrderStatus.` 치면 목록이 뜸 ✅ |

### 어디에 써요?
요일, 계절, 주문 상태, 회원 등급(BRONZE/SILVER/GOLD), 권한(USER/ADMIN), 결제 수단, HTTP 메서드...
> 💡 스프링의 `HttpStatus.NOT_FOUND`, `HttpMethod.GET` 도 enum 이에요!

---

## 3. enum 기본 사용법

```java
OrderStatus s = OrderStatus.SHIPPING;

s == OrderStatus.SHIPPING       // true  — enum 은 == 로 비교해도 안전 ✅ (값마다 객체가 딱 하나)
s.name()                        // "SHIPPING"  (이름 문자열)
s.ordinal()                     // 2  (순서, 0 부터 — DB 저장엔 쓰지 마세요)
OrderStatus.valueOf("PAID")     // OrderStatus.PAID  (문자열 → enum)
OrderStatus.valueOf("바나나")     // 💥 IllegalArgumentException
OrderStatus.values()            // 모든 값의 배열

for (OrderStatus st : OrderStatus.values()) {
    System.out.println(st);
}
```

### switch 와 찰떡궁합
```java
String message = switch (status) {
    case PENDING -> "주문이 접수되었어요";
    case PAID -> "결제가 완료되었어요";
    case SHIPPING -> "배송 중이에요";
    case DELIVERED -> "배송이 완료되었어요";
    case CANCELLED -> "취소된 주문이에요";
};    // 모든 경우를 다 쓰면 default 가 필요 없음. 하나라도 빼먹으면 컴파일 에러로 알려줘요!
```
> 💡 나중에 `RETURNED`(반품) 를 추가하면, 이 switch 가 **컴파일 에러**로 "여기도 처리해야 해요" 라고 알려줘요. 빠뜨릴 수가 없어요!

---

## 4. enum 에 필드와 메서드 넣기 ⭐

enum 도 **클래스**라서 필드, 생성자, 메서드를 가질 수 있어요.
```java
enum Grade {
    BRONZE("브론즈", 0),           // 생성자 호출
    SILVER("실버", 5),
    GOLD("골드", 10);

    private final String label;         // 필드
    private final int discountPercent;

    Grade(String label, int discountPercent) {   // 생성자 (자동으로 private)
        this.label = label;
        this.discountPercent = discountPercent;
    }

    public String getLabel() {
        return label;
    }

    public int discount(int price) {              // 메서드
        return price * discountPercent / 100;
    }
}

Grade g = Grade.GOLD;
g.getLabel()          // "골드"
g.discount(10000)     // 1000
```
→ 등급별 할인율이 **enum 안에** 모여 있어서, 할인율을 바꾸거나 등급을 추가할 때 **한 곳만** 고치면 돼요.

### 상태 변경 규칙도 enum 에
```java
enum OrderStatus {
    PENDING, PAID, SHIPPING, DELIVERED, CANCELLED;

    public boolean canCancel() {
        return this == PENDING || this == PAID;    // 배송 전에만 취소 가능
    }
}

if (!order.getStatus().canCancel()) {
    throw new IllegalStateException("배송이 시작되어 취소할 수 없습니다.");
}
```

### 🌱 스프링/JSON 에서
```java
public record OrderResponse(Long id, OrderStatus status) { }
// JSON: { "id": 1, "status": "PAID" }   ← enum 이름이 문자열로
```
- 요청 JSON 의 `"status": "PAID"` 도 자동으로 enum 으로 변환돼요
- JPA 에선 `@Enumerated(EnumType.STRING)` 으로 **이름**을 저장해요 (`ORDINAL`(숫자)은 순서가 바뀌면 데이터가 꼬여서 ❌)

---

# 2부. record — 데이터 상자

## 5. 왜 필요해요?

데이터만 담는 클래스를 만들려면 이만큼 써야 해요.
```java
public final class BookResponse {
    private final Long id;
    private final String title;
    private final int price;

    public BookResponse(Long id, String title, int price) {
        this.id = id;
        this.title = title;
        this.price = price;
    }

    public Long id() { return id; }
    public String title() { return title; }
    public int price() { return price; }

    @Override public boolean equals(Object o) { ... 10줄 ... }
    @Override public int hashCode() { ... }
    @Override public String toString() { ... }
}
```
😵 필드 3개인데 40줄...

## 6. record — 한 줄로 끝

```java
public record BookResponse(Long id, String title, int price) { }
```
이 한 줄이 위의 **40줄과 똑같아요.** ✨ 자동으로 만들어지는 것:
| 자동 생성 | 예 |
|---|---|
| `private final` 필드 | `id`, `title`, `price` |
| 모든 필드를 받는 생성자 | `new BookResponse(1L, "자바", 30000)` |
| 접근자 메서드 (**get 없이** 필드 이름 그대로) | `r.id()`, `r.title()`, `r.price()` |
| `equals()`, `hashCode()` | 모든 필드로 비교 |
| `toString()` | `BookResponse[id=1, title=자바, price=30000]` |

```java
BookResponse r = new BookResponse(1L, "자바의 정석", 30000);
r.title()         // "자바의 정석"   ⚠️ getTitle() 이 아니에요!
r.getTitle()      // ❌ 없음
System.out.println(r);   // BookResponse[id=1, title=자바의 정석, price=30000]
```

### record 의 특징
| 특징 | 설명 |
|---|---|
| **불변** | 필드가 전부 final, setter 없음 ([10장](10-static과final.md) 불변 객체) |
| 상속 불가 | 자동으로 `final` 클래스, 다른 클래스를 extends 못 함 |
| 인터페이스 구현 | ✅ 가능 |
| 메서드 추가 | ✅ 가능 |
| static 메서드 | ✅ 가능 |

---

## 7. record 에 기능 추가하기

### 메서드 추가
```java
record Rectangle(double width, double height) {
    double area() {
        return width * height;
    }
}
new Rectangle(3, 4).area();   // 12.0
```

### 생성할 때 값 검사 — 컴팩트 생성자
```java
record Money(int amount) {
    Money {                                       // 괄호 없는 생성자
        if (amount < 0) {
            throw new IllegalArgumentException("금액은 음수일 수 없습니다");
        }
    }
}
new Money(-100);   // 💥 IllegalArgumentException
```

### 변환용 static 메서드 — 실무 단골 ⭐
```java
public record BookResponse(Long id, String title, int price) {
    public static BookResponse from(Book book) {          // 엔티티 → 응답 DTO
        return new BookResponse(book.getId(), book.getTitle(), book.getPrice());
    }
}

BookResponse response = BookResponse.from(book);
```

### "바꾸기" 는 새 객체로
```java
record Point(int x, int y) {
    Point withX(int newX) {
        return new Point(newX, y);
    }
}
```

---

## 8. 🌱 스프링에서 record — DTO 의 표준

우리 프로젝트에서 이미 쓰고 있어요!
```java
// lesson2/Student.java
public record Student(String name, String school, int grade) { }

// lesson4/TodoRequest.java
public record TodoRequest(String title, boolean done) { }

// lesson5/BookPatchRequest.java
public record BookPatchRequest(String title, String author) { }
```
| 왜 DTO 에 record? | |
|---|---|
| 짧다 | 한 줄 |
| 불변 | 요청/응답 데이터를 중간에 누가 바꿀 수 없음 |
| JSON 변환 지원 | 스프링(Jackson)이 record 를 JSON ↔ 객체로 자동 변환 |

### record vs 일반 클래스 — 언제 뭘?
| 상황 | 추천 |
|---|---|
| 요청/응답 **DTO** | **record** ⭐ |
| 값 객체 (Money, 좌표) | **record** |
| 메서드 여러 개가 데이터를 함께 반환 | record |
| **JPA 엔티티** | ❌ 일반 클래스 (JPA 는 기본 생성자와 값 변경이 필요해서 record 불가) |
| 상태가 바뀌는 객체 (계좌 잔액) | 일반 클래스 |

---

## ✏️ 연습문제

> 📝 **직접 풀고 자동 채점까지:** 빈 과제 파일 [`HwGrade.java`](../src/main/java/com/example/demo/homework/javabasics/HwGrade.java) (+ `HwBook.java`) → `./gradlew homework -Phw=java` ([과제 하는 법](../과제하는법.md))

**1.** 계절 enum `Season` (SPRING, SUMMER, FALL, WINTER) 에 한글 이름 필드를 넣고, 월(1~12)을 받아 계절을 돌려주는 `static Season of(int month)` 를 만드세요.

<details>
<summary>정답 보기</summary>

```java
enum Season {
    SPRING("봄"), SUMMER("여름"), FALL("가을"), WINTER("겨울");

    private final String korean;

    Season(String korean) {
        this.korean = korean;
    }

    public String getKorean() {
        return korean;
    }

    public static Season of(int month) {
        return switch (month) {
            case 3, 4, 5 -> SPRING;
            case 6, 7, 8 -> SUMMER;
            case 9, 10, 11 -> FALL;
            case 12, 1, 2 -> WINTER;
            default -> throw new IllegalArgumentException("잘못된 월: " + month);
        };
    }
}

Season.of(7).getKorean();   // "여름"
```
</details>

**2.** 회원 등급 enum 을 이용해 `int finalPrice(int price)` (할인 적용가) 메서드를 만드세요. BRONZE 0%, SILVER 5%, GOLD 10%.

<details>
<summary>정답 보기</summary>

```java
enum Grade {
    BRONZE(0), SILVER(5), GOLD(10);

    private final int percent;

    Grade(int percent) {
        this.percent = percent;
    }

    public int finalPrice(int price) {
        return price - price * percent / 100;
    }
}

Grade.GOLD.finalPrice(20000);    // 18000
```
</details>

**3.** `record Student(String name, int score)` 를 만들고, 점수가 0~100 이 아니면 예외를 던지게 하세요. 그리고 `boolean isPassed()` (60점 이상) 를 추가하세요.

<details>
<summary>정답 보기</summary>

```java
record Student(String name, int score) {
    Student {
        if (score < 0 || score > 100) {
            throw new IllegalArgumentException("점수는 0~100 이어야 합니다: " + score);
        }
    }

    boolean isPassed() {
        return score >= 60;
    }
}

Student s = new Student("철수", 85);
s.name();        // "철수"
s.isPassed();    // true
```
</details>

**4.** 다음 출력은?
```java
record Point(int x, int y) { }
Point a = new Point(1, 2);
Point b = new Point(1, 2);
System.out.println(a == b);
System.out.println(a.equals(b));
System.out.println(a);
```

<details>
<summary>정답 보기</summary>

```
false
true
Point[x=1, y=2]
```
`==` 는 여전히 "같은 객체인가" 라서 false, `equals` 는 record 가 **모든 필드로** 자동 생성해서 true.
</details>

---

## ✅ 정리
- **enum** = 정해진 값 목록 → 오타·이상한 값 **컴파일 때 차단**
- `Status.PAID`, `==` 로 비교 OK, `values()`, `valueOf()`, `name()`
- **switch + enum** = 빠뜨린 경우를 컴파일러가 알려줌
- enum 에 **필드·생성자·메서드** → 관련 규칙을 한 곳에 (`discount()`, `canCancel()`)
- JPA 엔 `EnumType.STRING`
- **record** = 불변 데이터 클래스 한 줄 (생성자, 접근자 `name()`, equals, hashCode, toString 자동)
- 접근자는 **`title()`** (get 없음!)
- 컴팩트 생성자로 검사, `static from()` 으로 변환
- **DTO 는 record**, **JPA 엔티티는 일반 클래스**

---

👈 이전: [17. equals, hashCode, toString](17-equals와hashCode.md) · 👉 다음: [19. 람다](19-람다.md)
