# 10. static과 final — 모두의 것, 바뀌지 않는 것

## 🎯 이 장을 마치면
- `static` 필드와 메서드가 **객체마다 따로**가 아니라 **모두 공유**한다는 걸 알아요
- `main` 에 왜 `static` 이 붙는지 이해해요
- `final` 을 변수, 필드, 메서드, 클래스에 붙이면 각각 무슨 뜻인지 알아요
- 상수(`static final`)와 **불변 객체**를 만들 수 있어요

💻 실행 코드: `javabasics/ch10/Ch10StaticFinal.java`

---

## 1. static — 클래스에 딱 하나, 모두가 공유

### 지금까지의 필드 (인스턴스 필드) — 객체마다 따로
```java
class Student {
    String name;     // 학생마다 자기 이름
}
```
```
 철수 객체: name = "철수"
 영희 객체: name = "영희"      ← 각자 따로
```

### static 필드 (클래스 필드) — 모두 하나를 공유
```java
class Student {
    static int count = 0;    // 학생 "전체" 의 수 → 클래스에 하나
    String name;

    Student(String name) {
        this.name = name;
        count++;              // 학생이 생길 때마다 공용 카운터 +1
    }
}

new Student("철수");
new Student("영희");
new Student("민수");
System.out.println(Student.count);   // 3
```
```
              ┌────────────────────────┐
              │  Student 클래스          │
              │  static count = 3  ◀───┼──── 모두가 함께 보는 칠판 하나
              └────────────────────────┘
        ┌───────────┼───────────┐
   철수 객체      영희 객체      민수 객체
   name="철수"   name="영희"    name="민수"   ← 각자 공책
```
🏫 **교실 비유**: 학생마다 **자기 공책**(인스턴스 필드)이 있고, 교실 앞에 **칠판 하나**(static 필드)를 다 같이 봐요.

### 부르는 법
```java
Student.count        // ✅ 클래스 이름으로 (권장)
s1.count             // 😐 되긴 하지만 헷갈림 (객체 것처럼 보임)
```

---

## 2. static 메서드 — 객체 없이 부르는 메서드

```java
class Calculator {
    static int add(int a, int b) {
        return a + b;
    }
}

Calculator.add(3, 5);         // new Calculator() 필요 없음!
```
이미 많이 써봤어요:
| 이미 쓴 static 메서드 | |
|---|---|
| `Math.max(1, 2)` | `new Math()` 안 하죠? |
| `Integer.parseInt("20")` | |
| `Arrays.toString(arr)` | |
| `String.valueOf(10)` | |

### static 메서드의 규칙: 인스턴스 필드를 못 써요
```java
class Student {
    String name;
    static int count;

    static void printCount() {
        System.out.println(count);    // ✅ static 필드는 OK
        System.out.println(name);     // ❌ 에러: 누구의 name? (객체 없이 불렸으니까 알 수 없음)
        System.out.println(this);     // ❌ this 도 없음
    }
}
```
🤔 `Student.printCount()` 로 불렀는데 `name` 을 쓰면 **철수의 name 인지 영희의 name 인지** 알 수가 없죠.

| | 인스턴스 메서드 (static 없음) | static 메서드 |
|---|---|---|
| 부르는 법 | `객체.메서드()` | `클래스.메서드()` |
| 인스턴스 필드 사용 | ✅ | ❌ |
| static 필드 사용 | ✅ | ✅ |
| `this` | ✅ | ❌ |
| 언제 | 객체의 데이터를 쓰는 기능 | 데이터 없이 입력만으로 계산하는 **도구** |

---

## 3. 그래서 main 에 static 이 붙어 있었구나!

```java
public static void main(String[] args)
```
프로그램이 시작될 땐 **아직 객체가 하나도 없어요.** JVM 이 `new Ch01Hello()` 없이 바로 부르려면 **static** 이어야 해요.

그리고 07장에서 메서드마다 `static` 을 붙였던 이유도 이제 보이죠?
```java
public class Ch07Methods {
    public static void main(String[] args) {
        add(3, 5);         // main 이 static 이라, 객체 없이 부를 수 있는 static 메서드만 바로 부를 수 있음
    }
    static int add(int a, int b) { ... }
}
```

### 😱 자주 보는 에러
```java
public class Practice {
    public static void main(String[] args) {
        hello();     // ❌ Non-static method 'hello()' cannot be referenced from a static context
    }
    void hello() { }
}
```
→ 해결: `static void hello()` 로 바꾸거나, `new Practice().hello();` 처럼 객체를 만들어서 부르기

---

## 4. static 을 언제 써요? (그리고 언제 쓰면 안 돼요?)

| ✅ 쓰기 좋은 곳 | 예 |
|---|---|
| **상수** | `static final double PI = 3.14159;` |
| **도구(유틸) 메서드** — 입력만으로 결과가 나오는 것 | `Math.max`, `StringUtils.isBlank` |
| 객체를 만드는 **팩토리 메서드** | `List.of(...)`, `LocalDate.now()`, `BookResponse.from(book)` |

| ❌ 피해야 할 곳 | 이유 |
|---|---|
| **바뀌는 데이터를 static 에 저장** | 모두가 공유하니까 어디서 바뀌었는지 추적이 어려움 |
| 서버에서 사용자 정보를 static 에 | 😱 **모든 사용자가 같은 값을 공유** → 철수 정보가 영희 화면에 나옴 |

> 💡 스프링에선 `static` 을 거의 안 써요. 대신 **스프링이 객체를 하나만 만들어서 공유**해줘요 (싱글톤 빈). → [23장](23-어노테이션과스프링코드읽기.md)

---

## 5. final — 한 번 정하면 끝

`final` 은 붙이는 곳마다 의미가 조금씩 달라요. 공통점은 **"더 이상 바꿀 수 없다"** 예요.

### 5-1. final 변수 — 다시 넣기 금지
```java
final int max = 100;
max = 200;              // ❌ 에러

final int size;          // 선언만 하고
size = 10;               // 첫 대입은 OK
size = 20;               // ❌ 두 번째는 안 됨
```

### 5-2. final 필드 — 생성자에서 한 번만
```java
class Member {
    private final Long id;           // 반드시 생성자에서 값을 넣어야 함
    private String nickname;         // 바꿀 수 있음

    Member(Long id, String nickname) {
        this.id = id;
        this.nickname = nickname;
    }

    void changeId(Long id) {
        this.id = id;                // ❌ 에러: final 필드는 못 바꿈
    }
}
```
- 회원 번호, 생성 시각처럼 **절대 바뀌면 안 되는 값**에 붙여요
- 생성자에서 안 넣으면 **컴파일 에러** → 빼먹을 수가 없어요

### ⭐ 스프링의 `private final` 의 비밀
```java
@Service
@RequiredArgsConstructor               // final 필드를 받는 생성자를 만들어줘
public class BookService {
    private final BookRepository bookRepository;    // ← final
}
```
1. `final` 이라서 **생성자로 반드시** 받아야 하고
2. `@RequiredArgsConstructor` 가 그 생성자를 만들어주고
3. 스프링이 그 생성자에 `BookRepository` 를 **넣어줘요** (의존성 주입)
4. 한 번 들어오면 **누구도 바꿀 수 없어서** 안전해요

### 5-3. final 과 참조 타입 — 😵 헷갈림 주의
```java
final int[] arr = {1, 2, 3};
arr[0] = 100;           // ✅ 된다?!
arr = new int[5];       // ❌ 안 됨
```
`final` 은 **변수(줄)를 다른 곳에 못 묶게** 하는 거지, **풍선 안의 내용**까지 잠그는 게 아니에요.
```
 arr ══(final 줄, 못 바꿈)══▶ [ 100 | 2 | 3 ]   ← 내용물은 바꿀 수 있음
```
```java
final List<String> names = new ArrayList<>();
names.add("철수");       // ✅ 리스트 내용 변경 OK
names = new ArrayList<>();  // ❌
```

### 5-4. final 메서드와 final 클래스 (상속 배운 뒤 다시 보세요)
```java
class Parent {
    final void hello() { }     // 자식이 오버라이딩(덮어쓰기) 못 함
}

final class Utility { }        // 아무도 상속 못 함
class MyUtil extends Utility { }   // ❌ 에러
```
`String` 이 바로 `final class` 예요. 아무도 String 을 상속해서 이상하게 바꿀 수 없어요.

### 정리표
| 붙이는 곳 | 뜻 |
|---|---|
| 변수 / 필드 | 값을 **다시 넣을 수 없음** |
| 메서드 | 자식이 **오버라이딩 못 함** |
| 클래스 | **상속 못 함** |

---

## 6. 상수 — static final

```java
public class Policy {
    public static final int MAX_LOGIN_ATTEMPTS = 5;
    public static final double VAT_RATE = 0.1;
    public static final String DEFAULT_GRADE = "BRONZE";
}

if (attempts >= Policy.MAX_LOGIN_ATTEMPTS) { ... }
```
- `static` = 객체마다 만들 필요 없이 **하나만**
- `final` = **안 바뀜**
- 이름은 **대문자 + 밑줄**

### 왜 숫자를 그냥 안 쓰고 상수로?
```java
if (attempts >= 5) { ... }                        // 😐 5 가 뭐지? (매직 넘버)
if (attempts >= MAX_LOGIN_ATTEMPTS) { ... }       // ✅ 뜻이 보임, 바꿀 땐 한 곳만
```

---

## 7. 불변 객체 (Immutable Object) — 만든 뒤 절대 안 바뀌는 객체

```java
public final class Money {                 // ① 상속 금지
    private final int amount;              // ② 모든 필드 private final

    public Money(int amount) {
        this.amount = amount;
    }

    public int getAmount() {               // ③ setter 없음
        return amount;
    }

    public Money plus(Money other) {       // ④ 바꾸는 대신 "새 객체" 를 돌려줌
        return new Money(this.amount + other.amount);
    }
}

Money a = new Money(1000);
Money b = a.plus(new Money(500));
// a 는 여전히 1000, b 는 1500
```
### 불변 객체가 좋은 이유
| 장점 | 설명 |
|---|---|
| **예측 가능** | 어디로 넘겨도 누가 몰래 바꿀 수 없음 |
| **여러 스레드에서 안전** | 바뀌지 않으니 동시에 읽어도 문제없음 ([24장](24-스레드와동시성기초.md)) |
| 캐시·Map 의 키로 안전 | 키가 바뀌어서 못 찾는 일이 없음 |

> 💡 자바의 `String`, `Integer`, `LocalDate` 가 전부 불변 객체예요. `"abc".toUpperCase()` 는 원본을 바꾸지 않고 **새 문자열**을 돌려주죠.
> 💡 그리고 **`record`** 를 쓰면 불변 객체를 한 줄로 만들 수 있어요 → [18장](18-enum과record.md)

---

## 8. static 블록 & 초기화 순서 (참고)

```java
class Config {
    static final Map<String, String> SETTINGS = new HashMap<>();

    static {                         // 클래스가 처음 쓰일 때 딱 한 번 실행
        SETTINGS.put("mode", "dev");
    }
}
```
실무에선 드물어요. "이런 것도 있구나" 정도만.

---

## ✏️ 연습문제

> 📝 **직접 풀고 자동 채점까지:** 빈 과제 파일 [`HwBankAccount.java`](../src/main/java/com/example/demo/homework/javabasics/HwBankAccount.java) → `./gradlew homework -Phw=java` ([과제 하는 법](../과제하는법.md))

**1.** `Product` 클래스에 만들어진 상품 개수를 세는 `static` 카운터를 추가하고, 각 상품에 1, 2, 3... 순서대로 `id` 를 자동으로 붙이세요. `id` 는 바뀌면 안 돼요.

<details>
<summary>정답 보기</summary>

```java
class Product {
    private static long sequence = 0;      // 모두가 공유하는 번호표 기계
    private final long id;                 // 각자 받은 번호 (불변)
    private final String name;

    Product(String name) {
        sequence++;
        this.id = sequence;
        this.name = name;
    }

    public long getId() { return id; }
    public String getName() { return name; }
}

new Product("키보드").getId();   // 1
new Product("마우스").getId();   // 2
```
우리 `lesson4` 의 Todo 저장소에서 id 를 1, 2, 3... 으로 붙이던 것과 같은 원리예요.
</details>

**2.** 다음 코드에서 에러가 나는 줄은?
```java
class Counter {
    int value;
    static int total;

    static void reset() {
        total = 0;     // ①
        value = 0;     // ②
    }

    void increase() {
        value++;       // ③
        total++;       // ④
    }
}
```

<details>
<summary>정답 보기</summary>

**②** — static 메서드 안에서는 인스턴스 필드 `value` 를 쓸 수 없어요 (어느 객체의 value 인지 모름).
④ 는 괜찮아요. 인스턴스 메서드에서는 static 필드도 쓸 수 있어요.
</details>

**3.** 다음 코드는 컴파일될까요?
```java
final StringBuilder sb = new StringBuilder("안녕");
sb.append("하세요");
System.out.println(sb);
```

<details>
<summary>정답 보기</summary>

✅ 컴파일되고 `안녕하세요` 가 출력돼요.
`final` 은 `sb` 가 **다른 객체를 가리키지 못하게** 할 뿐, 객체의 **내용을 바꾸는 것**(append)은 막지 않아요. `sb = new StringBuilder();` 는 에러예요.
</details>

**4.** 원(Circle) 넓이를 구하는 클래스를 만드세요. 원주율은 상수 `PI = 3.14159`, 넓이 계산은 객체 없이 쓸 수 있게 `static double area(double radius)` 로.

<details>
<summary>정답 보기</summary>

```java
class CircleUtil {
    public static final double PI = 3.14159;

    public static double area(double radius) {
        return PI * radius * radius;
    }
}

System.out.println(CircleUtil.area(2));   // 12.56636
```
(실제로는 `Math.PI` 가 이미 있어요!)
</details>

---

## ✅ 정리
- **static** = 클래스에 **하나**, 모든 객체가 **공유** (교실 칠판)
- static 메서드는 `클래스.메서드()` 로 부르고, **인스턴스 필드·this 를 못 씀**
- `main` 이 static 인 이유 = 시작할 땐 **객체가 없으니까**
- static 은 **상수, 도구 메서드**에만. 바뀌는 데이터를 static 에 두면 위험
- **final** = 변수(재대입 ❌), 메서드(오버라이딩 ❌), 클래스(상속 ❌)
- final 참조는 **가리키는 대상만 고정**, 내용은 바뀔 수 있음
- **상수** = `static final` + 대문자 이름
- **불변 객체** = private final 필드 + setter 없음 + 바꿀 땐 새 객체 (`String`, `record`)
- 스프링의 `private final` + `@RequiredArgsConstructor` = 생성자로 받아서 **안 바뀌게**

---

👈 이전: [09. 생성자와 캡슐화](09-생성자와캡슐화.md) · 👉 다음: [11. 상속](11-상속.md)
