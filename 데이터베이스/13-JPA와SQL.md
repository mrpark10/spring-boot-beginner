# 13. JPA와 SQL — 자바 코드 뒤에서 나가는 SQL 읽기

## 🎯 이 장을 마치면
- 스프링 JPA 코드 한 줄이 **어떤 SQL 로 바뀌는지** 번역할 수 있어요
- **영속성 컨텍스트** (1차 캐시, 변경 감지, 쓰기 지연)를 SQL 관점으로 이해해요
- **N+1** 을 SQL 로 보고, JOIN FETCH 로 고친 SQL 과 비교해요
- 콘솔 SQL 을 보고 성능 문제를 찾는 습관을 들여요

💻 실습: 스프링 서버를 켜고 `requests.http` 의 8~10강 요청 → **IntelliJ Run 창의 SQL** 을 보세요 (`spring.jpa.show-sql=true`)

---

## 1. ⭐ JPA ↔ SQL 번역표

| 자바 (스프링 8~10강) | 실제 SQL |
|---|---|
| `bookJpaRepository.save(new Book(...))` | `insert into books (author, price, stock, title, id) values (?, ?, ?, ?, default)` |
| `findById(1L)` | `select b1_0.id, b1_0.author, ... from books b1_0 where b1_0.id=?` |
| `findAll()` | `select ... from books b1_0` |
| `findByTitleContaining("자바")` | `select ... where b1_0.title like ? escape '\'` (값: `%자바%`) |
| `findByPriceLessThanEqualOrderByPriceAsc(25000)` | `... where b1_0.price<=? order by b1_0.price` |
| `countByMemberIdAndReturnedAtIsNull(1L)` | `select count(l1_0.id) from loans l1_0 where l1_0.member_id=? and l1_0.returned_at is null` |
| `existsByEmail(e)` | `select ... from members m1_0 where m1_0.email=? fetch first ? rows only` |
| `delete(book)` | `delete from books where id=?` |
| 트랜잭션 안에서 `book.changeInfo(...)` | (메서드 끝날 때) `update books set author=?, price=?, stock=?, title=? where id=?` |
| `findAll(PageRequest.of(1, 2, Sort.by("price")))` | `... order by b1_0.price offset ? rows fetch first ? rows only` + `select count(*) ...` |
| `@Query("SELECT l FROM Loan l JOIN FETCH l.member")` | `select ... from loans l1_0 join members m1_0 on m1_0.id=l1_0.member_id` |

- `b1_0`, `l1_0` 은 Hibernate 가 붙인 **표 별명** (7장의 `b`, `l` 과 같아요)
- `?` 는 PreparedStatement 자리 ([12장](12-자바에서SQL-JDBC.md)) — SQL 인젝션 걱정 없음
- `fetch first ? rows only` = 표준 SQL 의 LIMIT (MySQL 에서는 `limit ?` 로 나가요)

> 💡 `?` 에 실제로 어떤 값이 들어갔는지 보고 싶으면:
> `logging.level.org.hibernate.orm.jdbc.bind=TRACE`

---

## 2. 영속성 컨텍스트 — JPA 의 "작업 책상"

트랜잭션이 시작되면 JPA 는 **책상** 을 하나 펴요. DB 에서 꺼낸 엔티티를 책상 위에 올려 두고 관리해요.
```
@Transactional 시작 ── 📋 책상(영속성 컨텍스트) 펼침
  findById(1)   → 책상에 없네 → SELECT → 책상에 올림 + 📸 사진 찍기
  findById(1)   → 책상에 있네 → SQL 없음! (1차 캐시)
  book.changeInfo(price=1)   → 책상 위 객체만 바뀜 (SQL 아직 없음)
  save(newBook) → INSERT 는 쌓아 둠 (IDENTITY 는 id 때문에 바로 나가기도 해요)
@Transactional 끝 ── 📸 와 비교 → 바뀐 것 UPDATE (변경 감지) → COMMIT → 책상 치움
```
| 기능 | SQL 관점 |
|---|---|
| **1차 캐시** | 같은 트랜잭션에서 같은 id 를 두 번 찾으면 SELECT 는 1번 |
| **변경 감지** | `UPDATE` 를 직접 안 써도 됨 |
| **쓰기 지연** | 모아서 COMMIT 직전에 보냄 (flush) |
| **같은 객체 보장** | `findById(1) == findById(1)` → true |

→ 그래서 스프링 8강에서 `save()` 없이도 PATCH 가 반영됐어요.

---

## 3. ⭐ N+1 을 SQL 로 보기

`GET /lesson9/loans?slow=true` (findAll 후 회원 이름·책 제목 사용):
```sql
select l1_0.id, l1_0.book_id, l1_0.due_date, ... from loans l1_0        -- 1번: 대출 N건
select m1_0.id, m1_0.email, m1_0.name from members m1_0 where m1_0.id=?  -- 대출 1의 회원
select b1_0.id, ... from books b1_0 where b1_0.id=?                      -- 대출 1의 책
select m1_0.id, ... from members m1_0 where m1_0.id=?                    -- 대출 2의 회원 ...
```
`GET /lesson9/loans` (JOIN FETCH):
```sql
select l1_0.id, ..., m1_0.name, ..., b1_0.title, ...
from loans l1_0
join members m1_0 on m1_0.id=l1_0.member_id
join books b1_0 on b1_0.id=l1_0.book_id
order by l1_0.id                                                          -- 딱 1번
```
| | 쿼리 수 (대출 1,000건, 회원 300명, 책 500권) |
|---|---|
| N+1 | 1 + 최대 800번 (회원·책 각각, 같은 건 1차 캐시) |
| JOIN FETCH | **1번** |

### 콘솔에서 N+1 알아보는 법
- **같은 모양의 SELECT 가 `where id=?` 만 바뀌며 줄줄이** 나오면 의심!
- 목록 API 하나에 SQL 이 10개 넘게 나오면 의심!

---

## 4. JPA 가 만든 SQL 이 마음에 안 들 때

| 방법 | 예 | 언제 |
|---|---|---|
| 쿼리 메서드 | `findByTitleContaining` | 간단한 조건 |
| **JPQL** `@Query` | `SELECT b FROM Book b WHERE ...` | JOIN FETCH, 조금 복잡한 조건 |
| **네이티브 SQL** | `@Query(value = "SELECT * FROM books WHERE ...", nativeQuery = true)` | DB 전용 기능 (MySQL FULLTEXT, 윈도 함수 ...) |
| JdbcTemplate | [12장](12-자바에서SQL-JDBC.md) | 통계·리포트 |
| `@Modifying @Query("UPDATE ...")` | 원자적 UPDATE ([11장](11-트랜잭션과동시성.md)) | 동시성, 대량 수정 |

### JPQL vs SQL
| | JPQL | SQL |
|---|---|---|
| 대상 | **엔티티와 필드** (`Book`, `b.stock`) | 테이블과 칸 (`books`, `stock`) |
| JOIN | `JOIN l.member` (연관관계 필드로) | `JOIN members m ON l.member_id = m.id` |
| DB 종류 | 상관없음 (JPA 가 번역) | DB 마다 조금씩 다름 |

---

## 5. 🔍 대량 처리에서 조심할 것
```java
List<Book> all = bookJpaRepository.findAll();   // 10만 권을 전부 책상(메모리)에 😱
for (Book b : all) b.changeInfo(null, null, b.getPrice() + 1000);   // UPDATE 10만 번
```
→ 한 문장으로:
```java
@Modifying
@Query("UPDATE Book b SET b.price = b.price + 1000 WHERE b.category.id = :cid")
int raisePrice(@Param("cid") Long categoryId);   // UPDATE 1번
```
⚠️ `@Modifying` 쿼리는 **책상을 거치지 않고 DB 를 바로** 바꿔요. 같은 트랜잭션에서 이미 책상에 있던 엔티티는 옛날 값일 수 있어요 → `@Modifying(clearAutomatically = true)`.

---

## 😱 자주 하는 실수

| 실수 | 바르게 |
|---|---|
| SQL 로그를 안 봄 | 개발 중엔 `show-sql=true` 로 **항상** 확인 |
| 목록에서 LAZY 연관 객체를 그냥 씀 | JOIN FETCH / `@EntityGraph` |
| 컬렉션(1:N) 두 개를 동시에 JOIN FETCH | `MultipleBagFetchException` / 줄 폭발 → 하나만 fetch, 나머지는 `default_batch_fetch_size` |
| 페이징 + 컬렉션 JOIN FETCH | 메모리에서 페이징 (경고 `firstResult/maxResults specified with collection fetch`) → batch size 로 |
| 대량 수정을 엔티티 반복으로 | `@Modifying` UPDATE 한 문장 |

---

## ✏️ 연습문제

**1.** 다음 쿼리 메서드가 만드는 SQL 의 WHERE 를 써 보세요. ① `findByAuthorAndPriceGreaterThan(a, p)` ② `findTop3ByStockOrderByPriceDesc(0)` ③ `existsByTitle(t)`

<details>
<summary>정답 보기</summary>

① `where author = ? and price > ?` ② `where stock = ? order by price desc limit 3` ③ `where title = ? limit 1` (있는지만 확인)
</details>

**2.** 같은 트랜잭션에서 `findById(1L)` 을 세 번 부르면 SELECT 는 몇 번 나갈까요? 트랜잭션 없이 세 번이면?

<details>
<summary>정답 보기</summary>

트랜잭션 안: **1번** (1차 캐시). 트랜잭션 없이: 호출마다 새 책상 → **3번**.
</details>

**3.** 스프링 서버를 켜고 `GET /lesson9/members/1/loans` 를 부른 뒤 콘솔 SQL 을 보세요. 몇 번 나가고, 왜 책은 따로 조회하지 않을까요?

<details>
<summary>정답 보기</summary>

`select ... from members where id=?` (회원 존재 확인) + `select ... from loans l1_0 join books b1_0 ... where l1_0.member_id=?` (JOIN FETCH) — **2번**. 책은 JOIN FETCH 로 이미 가져왔고, 회원은 첫 SELECT 로 책상(1차 캐시)에 올라가 있어서 `loan.getMember().getName()` 에 추가 SQL 이 안 나가요.
</details>

---

## ✅ 정리
- JPA 코드는 결국 **SQL** — 쿼리 메서드 이름 = WHERE, `save` = INSERT, 변경 감지 = UPDATE
- 영속성 컨텍스트 = 트랜잭션 동안의 작업 책상 (1차 캐시, 변경 감지, 쓰기 지연)
- **N+1** = 같은 SELECT 가 `id=?` 만 바뀌며 줄줄이 → JOIN FETCH 로 1번
- JPQL 은 엔티티 기준, 네이티브 SQL·JdbcTemplate 은 특별할 때
- 개발 중엔 **항상 SQL 로그를 보는 습관**

---

👈 이전: [12. 자바에서 SQL — JDBC](12-자바에서SQL-JDBC.md) · 👉 다음: [14. MySQL 실전](14-MySQL실전.md)
