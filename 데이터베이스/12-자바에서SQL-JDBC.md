# 12. 자바에서 SQL — JDBC 와 JdbcTemplate

## 🎯 이 장을 마치면
- 자바 프로그램이 DB 에 SQL 을 보내는 기본 방법(**JDBC**)을 알아요
- **SQL 인젝션** 이 뭔지 직접 보고, **PreparedStatement** 로 막아요
- 스프링의 **JdbcTemplate** 으로 짧게 쓰고, JPA 와 비교해요

💻 실습: `./gradlew -q runDb -Pdemo=DbCh12Jdbc` (또는 `DbCh12Jdbc.java` 열고 ▶)

---

## 1. 자바와 DB 사이의 다리 — JDBC

```
 [자바 코드] ──JDBC API (자바 표준)──▶ [JDBC 드라이버] ──네트워크──▶ [MySQL]
                 Connection                 mysql-connector-j
                 Statement                  (DB 회사가 만든 통역사)
                 ResultSet
```
| 부품 | 하는 일 | 비유 |
|---|---|---|
| **드라이버** | 자바 ↔ 특정 DB 통역 | 통역사 (MySQL 용, H2 용 ...) |
| `Connection` | DB 와 연결된 통화 | 전화 연결 📞 |
| `Statement` / `PreparedStatement` | SQL 을 실어 보내는 것 | 말하기 |
| `ResultSet` | SELECT 결과 (한 줄씩 커서로 읽기) | 받아 적기 |
| **JDBC URL** | 어느 DB 에 어떻게 | `jdbc:mysql://host:3306/library` |

> 💡 JDBC 덕분에 자바 코드는 **DB 종류와 상관없이 같은 모양** 이에요. 드라이버와 URL 만 바꾸면 H2 → MySQL. 스프링 `application.properties` 의 `spring.datasource.url` 이 바로 JDBC URL 이에요.

---

## 2. 날것의 JDBC

```java
List<Book> books = new ArrayList<>();
try (Statement st = conn.createStatement();                                         // ① 말할 준비
     ResultSet rs = st.executeQuery("SELECT id, title, price FROM books WHERE category_id = 2")) { // ② 보내기
    while (rs.next()) {                                                             // ③ 한 줄씩 내려가며
        books.add(new Book(rs.getInt("id"), rs.getString("title"), rs.getInt("price")));  // ④ 칸 꺼내 객체로
    }
}                                                                                   // ⑤ 자동으로 닫기
```
```
===== 1. 날것의 JDBC =====
  Book[id=4, title=자바의 정석, price=30000]
  Book[id=5, title=스프링 부트 입문, price=28000]
  ...
```
| 코드 | 쉬운 설명 |
|---|---|
| `try (...)` | try-with-resources — 끝나면 **자동으로 닫기** (안 닫으면 연결이 새어서 결국 DB 가 멈춰요) |
| `executeQuery` | SELECT 용 → `ResultSet` |
| `executeUpdate` | INSERT/UPDATE/DELETE 용 → 바뀐 줄 수 |
| `rs.next()` | 다음 줄로. 없으면 false |
| `rs.getString("title")` | 지금 줄의 title 칸 |

---

## 3. ⭐ 😱 SQL 인젝션 — 문자열을 + 로 붙이면 생기는 일

로그인 화면에 이름을 받아 회원을 찾는다고 해 봐요.
```java
String sql = "SELECT name, email FROM members WHERE name = '" + input + "'";
```
해커가 이름 칸에 `아무개' OR '1'='1` 을 입력하면?
```
===== 2. 😱 SQL 인젝션 =====
  만들어진 SQL: SELECT name, email FROM members WHERE name = '아무개' OR '1'='1'
  → 이름을 몰라도 '1'='1' 이 항상 참이라 회원 정보가 전부 털려요:
    🔓 김철수 chulsoo@example.com
    🔓 이영희 younghee@example.com
    ... 7명 전부
```
입력이 **SQL 의 일부로 해석** 돼 버렸어요. `'; DROP TABLE members; --` 같은 입력이면 표가 사라질 수도 있어요. 실제로 큰 개인정보 유출 사고의 단골 원인이에요.

### ✅ PreparedStatement — 값은 "자리(?)" 로 따로 보내기
```java
try (PreparedStatement ps = conn.prepareStatement("SELECT name, email FROM members WHERE name = ?")) {
    ps.setString(1, input);   // 1번 ? 자리에 "글자 값" 으로만 넣기
    ...
}
```
```
===== 3. ✅ PreparedStatement =====
  같은 입력으로 찾은 회원: 0명 (안전!)
```
SQL 모양(`WHERE name = ?`)이 **먼저 확정** 되고 값은 나중에 따로 가서, 입력에 따옴표가 있든 뭐가 있든 그냥 **이름 글자** 로 취급돼요.

> ⭐ 규칙: **사용자 입력을 SQL 문자열에 + 로 붙이지 않는다.** 항상 `?` (JPA 는 `:이름` 파라미터, 쿼리 메서드는 자동).
> 정렬 칸처럼 `?` 로 못 넣는 것은 **허용 목록** 으로 검사해요 ([스프링 10강](../강의/10-페이징정렬검색.md) 의 `SORTABLE`).

---

## 4. JdbcTemplate — 스프링이 반복 코드를 대신

날것의 JDBC 는 열고, 보내고, 반복하고, 닫고, 예외 처리하고... 매번 똑같아요. 스프링의 `JdbcTemplate` 이 그걸 대신해요.
```java
// 여러 줄 → 객체 목록 (RowMapper 람다: "한 줄을 이렇게 객체로 바꿔")
List<Book> cheap = jdbc.query(
        "SELECT id, title, price FROM books WHERE price <= ? ORDER BY price",
        (rs, rowNum) -> new Book(rs.getInt("id"), rs.getString("title"), rs.getInt("price")),
        14000);

// 값 하나
Integer overdue = jdbc.queryForObject(
        "SELECT COUNT(*) FROM loans WHERE returned_at IS NULL AND due_date < ?", Integer.class, "2026-12-01");

// INSERT / UPDATE / DELETE → 바뀐 줄 수
int changed = jdbc.update("UPDATE books SET price = price + ? WHERE category_id = ?", 1000, 5);
```
```
===== 4. JdbcTemplate =====
  Book[id=15, title=분류 없는 책, price=0]
  Book[id=12, title=원피스 1, price=5000]
  ...
  연체 건수: 3
  만화책 가격 1000원 인상: 2권
```
스프링 앱에서는 `JdbcTemplate` 이 **빈으로 자동 등록** 돼서 생성자로 받기만 하면 돼요 (`private final JdbcTemplate jdbc;`).

---

## 5. 🔍 세 가지 방법 비교

| | 날것의 JDBC | JdbcTemplate | JPA (Spring Data) |
|---|---|---|---|
| SQL | 직접 | 직접 | **자동 생성** (필요하면 JPQL/네이티브) |
| 반복 코드 | 많음 😩 | 적음 | 거의 없음 |
| 결과 → 객체 | 직접 | RowMapper | **자동** (엔티티) |
| 변경 감지, 연관관계 | ❌ | ❌ | ✅ |
| 어울리는 곳 | 배우기, 특수 상황 | 복잡한 통계 쿼리, 대량 처리 | 일반적인 CRUD ⭐ |

> 💡 실무에서는 **JPA 를 기본** 으로 쓰고, 복잡한 통계·리포트 쿼리는 JdbcTemplate(또는 QueryDSL, MyBatis)을 **섞어** 써요. 어느 쪽이든 결국 DB 에 가는 건 SQL 이에요!

### 커넥션 풀 — 전화를 미리 걸어 두기
DB 연결(Connection)을 만드는 건 느려요 (수십 ms). 그래서 스프링 부트는 **HikariCP** 로 연결 10개 정도를 미리 만들어 두고 **빌려 쓰고 돌려줘요.** `@Transactional` 이 끝나면 돌려줘요. 그래서 트랜잭션이 길면 연결이 모자라요 ([백엔드기초 17](../백엔드기초/17-데이터베이스심화.md)).

---

## 😱 자주 하는 실수

| 실수 | 결과 | 바르게 |
|---|---|---|
| `"... WHERE name = '" + input + "'"` | SQL 인젝션 | `?` + PreparedStatement |
| Connection/ResultSet 안 닫음 | 연결이 새서 결국 `Connection is not available` | try-with-resources (JdbcTemplate 은 자동) |
| `rs.getString()` 을 `rs.next()` 전에 | 에러 | `while (rs.next())` 안에서 |
| `?` 개수와 넣은 값 개수 다름 | 에러 | 순서대로 1부터 |
| `queryForObject` 결과가 0줄 | `EmptyResultDataAccessException` | `query(...)` 후 리스트 확인 / Optional |

---

## ✏️ 연습문제

**1.** `DbCh12Jdbc` 에 이어서, PreparedStatement 로 "가격이 X 원 이상인 IT 책" 을 출력하는 코드를 쓰세요 (X = 25000).

<details>
<summary>정답 보기</summary>

```java
try (PreparedStatement ps = conn.prepareStatement(
        "SELECT title, price FROM books WHERE category_id = ? AND price >= ? ORDER BY price DESC")) {
    ps.setInt(1, 2);
    ps.setInt(2, 25000);
    try (ResultSet rs = ps.executeQuery()) {
        while (rs.next()) {
            System.out.println(rs.getString("title") + " " + rs.getInt("price"));
        }
    }
}
```
</details>

**2.** 같은 걸 JdbcTemplate 으로.

<details>
<summary>정답 보기</summary>

```java
List<String> titles = jdbc.query(
        "SELECT title FROM books WHERE category_id = ? AND price >= ? ORDER BY price DESC",
        (rs, rowNum) -> rs.getString("title"),
        2, 25000);
```
AWS 시작하기, 자바의 정석, 스프링 부트 입문, 데이터베이스 첫걸음
</details>

**3.** 검색창에 `%` 를 입력하면 `LIKE ?` 검색이 모든 줄을 찾아요. 이건 SQL 인젝션일까요? 어떻게 막을까요?

<details>
<summary>정답 보기</summary>

SQL 문법이 바뀐 게 아니라서 인젝션은 아니지만, `%`, `_` 가 **LIKE 의 특수 문자** 로 동작해서 의도와 다른 결과가 나와요. 입력의 `%`, `_` 앞에 `\` 를 붙여 **이스케이프** 해요. (스프링 Data JPA 의 `Containing` 쿼리 메서드는 자동으로 `escape '\'` 를 붙여 줘요 — 10강 콘솔 SQL 의 `like ? escape '\'` 가 그거예요)
</details>

---

## ✅ 정리
- **JDBC** = 자바 ↔ DB 표준 다리. `Connection` → `PreparedStatement` → `ResultSet`
- 사용자 입력을 SQL 에 `+` 로 붙이면 **SQL 인젝션** → 항상 `?` 자리표시
- **JdbcTemplate** = 반복 코드 제거, `query` / `queryForObject` / `update`
- JPA 가 기본, 복잡한 통계는 JdbcTemplate — 어차피 DB 에 가는 건 SQL
- 연결은 커넥션 풀(HikariCP)에서 빌려 쓰고 돌려줘요

---

👈 이전: [11. 트랜잭션과 동시성](11-트랜잭션과동시성.md) · 👉 다음: [13. JPA와 SQL](13-JPA와SQL.md)
