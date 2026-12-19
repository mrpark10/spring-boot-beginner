# 8강. 데이터베이스 연결 — Spring Data JPA ⭐

📄 **예제 파일**
- `src/main/resources/db/migration/V1__create_library_tables.sql` — 테이블 설계도
- `src/main/resources/db/migration/V2__insert_sample_data.sql` — 연습 데이터
- `src/main/java/com/example/demo/lesson8/` — `Book`, `BookJpaRepository`, `BookJpaService`, `BookRequest`, `BookPatchRequest`, `BookResponse`, `Lesson8Controller`

## 🎯 이번 시간 목표
- 5강의 `List` 창고를 **진짜 데이터베이스** 로 바꿔요
- **엔티티(@Entity)** = 테이블 한 줄을 자바 객체로 다루는 법을 알아요
- **`JpaRepository`** 인터페이스만 만들면 저장·조회 코드가 생기는 걸 봐요
- **`@Transactional`** 과 **변경 감지** (save 안 해도 UPDATE 되는 마법)를 이해해요
- 콘솔에 찍히는 **SQL** 을 읽을 수 있어요

> 🗄️ SQL 이 처음이면 [데이터베이스 과정 1~4장](../데이터베이스/00-커리큘럼.md) 을 같이 보세요. 이 강의는 "스프링에서 DB 쓰기" 에 집중해요.

---

## 1. 왜 DB 가 필요해요?

| | 5강 (`List`) | 8강 (DB) |
|---|---|---|
| 서버를 끄면 | 💨 전부 사라짐 | 남아 있음 (H2 메모리 모드는 예외 — 아래 참고) |
| 서버가 2대면 | 각자 다른 List → 데이터가 따로 놂 | 같은 DB 를 같이 봄 |
| 10만 권에서 검색 | 처음부터 끝까지 반복문 | 인덱스로 순식간에 |
| 두 사람이 동시에 수정 | 꼬일 수 있음 | 트랜잭션으로 안전하게 |

### 이 프로젝트의 DB 구성
```
내 컴퓨터 (공부용)                       AWS (운영용, AWS 배포 7장)
┌────────────────────────┐              ┌────────────────────────┐
│ H2 (메모리 DB)          │              │ MySQL (Amazon RDS)     │
│ - 설치 필요 없음          │   같은 코드   │ - 진짜 서버 DB           │
│ - MySQL 흉내 모드        │ ───────────▶ │ - 데이터가 계속 남음      │
│ - 서버 끄면 초기화 ♻️     │   설정만 교체 │                         │
└────────────────────────┘              └────────────────────────┘
```
> 💡 H2 를 **메모리 모드** 로 써서 서버를 다시 켜면 V2 의 연습 데이터로 **깨끗하게 초기화** 돼요. 연습할 땐 오히려 편해요!

---

## 2. 준비물 — build.gradle 과 설정

### 2-1. 장바구니(build.gradle)에 추가된 것
```groovy
implementation 'org.springframework.boot:spring-boot-starter-data-jpa'  // JPA
implementation 'org.springframework.boot:spring-boot-starter-flyway'    // 테이블 설계도 실행기
implementation 'org.springframework.boot:spring-boot-h2console'         // 브라우저로 DB 보기
runtimeOnly 'com.h2database:h2'                  // 공부용 DB
runtimeOnly 'com.mysql:mysql-connector-j'        // 운영용 MySQL 연결 부품
```

### 2-2. 설정(application.properties)
```properties
spring.datasource.url=jdbc:h2:mem:demo;MODE=MySQL;DATABASE_TO_LOWER=TRUE
spring.datasource.username=sa
spring.datasource.password=

spring.jpa.hibernate.ddl-auto=validate     # 테이블은 Flyway 가, JPA 는 "맞는지 검사만"
spring.jpa.open-in-view=false
spring.jpa.show-sql=true                   # 실행되는 SQL 을 콘솔에 보여 줘요 ⭐
spring.jpa.properties.hibernate.format_sql=true
spring.h2.console.enabled=true
```

| 설정 | 쉬운 뜻 |
|---|---|
| `jdbc:h2:mem:demo` | H2 를 **메모리(mem)** 에 `demo` 라는 이름으로 |
| `MODE=MySQL` | MySQL 문법 흉내 → 나중에 MySQL 로 옮기기 쉬워요 |
| `ddl-auto=validate` | 엔티티와 테이블 모양이 **다르면 서버가 안 켜져요** (실수를 일찍 발견) |
| `show-sql=true` | 공부할 때 필수! JPA 가 대신 만든 SQL 을 보여 줘요 |

### 2-3. 테이블 설계도 — Flyway
```
src/main/resources/db/migration/
├── V1__create_library_tables.sql   ← CREATE TABLE books, members, loans
└── V2__insert_sample_data.sql      ← 연습용 책 5권, 회원 2명
```
서버가 켜질 때 Flyway 가 **"아직 실행 안 한 파일만" 순서대로** 실행해요. (어디까지 했는지는 DB 의 `flyway_schema_history` 표에 적어 둬요)

```sql
CREATE TABLE books (
    id     BIGINT       NOT NULL AUTO_INCREMENT,
    title  VARCHAR(200) NOT NULL,
    author VARCHAR(100),
    price  INT          NOT NULL DEFAULT 0,
    stock  INT          NOT NULL DEFAULT 1,
    PRIMARY KEY (id)
);
```
> ⚠️ **한 번 실행된 V 파일은 절대 고치지 마세요!** 고치면 Flyway 가 "설계도가 바뀌었어요!" 하고 서버를 안 켜요. 바꿀 게 생기면 `V3__add_isbn.sql` 처럼 **새 파일** 을 만들어요. (Git 커밋처럼 쌓아 가요)

### 💬 왜 `ddl-auto=create` 를 안 써요?
인터넷 예제는 `ddl-auto=create`(또는 `update`)로 JPA 가 테이블을 **알아서** 만들게 해요. 편하지만:
- 운영 DB 에서 켜면 **테이블을 지우고 다시 만들어서 데이터가 날아갈 수 있어요** 😱
- 어떤 SQL 이 실행됐는지 기록이 안 남아요

그래서 처음부터 **"설계도는 SQL 파일(Flyway), JPA 는 검사만(validate)"** 습관을 들여요. 자세한 건 [데이터베이스 14장](../데이터베이스/14-MySQL실전.md).

---

## 3. 📄 Book.java — 엔티티 (테이블 한 줄 = 객체 하나)

```java
@Entity
@Table(name = "books")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Book {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 200)
    private String title;

    @Column(length = 100)
    private String author;

    @Column(nullable = false)
    private int price;

    @Column(nullable = false)
    private int stock;

    public Book(String title, String author, int price, int stock) { ... }

    public void changeInfo(String title, String author, Integer price) { ... }  // PATCH
    public void decreaseStock() { ... }   // 9강: 대출
    public void increaseStock() { ... }   // 9강: 반납
}
```

```
 books 테이블                                   Book 객체
┌────┬────────────┬────────┬───────┬───────┐
│ id │ title      │ author │ price │ stock │    book.getId()    → 1
├────┼────────────┼────────┼───────┼───────┤    book.getTitle() → "자바의 정석"
│ 1  │ 자바의 정석  │ 남궁성   │ 30000 │ 3     │ ◀──▶ 한 줄 = 객체 하나
│ 2  │ 스프링 부트… │ 김스프링 │ 28000 │ 2     │
└────┴────────────┴────────┴───────┴───────┘
```

| 스티커 | 쉬운 설명 |
|---|---|
| `@Entity` | "이 클래스는 DB 표와 짝이에요" — JPA 가 관리해요 |
| `@Table(name = "books")` | 짝꿍 테이블 이름 |
| `@Id` | 기본키(PK) — 한 줄을 구별하는 번호 |
| `@GeneratedValue(IDENTITY)` | id 는 DB 가 1, 2, 3 ... 자동으로 (AUTO_INCREMENT) |
| `@Column(nullable = false, length = 200)` | 칸 규칙. 테이블의 `NOT NULL`, `VARCHAR(200)` 과 맞춰요 |
| `@NoArgsConstructor(access = PROTECTED)` | JPA 는 **빈 객체를 먼저 만들고** 값을 채워요 → 기본 생성자 필수. 우리가 함부로 못 쓰게 protected |

### 🤔 왜 `@Setter` 가 없어요?
```java
book.setStock(-5);        // ❌ 아무 데서나 이상한 값 넣기 가능
book.decreaseStock();     // ✅ "재고가 0이면 안 됨" 규칙을 객체 스스로 지켜요
```
엔티티는 **의미 있는 메서드로만** 바꾸게 하는 게 실무 습관이에요.

### 칸 이름 짓기 규칙 (자동 변환)
자바는 `camelCase`, DB 는 `snake_case` 를 써요. 스프링 부트가 알아서 바꿔 줘요.
```
loanedAt  ↔  loaned_at
memberId  ↔  member_id
```

---

## 4. 📄 BookJpaRepository.java — 인터페이스만 만들면 끝!

```java
public interface BookJpaRepository extends JpaRepository<Book, Long> {

    List<Book> findByAuthor(String author);
    List<Book> findByTitleContaining(String keyword);
    List<Book> findByPriceLessThanEqualOrderByPriceAsc(int maxPrice);

    @Query("SELECT b FROM Book b WHERE b.stock > 0 AND b.price BETWEEN :min AND :max")
    List<Book> findAvailableInPriceRange(@Param("min") int min, @Param("max") int max);
}
```
**클래스가 아니라 인터페이스** 예요. 구현(진짜 코드)은 서버가 켜질 때 **스프링이 만들어서 빈으로 등록** 해요!

### 4-1. 공짜로 생기는 메서드
| 메서드 | 실행되는 SQL |
|---|---|
| `save(book)` | id 가 없으면 `INSERT`, 있으면 `UPDATE` |
| `findById(1L)` | `SELECT ... WHERE id = 1` → `Optional<Book>` |
| `findAll()` | `SELECT ... FROM books` |
| `count()` | `SELECT COUNT(*) FROM books` |
| `existsById(1L)` | 있는지만 확인 |
| `delete(book)`, `deleteById(1L)` | `DELETE ... WHERE id = ?` |

### 4-2. ⭐ 이름으로 쿼리 만들기 (쿼리 메서드)
메서드 **이름 규칙** 만 지키면 SQL 을 대신 만들어 줘요.

| 메서드 이름 | 만들어지는 WHERE |
|---|---|
| `findByAuthor(a)` | `author = ?` |
| `findByTitleContaining(k)` | `title LIKE '%k%'` |
| `findByTitleStartingWith(k)` | `title LIKE 'k%'` |
| `findByPriceLessThanEqual(p)` | `price <= ?` |
| `findByPriceBetween(a, b)` | `price BETWEEN ? AND ?` |
| `findByAuthorAndPrice(a, p)` | `author = ? AND price = ?` |
| `findByAuthorOrTitle(a, t)` | `author = ? OR title = ?` |
| `findByAuthorIsNull()` | `author IS NULL` |
| `findByStockGreaterThan(0)` | `stock > 0` |
| `...OrderByPriceDesc` | `ORDER BY price DESC` |
| `findTop3ByOrderByPriceDesc()` | `ORDER BY price DESC LIMIT 3` |
| `countByAuthor(a)` | `SELECT COUNT(*) ... WHERE author = ?` |
| `existsByTitle(t)` | 있는지 (true/false) |

> 💡 칸 이름을 틀리게 쓰면(`findByTitel`) **서버가 아예 안 켜져요.** 실수를 빨리 알려 줘서 오히려 좋아요.

### 4-3. 이름이 너무 길면 `@Query` (JPQL)
```java
@Query("SELECT b FROM Book b WHERE b.stock > 0 AND b.price BETWEEN :min AND :max")
```
- SQL 과 거의 같지만 **테이블 이름(books)이 아니라 엔티티 이름(Book)**, **칸 이름이 아니라 필드 이름** 을 써요
- `:min` 자리에 `@Param("min")` 값이 들어가요 (SQL 인젝션 걱정 없음)

---

## 5. 📄 BookJpaService.java — `@Transactional` 과 변경 감지

```java
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)          // 기본은 "읽기 전용"
public class BookJpaService {

    private final BookJpaRepository bookJpaRepository;

    @Transactional                       // 쓰는 메서드만 따로
    public BookResponse create(BookRequest request) {
        Book book = new Book(request.title(), request.author(), request.price(), request.stock());
        Book saved = bookJpaRepository.save(book);   // INSERT → id 가 채워져서 돌아와요
        return BookResponse.from(saved);
    }

    @Transactional
    public BookResponse patch(Long id, BookPatchRequest request) {
        Book book = getBook(id);
        book.changeInfo(request.title(), request.author(), request.price());
        return BookResponse.from(book);   // save() 를 안 불렀는데 UPDATE 가 나가요! 🪄
    }
```

### 5-1. `@Transactional` = "한 묶음으로 처리해 줘"
```
메서드 시작 ──▶ 트랜잭션 시작 (BEGIN)
   │  SELECT ...
   │  UPDATE ...
   ▼
정상 종료   ──▶ COMMIT   (전부 확정 ✅)
예외 발생   ──▶ ROLLBACK (전부 없던 일 ↩️)
```
트랜잭션이 왜 중요한지는 9강의 대출(재고 -1 + 기록 추가)에서 확실히 느낄 거예요. 원리는 [데이터베이스 11장](../데이터베이스/11-트랜잭션과동시성.md).

### 5-2. ⭐ 변경 감지 (Dirty Checking)
JPA 는 트랜잭션 안에서 꺼낸 엔티티의 **처음 모습을 사진 찍어 둬요** 📸.
메서드가 끝날 때 지금 모습과 비교해서 **달라진 칸이 있으면 UPDATE 를 알아서** 보내요.
```
getBook(1)        → SELECT  (📸 price=30000 사진 찍기)
changeInfo(…1…)   → 객체의 price 를 1 로 (아직 SQL 없음)
메서드 끝         → 📸 와 비교: price 가 바뀌었네! → UPDATE books SET price=1 ... WHERE id=1
```
> 이렇게 JPA 가 엔티티를 지켜보는 공간을 **영속성 컨텍스트** 라고 해요. 트랜잭션 **밖** 에서 바꾸면 아무 일도 안 일어나요!

### 5-3. 왜 엔티티를 그대로 돌려주지 않고 `BookResponse` 로 바꿔요?
```java
public record BookResponse(Long id, String title, String author, int price, int stock, boolean available) {
    public static BookResponse from(Book book) { ... }
}
```
1. 엔티티에 내부용 칸(메모, 비밀번호 ...)이 추가되면 손님에게 **몰래 새어 나가요**
2. 9강의 연관관계 때문에 JSON 이 **끝없이 이어지거나 에러** 가 날 수 있어요
3. 화면이 원하는 값(`available`)을 계산해서 넣기 좋아요

→ **"DB 용 객체(엔티티)" 와 "응답용 객체(DTO)" 는 나눠요.**

---

## 6. 🧪 해보기

### 6-1. API 호출 (`requests.http` 8강)
| 요청 | 결과 |
|---|---|
| `GET /lesson8/books` | V2 연습 데이터 5권 |
| `GET /lesson8/books?keyword=자바` | `자바의 정석` |
| `POST /lesson8/books` `{"title":"새 책","author":"나","price":15000,"stock":2}` | **201**, id=6 |
| `PATCH /lesson8/books/1` `{"price":27000}` | 가격만 바뀜 |
| `POST /lesson8/books` `{"title":""}` | **400** — 제목 `@NotBlank`, 가격·재고 `@NotNull` 위반 |
| `DELETE /lesson8/books/5` | **204** |

### 6-2. 콘솔에서 SQL 읽기 ⭐
`PATCH /lesson8/books/1` 을 보내면 IntelliJ Run 창에 이렇게 나와요.
```sql
Hibernate:
    select b1_0.id, b1_0.author, b1_0.price, b1_0.stock, b1_0.title
    from books b1_0
    where b1_0.id=?
Hibernate:
    update books
    set author=?, price=?, stock=?, title=?
    where id=?
```
- `b1_0` 은 JPA 가 붙인 별명(alias)이에요
- `?` 자리에 값이 들어가요 (PreparedStatement — [데이터베이스 12장](../데이터베이스/12-자바에서SQL-JDBC.md))
- `save()` 를 안 불렀는데 `update` 가 나간 것 → 변경 감지!

### 6-3. H2 콘솔로 DB 직접 보기
1. 서버 켜고 브라우저에서 `http://localhost:8080/h2-console`
2. **JDBC URL** 칸을 `jdbc:h2:mem:demo` 로 바꾸기 (User `sa`, 비밀번호 빈칸) → **Connect**
3. `SELECT * FROM books;` 실행 → API 로 만든 책이 진짜 표에 들어 있어요!
4. `SELECT * FROM flyway_schema_history;` → Flyway 가 실행한 V1, V2 기록

---

## 7. 🔍 더 깊이 — 5강과 무엇이 바뀌었나 (계층 분리의 보상)

| 파일 | 5강 | 8강 |
|---|---|---|
| Controller | 주소·상태코드 | **거의 그대로** (+ `@Valid`) |
| Service | 규칙 | **거의 그대로** (+ `@Transactional`) |
| Repository | `List` 로 직접 구현 (50줄) | **인터페이스 한 줄** |
| Book | 평범한 클래스 | `@Entity` |

5강에서 "Repository 만 바꾸면 된다" 고 했던 게 진짜였죠? 🎉

### JPA, Hibernate, Spring Data JPA — 다 같은 거예요?
| 이름 | 정체 | 비유 |
|---|---|---|
| **JPA** | "자바 객체 ↔ DB 표" 를 어떻게 다룰지 정한 **약속(표준 문서)** | 운전면허 규칙 |
| **Hibernate** | JPA 약속을 실제로 구현한 **라이브러리** | 실제 자동차 |
| **Spring Data JPA** | Hibernate 를 더 편하게 — `JpaRepository`, 쿼리 메서드 | 자율주행 기능 |

---

## 😱 자주 하는 실수

| 에러 / 증상 | 원인 | 해결 |
|---|---|---|
| `Schema-validation: missing table [books]` | 엔티티는 있는데 테이블이 없음 | V 파일에 `CREATE TABLE` 추가 |
| `Schema-validation: wrong column type ... found [integer], but expecting [bigint]` | 엔티티 타입과 테이블 타입이 다름 | `Long`↔`BIGINT`, `int`↔`INT` 맞추기 |
| `Validate failed: Migrations have failed validation` / checksum mismatch | 이미 실행된 V 파일을 고침 | 원래대로 되돌리고 새 V 파일로 |
| `No default constructor for entity` | 기본 생성자 없음 | `@NoArgsConstructor(access = PROTECTED)` |
| `No property 'titel' found for type 'Book'` | 쿼리 메서드 이름 오타 | 필드 이름 그대로 |
| 값을 바꿨는데 DB 에 반영 안 됨 | `@Transactional` 이 없는 메서드에서 바꿈 | 쓰는 메서드에 `@Transactional` |
| H2 콘솔에 테이블이 없음 | JDBC URL 이 `jdbc:h2:~/test` (기본값) | `jdbc:h2:mem:demo` 로 |

---

## ✏️ 연습 문제

> 📝 **과제 파일**: `src/main/java/com/example/demo/homework/hw8/Hw8BookRepository.java` 에 빈칸이 준비돼 있어요. 문제와 주소(`/lessonN` 대신 `/hwN`)는 파일 맨 위에 적혀 있어요. 풀고 나서 `./gradlew homework -Phw=8` 로 채점! ([과제 하는 법](../과제하는법.md))

**1.** `BookJpaRepository` 에 다음 쿼리 메서드를 추가하세요.
① 저자 이름에 키워드가 들어간 책 ② 재고가 0 인 책 ③ 가장 비싼 책 3권

<details>
<summary>정답 보기</summary>

```java
List<Book> findByAuthorContaining(String keyword);   // ①
List<Book> findByStock(int stock);                   // ② findByStock(0)
List<Book> findTop3ByOrderByPriceDesc();             // ③
```
</details>

**2.** 책에 `isbn` (13자리 글자, 겹치면 안 됨, 없어도 됨) 칸을 추가하세요. 어떤 파일들을 고쳐야 할까요?

<details>
<summary>정답 보기</summary>

① **새 Flyway 파일** `V3__add_book_isbn.sql` (V1 은 고치지 않기!)
```sql
ALTER TABLE books ADD COLUMN isbn VARCHAR(13);
ALTER TABLE books ADD CONSTRAINT uk_books_isbn UNIQUE (isbn);
```
② `Book` 엔티티에 필드
```java
@Column(length = 13, unique = true)
private String isbn;
```
③ `BookRequest`(+ `@Size(min = 13, max = 13)`), `BookResponse`, 생성자에 칸 추가
서버를 켜면 `ddl-auto=validate` 가 엔티티와 테이블이 맞는지 검사해 줘요.
</details>

**3.** `GET /lesson8/books/available?min=10000&max=30000` 을 만들어 `findAvailableInPriceRange` 를 써 보세요. (Service 를 거쳐서!)

<details>
<summary>정답 보기</summary>

```java
// BookJpaService
public List<BookResponse> findAvailable(int min, int max) {
    return bookJpaRepository.findAvailableInPriceRange(min, max).stream()
            .map(BookResponse::from)
            .toList();
}

// Lesson8Controller
@GetMapping("/available")
public List<BookResponse> available(@RequestParam int min, @RequestParam int max) {
    return bookJpaService.findAvailable(min, max);
}
```
⚠️ `/available` 이 `/{id}` 와 헷갈리지 않을까요? 스프링은 **글자가 정확히 일치하는 주소를 먼저** 골라서 괜찮아요.
</details>

**4.** 아래 코드에서 가격이 DB 에 반영될까요? 이유는?
```java
public void discount(Long id) {               // @Transactional 없음
    Book book = bookJpaRepository.findById(id).orElseThrow();
    book.changeInfo(null, null, 1000);
}
```

<details>
<summary>정답 보기</summary>

**반영 안 돼요.** 변경 감지는 **트랜잭션이 끝날 때** 일어나는데, 이 메서드엔 트랜잭션이 없어서 사진(📸)을 비교할 시점이 없어요. 메서드에 `@Transactional` 을 붙이면 UPDATE 가 나가요. (클래스에 `@Transactional(readOnly = true)` 만 있다면? readOnly 라서 역시 반영 안 돼요!)
</details>

---

## ✅ 정리
- **엔티티** (`@Entity`) = 테이블 한 줄 ↔ 객체 하나. `@Id`, `@GeneratedValue`, `@Column`
- **`JpaRepository<엔티티, id타입>`** 상속 → `save`, `findById`, `findAll`, `delete` 공짜
- **쿼리 메서드**: `findByTitleContaining`, `findByPriceLessThanEqualOrderByPriceAsc` ... 이름이 곧 SQL
- **`@Transactional`**: 묶음 처리 + **변경 감지** (트랜잭션 안에서 값만 바꾸면 UPDATE)
- 테이블은 **Flyway V 파일**, JPA 는 `ddl-auto=validate` 로 검사만
- 응답은 엔티티 대신 **DTO(`BookResponse`)**
- 콘솔 SQL 과 H2 콘솔(`/h2-console`)로 **눈으로 확인** 하는 습관

---

👈 이전: [7강. 검증과 예외 처리](07-검증과예외처리.md) · 👉 다음: [9강. 연관관계와 트랜잭션](09-연관관계와트랜잭션.md)
