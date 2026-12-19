# 07. JOIN — 여러 표를 하나로 합치기 ⭐⭐

## 🎯 이 장을 마치면
- **INNER JOIN** 과 **LEFT JOIN** 의 차이를 그림으로 설명해요
- 표 3개 이상을 이어 붙여요
- "**한 번도 ~하지 않은 것** 찾기" (LEFT JOIN + IS NULL) 패턴을 써요
- JOIN + GROUP BY 로 "회원별 대출 횟수(0 포함)" 같은 통계를 내요

💻 실습: `./gradlew -q runSql --args=ch07`

> 💡 6장에서 표를 나눴죠. 나눈 표를 **보여 줄 때 다시 합치는 것** 이 JOIN 이에요. 면접 단골이고, 실무 SQL 의 핵심이에요.

---

## 1. JOIN 이 하는 일

`loans` 에는 번호만 있어요. 사람이 읽으려면 이름과 제목이 필요하죠.
```
loans                                 members            books
┌────┬───────────┬─────────┐     ┌────┬────────┐   ┌────┬─────────────┐
│ id │ member_id │ book_id │     │ id │ name   │   │ id │ title       │
│ 1  │ 1  ───────┼─────────┼───▶ │ 1  │ 김철수 │   │ 4  │ 자바의 정석  │
│    │           │ 4 ──────┼─────┼────┼────────┼─▶ │    │             │
└────┴───────────┴─────────┘     └────┴────────┘   └────┴─────────────┘

JOIN 결과:  │ 1 │ 김철수 │ 자바의 정석 │
```
```sql
SELECT l.id, m.name AS 회원, b.title AS 책
FROM loans l
JOIN members m ON l.member_id = m.id      -- loans 의 member_id 와 members 의 id 가 같은 줄끼리
JOIN books b   ON l.book_id = b.id;
```
| 부분 | 뜻 |
|---|---|
| `loans l` | 표에 **짧은 별명(l)** — `l.id` 처럼 어느 표의 칸인지 밝힐 때 써요 |
| `JOIN members m` | members 를 옆에 붙여요 (`JOIN` = `INNER JOIN`) |
| `ON l.member_id = m.id` | **어떤 줄끼리 짝지을지** — 보통 FK = PK |

---

## 2. ⭐ INNER JOIN vs LEFT JOIN

```
        INNER JOIN                         LEFT JOIN
   ┌─────────┐ ┌─────────┐          ┌─────────┐ ┌─────────┐
   │  books  │█│categories│         │█ books █│█│categories│
   │         │█│         │          │█████████│█│         │
   └─────────┘ └─────────┘          └─────────┘ └─────────┘
    양쪽 다 짝이 있는 것만             왼쪽은 전부 + 짝 있으면 붙이고, 없으면 NULL
```

### INNER JOIN — 짝이 있는 것만
```sql
SELECT b.title, c.name AS 분야
FROM books b
INNER JOIN categories c ON b.category_id = c.id;
```
**14줄** 이 나와요. 15번 "분류 없는 책" 은 `category_id` 가 NULL 이라 짝이 없어서 **사라졌어요!**

### LEFT JOIN — 왼쪽은 전부 지킨다
```sql
SELECT b.title, c.name AS 분야
FROM books b
LEFT JOIN categories c ON b.category_id = c.id;
```
```
| 객체지향의 사실과 오해 | IT   |
| 분류 없는 책           | NULL |   ← 짝이 없어도 나와요. 오른쪽 칸은 NULL
```
15줄 전부.

| | INNER JOIN | LEFT JOIN |
|---|---|---|
| 짝이 없는 왼쪽 줄 | 빠짐 | 남음 (오른쪽은 NULL) |
| 언제 | 둘 다 있어야 의미 있을 때 (대출 + 회원) | **"없을 수도 있는" 쪽을 붙일 때** (책 + 분야, 회원 + 대출) |

> 💡 `RIGHT JOIN` 은 LEFT 의 반대예요. 표 순서만 바꾸면 LEFT 로 다 쓸 수 있어서 실무에선 거의 LEFT 만 써요. `FULL OUTER JOIN`(양쪽 다 지킴)은 MySQL 에 없어요.

---

## 3. 표 3개 JOIN + WHERE

⭐ "지금 연체 중인 사람" (오늘 = 2026-12-01)
```sql
SELECT m.name, b.title, l.due_date, DATEDIFF('2026-12-01', l.due_date) AS 연체일수
FROM loans l
JOIN members m ON l.member_id = m.id
JOIN books b ON l.book_id = b.id
WHERE l.returned_at IS NULL AND l.due_date < '2026-12-01'
ORDER BY 연체일수 DESC;
```
```
+--------+--------------------+------------+----------+
| name   | title              | due_date   | 연체일수 |
+--------+--------------------+------------+----------+
| 이영희 | 달러구트 꿈 백화점 | 2026-11-15 | 16       |
| 박민수 | 이기적 유전자      | 2026-11-24 | 7        |
| 정하늘 | 슬램덩크 1         | 2026-11-29 | 2        |
+--------+--------------------+------------+----------+
```
순서: FROM + JOIN 으로 큰 표를 만들고 → WHERE 로 거르고 → SELECT → ORDER BY (3장 실행 순서 그대로!)

---

## 4. ⭐⭐ "없는 것 찾기" — LEFT JOIN + IS NULL

"한 번도 안 빌린 회원" 은 어떻게 찾을까요?
```sql
SELECT m.name
FROM members m
LEFT JOIN loans l ON m.id = l.member_id
WHERE l.id IS NULL;
```
```
LEFT JOIN 결과 (중간 단계)               WHERE l.id IS NULL
│ 김철수 │ l.id=1  │                     
│ 김철수 │ l.id=2  │                      
│ ...    │ ...     │                      
│ 윤별   │ NULL    │  ← 짝이 없음  ──▶    │ 윤별 │
```
짝이 없는 줄은 오른쪽이 NULL 이니까, **오른쪽 PK 가 NULL 인 줄 = 짝이 없는 줄** 이에요.
같은 패턴: "한 번도 대출되지 않은 책", "주문이 없는 상품", "댓글 없는 글"...

---

## 5. JOIN + GROUP BY — 0도 세기

"회원별 대출 횟수 (안 빌린 사람도 0으로)"
```sql
SELECT m.name, COUNT(l.id) AS 대출횟수
FROM members m
LEFT JOIN loans l ON m.id = l.member_id
GROUP BY m.id, m.name
ORDER BY 대출횟수 DESC, m.name;
```
| 포인트 | 이유 |
|---|---|
| `LEFT JOIN` | INNER 면 윤별이 아예 사라져요 |
| `COUNT(l.id)` | `COUNT(*)` 면 윤별의 NULL 줄도 1로 세요! `COUNT(칸)` 은 NULL 을 안 세요 |
| `GROUP BY m.id, m.name` | 이름이 같은 회원이 있어도 id 로 구별 |

---

## 6. SELF JOIN — 같은 표끼리

"같은 도시에 사는 회원 짝꿍"
```sql
SELECT a.name AS 회원1, b.name AS 회원2, a.city
FROM members a
JOIN members b ON a.city = b.city AND a.id < b.id;
```
같은 표에 별명을 두 개(a, b) 붙여서 두 표처럼 써요. `a.id < b.id` 는 (철수, 영희) 와 (영희, 철수) 가 두 번 나오는 것과 자기 자신과 짝짓는 것을 막아요.
> 💡 "직원 ↔ 상사" (같은 employees 표의 manager_id) 같은 구조에서 자주 써요.

---

## 7. 😱 ON 을 빼먹으면 — CROSS JOIN

```sql
SELECT COUNT(*) FROM members CROSS JOIN categories;   -- 7 × 5 = 35
```
모든 줄 × 모든 줄. 회원 1만 × 책 10만 = **10억 줄** 😱 서버가 멈춰요. JOIN 을 쓸 땐 **ON 조건부터** 확인!

---

## 8. 🔍 ON 과 WHERE, 어디에 조건을 둘까? (LEFT JOIN 에서만 차이)

```sql
-- A: ON 에 조건 → "25,000원 이상인 책만 붙여라" → 분야는 전부 남고, 책이 없으면 NULL
SELECT c.name, b.title FROM categories c
LEFT JOIN books b ON b.category_id = c.id AND b.price >= 25000;

-- B: WHERE 에 조건 → 붙인 다음 거름 → NULL 줄이 걸러져서 INNER JOIN 처럼 돼요
SELECT c.name, b.title FROM categories c
LEFT JOIN books b ON b.category_id = c.id
WHERE b.price >= 25000;
```
LEFT JOIN 에서 **오른쪽 표 조건** 은 보통 ON 에 둬야 의도대로 돼요.

---

## 9. 🔍 JPA 에서는?
스프링 9강의 `JOIN FETCH` 가 바로 이 JOIN 이에요.
```java
@Query("SELECT l FROM Loan l JOIN FETCH l.member JOIN FETCH l.book")
```
→ 실제 SQL: `... from loans l1_0 join members m1_0 on m1_0.id=l1_0.member_id join books b1_0 on ...`
JOIN 을 모르면 N+1 문제를 이해할 수 없어요! ([13장](13-JPA와SQL.md))

---

## 😱 자주 하는 실수

| 실수 | 결과 | 바르게 |
|---|---|---|
| ON 조건 빠짐 | 곱하기 폭발 (CROSS JOIN) | FK = PK 조건 |
| `id` 처럼 양쪽에 있는 칸을 그냥 씀 | `Ambiguous column name 'id'` | `l.id`, `m.id` |
| 0건도 보고 싶은데 INNER JOIN | 0건인 줄이 사라짐 | LEFT JOIN + `COUNT(오른쪽.id)` |
| LEFT JOIN 후 WHERE 에 오른쪽 조건 | INNER JOIN 처럼 됨 | ON 에 조건 |
| JOIN 했더니 줄이 늘어남 | 1:N 을 붙이면 N 배가 돼요 | 의도한 건지 확인, 필요하면 GROUP BY / DISTINCT |

---

## ✏️ 연습문제

> 📝 **과제 파일**: `src/main/resources/sql/homework/hw07.sql` 의 `[번호]` 아래에 SQL 을 쓰고, `./gradlew -q runSql --args=hw07` 로 결과 보기 → `./gradlew homework -Phw=sql` 로 채점! ([과제 하는 법](../과제하는법.md))

**1.** IT 분야 책 제목과 분야 이름을, 비싼 순으로. (분야 이름 `'IT'` 로 걸러 보세요)

<details>
<summary>정답 보기</summary>

```sql
SELECT b.title, c.name AS 분야
FROM books b
JOIN categories c ON b.category_id = c.id
WHERE c.name = 'IT'
ORDER BY b.price DESC;
```
AWS 시작하기 → 자바의 정석 → 스프링 부트 입문 → 데이터베이스 첫걸음 → 객체지향의 사실과 오해
</details>

**2.** 최지우가 빌린 책 제목과 대출일을 오래된 순으로.

<details>
<summary>정답 보기</summary>

```sql
SELECT m.name, b.title, l.loaned_at
FROM loans l
JOIN members m ON l.member_id = m.id
JOIN books b ON l.book_id = b.id
WHERE m.name = '최지우'
ORDER BY l.loaned_at;
```
총 균 쇠 → 사피엔스 → 아몬드 → AWS 시작하기
</details>

**3.** 가장 많이 대출된 책 TOP 3 (제목, 횟수 / 같으면 제목 순).

<details>
<summary>정답 보기</summary>

```sql
SELECT b.title, COUNT(l.id) AS 횟수
FROM books b
LEFT JOIN loans l ON b.id = l.book_id
GROUP BY b.id, b.title
ORDER BY 횟수 DESC, b.title
LIMIT 3;
```
아몬드(3), 불편한 편의점(2), 슬램덩크 1(2)
</details>

**4.** 25,000원 이상인 책이 **한 권도 없는** 분야 이름. (8절 A 와 4절 패턴을 합쳐 보세요)

<details>
<summary>정답 보기</summary>

```sql
SELECT c.name
FROM categories c
LEFT JOIN books b ON b.category_id = c.id AND b.price >= 25000
WHERE b.id IS NULL;
```
과학, 만화, 소설. 가격 조건을 **ON** 에 넣어야 해요. WHERE 에 넣으면 결과가 0줄이 돼요.
</details>

**5.** 회원이 사는 도시별 대출 건수 (도시 미입력 회원도 하나의 그룹으로).

<details>
<summary>정답 보기</summary>

```sql
SELECT m.city, COUNT(l.id) AS 대출수
FROM members m
JOIN loans l ON l.member_id = m.id
GROUP BY m.city
ORDER BY 대출수 DESC;
```
대전 11, 서울 4, 세종 3, NULL 2
</details>

---

## ✅ 정리
- `FROM a JOIN b ON a.fk = b.pk` — 별명(`a`, `b`)으로 칸 주인 밝히기
- **INNER** = 짝 있는 것만 / **LEFT** = 왼쪽 전부 + 없으면 NULL
- **없는 것 찾기** = `LEFT JOIN ... WHERE 오른쪽.id IS NULL`
- **0 포함 세기** = `LEFT JOIN` + `COUNT(오른쪽.id)`
- ON 빠지면 곱하기 폭발. LEFT JOIN 의 오른쪽 조건은 ON 에
- JPA 의 `JOIN FETCH` 가 바로 이 JOIN

---

👈 이전: [06. 관계와 외래키](06-관계와외래키.md) · 👉 다음: [08. 서브쿼리와 윈도 함수](08-서브쿼리와윈도함수.md)
