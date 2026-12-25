# 13. String과 래퍼 클래스

## 🎯 이 장을 마치면
- 문자열을 자르고, 찾고, 바꾸고, 나누는 메서드를 쓸 수 있어요
- **`==` 와 `equals()`** 의 차이를 확실히 알아요
- String 이 **불변**이라는 것과 `StringBuilder` 를 알아요
- `int` 와 `Integer`, `long` 과 `Long` 의 차이 (**래퍼 클래스**) 를 알아요
- 오토박싱과 그 함정(**`Long` 을 `==` 로 비교하면 안 되는 이유**)을 알아요

💻 실행 코드: `javabasics/ch13/Ch13Strings.java`

---

## 1. String 은 글자들이 줄 선 객체

```
 "Hello"
  ┌───┬───┬───┬───┬───┐
  │ H │ e │ l │ l │ o │
  └───┴───┴───┴───┴───┘
    0   1   2   3   4      ← 배열처럼 0 부터 번호
```
- `String` 은 **클래스**예요 (대문자로 시작). 그런데 너무 자주 써서 `new` 없이 `"..."` 로 만들 수 있게 해줬어요
- 안에 **메서드가 엄청 많아요** ✨

---

## 2. 자주 쓰는 String 메서드

### 2-1. 길이, 글자 꺼내기
```java
String s = "Hello Java";
s.length()          // 10 (공백 포함, 메서드라서 괄호 O — 배열의 length 는 괄호 X)
s.charAt(0)         // 'H' (0번째 글자, char 타입)
s.charAt(s.length() - 1)   // 'a' (마지막 글자)
s.isEmpty()         // false (길이가 0 인가?)
"   ".isBlank()     // true  (공백뿐인가? — 입력값 검사에 자주 씀 ⭐)
```

### 2-2. 찾기
```java
String email = "chulsu@gmail.com";
email.contains("@")          // true  (포함하나?)
email.startsWith("chul")     // true  (~로 시작하나?)
email.endsWith(".com")       // true  (~로 끝나나?)
email.indexOf("@")           // 6     (처음 나오는 위치, 없으면 -1)
email.lastIndexOf(".")       // 12
```

### 2-3. 자르기
```java
String email = "chulsu@gmail.com";
email.substring(0, 6)        // "chulsu"   (0 이상 6 미만)
email.substring(7)           // "gmail.com" (7 부터 끝까지)

// 응용: @ 앞부분(아이디) 꺼내기
String id = email.substring(0, email.indexOf("@"));    // "chulsu"
```
> 💡 `substring(시작, 끝)` 에서 **끝은 포함 안 돼요** (시작 ≤ i < 끝). 자바에서 범위는 대부분 이 규칙이에요.

### 2-4. 바꾸기
```java
"Hello".toUpperCase()              // "HELLO"
"Hello".toLowerCase()              // "hello"
"  hi  ".strip()                   // "hi"  (앞뒤 공백 제거. trim() 의 개선판)
"010-1234-5678".replace("-", "")   // "01012345678"
"ab".repeat(3)                     // "ababab"
```

### 2-5. 나누기 & 합치기
```java
String csv = "사과,바나나,포도";
String[] fruits = csv.split(",");          // ["사과", "바나나", "포도"]

String joined = String.join(" / ", fruits); // "사과 / 바나나 / 포도"
```

### 2-6. 비교
```java
"apple".equals("apple")              // true
"Apple".equalsIgnoreCase("apple")    // true  (대소문자 무시)
"apple".compareTo("banana")          // 음수  (사전순으로 앞) → 정렬에 쓰임
```

### 2-7. 포맷
```java
String msg = String.format("%s님의 점수는 %d점입니다", "철수", 90);
String msg2 = "%s님의 점수는 %d점입니다".formatted("철수", 90);   // 자바 15+
```

### 한눈에
| 하고 싶은 것 | 메서드 |
|---|---|
| 길이 | `length()` |
| 비었나 / 공백뿐인가 | `isEmpty()` / `isBlank()` |
| 포함? | `contains()`, `startsWith()`, `endsWith()` |
| 위치 | `indexOf()` |
| 자르기 | `substring()` |
| 공백 제거 | `strip()` |
| 바꾸기 | `replace()`, `toUpperCase()` |
| 나누기 / 합치기 | `split()` / `String.join()` |
| 같은지 | `equals()` ⭐ |

---

## 3. ⭐ `==` vs `equals()` — 면접 단골, 버그 단골

```java
String a = "hello";
String b = "hello";
String c = new String("hello");

a == b          // true   😮 (왜인지는 아래에서)
a == c          // false  😱
a.equals(c)     // true   ✅
```
| | `==` | `equals()` |
|---|---|---|
| 비교하는 것 | **같은 객체인가?** (주소) | **내용이 같은가?** |
| 🐟 비유 | "이 붕어빵이 **그** 붕어빵이야?" | "둘 다 **팥** 붕어빵이야?" |

```
 a ──┐
     ├──▶ "hello"  (문자열 상수 풀에 하나만 저장)
 b ──┘
 c ─────▶ "hello"  (new 로 따로 만든 다른 객체)
```
- 따옴표로 만든 같은 문자열은 자바가 **재사용**해서 `a == b` 가 우연히 true 예요 (문자열 상수 풀)
- 하지만 사용자 입력, DB 에서 읽은 값, 계산한 값은 **새 객체**라서 `==` 가 false 가 돼요

```java
String input = scanner.nextLine();   // 사용자가 "yes" 입력
if (input == "yes") { }              // 😱 false! 실행 안 됨
if (input.equals("yes")) { }         // ✅
```
> 🚨 **규칙: 문자열(그리고 모든 객체)은 무조건 `equals()` 로 비교.** `==` 는 기본 타입(int, double, boolean...)에만.

### null 안전하게 비교하기
```java
String input = null;
input.equals("yes")      // 💥 NullPointerException
"yes".equals(input)      // ✅ false (상수를 앞에!)
Objects.equals(input, "yes")   // ✅ 둘 다 null 이어도 안전 (java.util.Objects)
```

---

## 4. String 은 불변 (Immutable)

```java
String s = "hello";
s.toUpperCase();
System.out.println(s);     // hello 😮 (안 바뀜!)

s = s.toUpperCase();       // 결과를 다시 받아야 함
System.out.println(s);     // HELLO
```
String 메서드는 **원본을 바꾸지 않고 새 문자열을 돌려줘요.** ([10장](10-static과final.md) 의 불변 객체)

### 😱 반복문에서 + 로 이어 붙이면 느려요
```java
String result = "";
for (int i = 0; i < 10000; i++) {
    result += i;          // 매번 새 String 객체를 만들어서 버림 → 느림
}
```

### ✅ StringBuilder — 바꿀 수 있는 문자열
```java
StringBuilder sb = new StringBuilder();
for (int i = 0; i < 10000; i++) {
    sb.append(i);         // 같은 객체에 계속 붙임 → 빠름
}
String result = sb.toString();

// 다른 기능들
new StringBuilder("hello").reverse().toString()   // "olleh"
new StringBuilder("abc").insert(1, "X")           // "aXbc"
```
> 💡 몇 번 안 붙이는 건 `+` 로 충분해요. **반복문 안에서 많이** 붙일 때만 StringBuilder.

---

## 5. char 다루기

```java
char c = 'A';
Character.isDigit('7')        // true  (숫자인가?)
Character.isLetter('가')       // true  (문자인가?)
Character.isUpperCase('A')    // true
Character.toLowerCase('A')    // 'a'

// 문자열의 글자 하나씩 보기
String pw = "abc123";
int digitCount = 0;
for (char ch : pw.toCharArray()) {
    if (Character.isDigit(ch)) {
        digitCount++;
    }
}
// digitCount = 3  → 비밀번호 규칙 검사에 쓸 수 있죠
```
> 💡 `char` 는 사실 **숫자(유니코드 번호)** 예요. `'A' + 1` → 66, `(char) ('A' + 1)` → `'B'`

---

## 6. 래퍼 클래스 (Wrapper Class) — 기본 타입을 객체로 감싸기

### 왜 필요해요?
기본 타입(`int`, `long`...)은 **객체가 아니라서** 못 하는 게 있어요.
```java
List<int> list;          // ❌ 컬렉션엔 객체만 들어감
List<Integer> list;      // ✅

int id = null;           // ❌ 기본 타입은 null 불가
Long id = null;          // ✅ "아직 id 가 없음" 을 표현 가능
```
🎁 **기본 타입 값을 상자(객체)에 포장**한 게 래퍼 클래스예요.

| 기본 타입 | 래퍼 클래스 |
|---|---|
| `int` | **`Integer`** ⚠️ 이름이 다름 |
| `long` | `Long` |
| `double` | `Double` |
| `boolean` | `Boolean` |
| `char` | **`Character`** ⚠️ 이름이 다름 |
| `byte`, `short`, `float` | `Byte`, `Short`, `Float` |

### 비교
| | `int` (기본) | `Integer` (래퍼) |
|---|---|---|
| 정체 | 값 | **객체** |
| `null` | ❌ | ✅ |
| 컬렉션(`List`)에 | ❌ | ✅ |
| 기본값 (필드) | `0` | `null` |
| 메서드 | 없음 | `Integer.parseInt()`, `compareTo()` 등 |
| 속도/메모리 | 빠르고 가벼움 | 조금 무거움 |

---

## 7. 오토박싱 / 언박싱 — 자동 포장 & 자동 개봉

```java
Integer boxed = 10;        // 오토박싱: int → Integer 자동 포장
int unboxed = boxed;       // 언박싱: Integer → int 자동 개봉

List<Integer> list = new ArrayList<>();
list.add(5);               // 5 (int) 가 자동으로 Integer 로
int first = list.get(0);   // 자동으로 int 로
```
편하지만 **함정이 2개** 있어요. 👇

### 😱 함정 1: null 을 언박싱하면 NullPointerException
```java
Integer count = null;
int n = count;             // 💥 NullPointerException (빈 상자를 열었더니 아무것도 없음)
```

### 😱 함정 2: 래퍼를 `==` 로 비교하면 숫자에 따라 결과가 달라요
```java
Integer a = 127;
Integer b = 127;
System.out.println(a == b);      // true   😮

Integer c = 128;
Integer d = 128;
System.out.println(c == d);      // false  😱😱

System.out.println(c.equals(d)); // true   ✅
```
**왜?** 자바는 **-128 ~ 127** 사이의 Integer 는 미리 만들어두고 **재사용**해요 (캐시). 그 밖의 숫자는 매번 **새 객체**라서 `==`(같은 객체인가?) 가 false 가 돼요.

> 🚨 **실무 사고 단골**: 스프링에서 id 를 `Long` 으로 쓰죠. 
> ```java
> if (book.getId() == id) { }        // 😱 id 가 1~127 이면 되고, 128 부터 갑자기 안 됨!
> if (book.getId().equals(id)) { }   // ✅
> ```
> 테스트 데이터(id 1, 2, 3)에선 잘 되다가 **운영에서 데이터가 쌓이면 터지는** 무서운 버그예요.

### 그래서 언제 뭘 써요?
| 상황 | 추천 |
|---|---|
| 계산, 반복문 카운터, 지역 변수 | **기본 타입** (`int`, `long`) |
| 컬렉션 (`List<Integer>`) | 래퍼 (어쩔 수 없음) |
| **null 이 의미가 있을 때** — DB id (저장 전엔 없음), "값을 안 보냄" | **래퍼** (`Long id`) |
| PATCH 요청 DTO — "안 보낸 필드" 구분 | **래퍼** (`Boolean done`) — `강의/04-CRUD.md` 의 바로 그 이유! |

---

## 8. 래퍼 클래스의 유용한 기능

```java
Integer.parseInt("123")        // 123 (String → int)
Integer.valueOf("123")         // 123 (String → Integer)
Integer.toString(123)          // "123"
Integer.MAX_VALUE              // 2147483647
Integer.MIN_VALUE              // -2147483648
Integer.compare(3, 5)          // 음수 (3 < 5)
Long.parseLong("9999999999")   // 9999999999L
Double.parseDouble("3.14")     // 3.14
Boolean.parseBoolean("true")   // true
```

---

## ✏️ 연습문제

> 📝 **직접 풀고 자동 채점까지:** 빈 과제 파일 [`JavaHw3Core.java`](../src/main/java/com/example/demo/homework/javabasics/JavaHw3Core.java) → `./gradlew homework -Phw=java` ([과제 하는 법](../과제하는법.md))

**1.** 이메일 `"younghee@naver.com"` 에서 아이디(`younghee`)와 도메인(`naver.com`)을 분리해서 출력하세요.

<details>
<summary>정답 보기</summary>

```java
String email = "younghee@naver.com";
int at = email.indexOf("@");
String id = email.substring(0, at);
String domain = email.substring(at + 1);
System.out.println(id + " / " + domain);

// split 으로도 가능
String[] parts = email.split("@");
System.out.println(parts[0] + " / " + parts[1]);
```
</details>

**2.** 전화번호 `"010-1234-5678"` 을 `"010-****-5678"` 로 가리세요.

<details>
<summary>정답 보기</summary>

```java
String phone = "010-1234-5678";
String[] p = phone.split("-");
String masked = p[0] + "-****-" + p[2];
System.out.println(masked);
```
</details>

**3.** 문자열이 **회문**(앞뒤가 같은 말, 예: "level", "토마토")인지 확인하는 메서드를 만드세요.

<details>
<summary>정답 보기</summary>

```java
static boolean isPalindrome(String s) {
    String reversed = new StringBuilder(s).reverse().toString();
    return s.equals(reversed);        // == 가 아니라 equals!
}

isPalindrome("level");   // true
isPalindrome("토마토");   // true
isPalindrome("hello");   // false
```
</details>

**4.** 비밀번호 검사: 8자 이상이고, 숫자를 1개 이상 포함하고, 영문 대문자를 1개 이상 포함하면 true.

<details>
<summary>정답 보기</summary>

```java
static boolean isValidPassword(String pw) {
    if (pw == null || pw.length() < 8) {
        return false;
    }
    boolean hasDigit = false;
    boolean hasUpper = false;
    for (char c : pw.toCharArray()) {
        if (Character.isDigit(c)) hasDigit = true;
        if (Character.isUpperCase(c)) hasUpper = true;
    }
    return hasDigit && hasUpper;
}
```
</details>

**5.** 다음 출력 결과는?
```java
Long x = 100L;
Long y = 100L;
Long z = 1000L;
Long w = 1000L;
System.out.println(x == y);
System.out.println(z == w);
System.out.println(z.equals(w));
```

<details>
<summary>정답 보기</summary>

```
true
false
true
```
`Long` 도 `Integer` 처럼 -128~127 은 캐시돼서 `==` 가 true, 1000 은 서로 다른 객체라 false. **래퍼는 항상 `equals()`!**
</details>

---

## ✅ 정리
- String 메서드: `length`, `isBlank`, `contains`, `indexOf`, `substring(시작, 끝 미포함)`, `split`, `replace`, `strip`
- **문자열 비교는 `equals()`**, `==` 는 같은 객체인지만 봄
- null 안전: `"상수".equals(변수)` 또는 `Objects.equals(a, b)`
- String 은 **불변** → 결과를 다시 받아야 함, 반복 연결은 **StringBuilder**
- **래퍼 클래스** = 기본 타입의 객체 버전 (`Integer`, `Long`, `Double`, `Boolean`, `Character`)
- 래퍼는 **null 가능**, 컬렉션에 들어감
- 오토박싱 함정: **null 언박싱 → NPE**, **래퍼 `==` 비교 → 128 부터 false**

---

👈 이전: [12. 다형성과 인터페이스](12-다형성과인터페이스.md) · 👉 다음: [14. 예외 처리](14-예외처리.md)
