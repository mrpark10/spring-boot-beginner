# 02. SELECT — 원하는 데이터만 꺼내기 ⭐

## 🎯 이 장을 마치면
- `SELECT ... FROM ... WHERE ... ORDER BY ... LIMIT` 로 원하는 줄과 칸만 꺼내요
- 비교·논리 연산자, `IN`, `BETWEEN`, `LIKE` 로 조건을 걸어요
- **NULL** 을 올바르게 다뤄요 (`= NULL` 은 안 돼요!)
- 정렬, 개수 제한, 중복 제거를 해요

💻 실습: `./gradlew -q runSql --args=ch02`

> 💡 개발자가 쓰는 SQL 의 80% 는 SELECT 예요. 이 장은 꼭 손으로 쳐 보세요!

---

## 1. SELECT 의 뼈대

```sql
SELECT 칸1, 칸2        -- ③ 무엇을 보여 줄까 (열 고르기)
FROM 표                -- ① 어디서
WHERE 조건             -- ② 어떤 줄만 (행 고르기)
ORDER BY 칸 DESC       -- ④ 어떤 순서로
LIMIT 3;               -- ⑤ 몇 줄만
```
> 💡 쓰는 순서와 **DB 가 실행하는 순서는 달라요.** FROM(어디서) → WHERE(거르기) → SELECT(칸 고르기) → ORDER BY → LIMIT. (3장에서 GROUP BY 까지 넣어 다시 정리해요)

```
books 전체                WHERE price >= 20000       SELECT title, price
┌──┬──────┬─────┬─────┐    ┌──┬──────┬─────┬─────┐   ┌──────┬─────┐
│id│title │price│stock│    │id│title │price│stock│   │title │price│
│ 1│아몬드 │12000│ 2   │ ✗  │ 4│자바의…│30000│ 2   │   │자바의…│30000│
│ 4│자바의…│30000│ 2   │ ✓→ │ 7│AWS…  │32000│ 2   │ → │AWS…  │32000│
│ 7│AWS…  │32000│ 2   │ ✓  └──┴──────┴─────┴─────┘   └──────┴─────┘
└──┴──────┴─────┴─────┘         행(줄) 거르기             열(칸) 고르기
```

---

## 2. 칸 고르기 — SELECT

```sql
SELECT * FROM books;                          -- 모든 칸 (연습할 때만! 실무 코드에선 필요한 칸만)
SELECT title, author, price FROM books;       -- 원하는 칸만, 원하는 순서로
SELECT title AS 제목, price AS 가격 FROM books;  -- 별칭(AS): 결과 칸 이름 바꾸기
SELECT title, price * 0.9 AS 할인가 FROM books; -- 계산한 값도 OK
```
```
+------------------------+-------+---------+
| title                  | price | 할인가  |
+------------------------+-------+---------+
| 자바의 정석            | 30000 | 27000.0 |
```
> 💡 `SELECT *` 를 실무 코드에서 피하는 이유: 칸이 추가되면 필요 없는 데이터까지 가져오고, 어떤 칸을 쓰는지 코드만 봐서는 몰라요.

---

## 3. 줄 거르기 — WHERE

### 3-1. 비교 연산자
| 연산자 | 뜻 | 예 |
|---|---|---|
| `=` | 같다 (`==` 아님!) | `category_id = 2` |
| `<>` 또는 `!=` | 다르다 | `grade <> 'VIP'` |
| `>` `>=` `<` `<=` | 크다/작다 | `price >= 20000` |

### 3-2. 논리 연산자 — AND, OR, NOT
```sql
SELECT title, price, stock FROM books WHERE price < 20000 AND stock >= 2;   -- 둘 다
SELECT name, city FROM members WHERE city = '서울' OR city = '세종';          -- 하나라도
SELECT name FROM members WHERE NOT city = '대전';                            -- 반대
```
⚠️ **AND 가 OR 보다 먼저** 계산돼요. 헷갈리면 괄호!
```sql
-- "IT 또는 과학 분야" 중 "2만 원 미만"
WHERE category_id = 2 OR category_id = 3 AND price < 20000     -- ❌ IT 는 가격 상관없이 다 나옴
WHERE (category_id = 2 OR category_id = 3) AND price < 20000   -- ✅
```

### 3-3. IN — 여러 값 중 하나
```sql
SELECT name, city FROM members WHERE city IN ('서울', '세종');   -- = OR 여러 개를 짧게
SELECT title FROM books WHERE category_id NOT IN (1, 5);
```

### 3-4. BETWEEN — 범위 (양 끝 포함)
```sql
SELECT title, published_year FROM books WHERE published_year BETWEEN 2010 AND 2020;
-- = published_year >= 2010 AND published_year <= 2020
```

### 3-5. LIKE — 글자 패턴
| 패턴 | 뜻 | 예 → 걸리는 것 |
|---|---|---|
| `%` | 아무 글자 **0개 이상** | `'%의%'` → 불편한 편의점, 자바의 정석 |
| `_` | 아무 글자 **딱 1개** | `'이__'` → 이영희 (세 글자, 이로 시작) |
| `'자바%'` | ~로 시작 | 자바의 정석 |
| `'%1'` | ~로 끝 | 원피스 1, 슬램덩크 1 |

```sql
SELECT title FROM books WHERE title LIKE '%의%';
SELECT name FROM members WHERE name LIKE '이__';
```

---

## 4. ⭐ NULL — "값이 없음" 다루기

`NULL` 은 0 도 아니고 빈 글자 `''` 도 아니에요. **"모름 / 없음"** 이에요.
```sql
SELECT name, city FROM members WHERE city = NULL;    -- ❌ 결과 0줄!
SELECT name, city FROM members WHERE city IS NULL;   -- ✅ 강바다
SELECT name, city FROM members WHERE city IS NOT NULL;
```
```
💬 9) NULL 은 = 로 비교하면 안 돼요! (결과가 0줄이 나와요)
🟦 SELECT name, city FROM members WHERE city = NULL;
+------+------+
| name | city |
+------+------+
+------+------+
(0줄)
```
### 왜 `= NULL` 은 안 돼요?
"모르는 값" 과 비교하면 결과도 **"모름(UNKNOWN)"** 이에요. WHERE 는 **참(TRUE)인 줄만** 통과시키니까 아무것도 안 나와요.
| 식 | 결과 |
|---|---|
| `NULL = NULL` | UNKNOWN (참 아님!) |
| `NULL <> '대전'` | UNKNOWN |
| `NULL + 1000` | NULL |
| `city IS NULL` | TRUE / FALSE ✅ |

😱 함정: `WHERE city <> '대전'` 에 강바다(NULL)는 **안 나와요!** NULL 까지 원하면 `WHERE city <> '대전' OR city IS NULL`.

---

## 5. 정렬 — ORDER BY

```sql
SELECT title, price FROM books ORDER BY price DESC;               -- 비싼 순
SELECT title, price FROM books ORDER BY price DESC, title ASC;    -- 가격 같으면 제목 가나다순
```
| 키워드 | 뜻 |
|---|---|
| `ASC` | 오름차순 (작은 → 큰, ㄱ → ㅎ). **기본값** |
| `DESC` | 내림차순 |

- 여러 기준은 **쉼표로**, 앞의 기준이 같을 때 다음 기준을 봐요
- MySQL 은 오름차순에서 **NULL 이 맨 앞** 이에요
- 정렬을 안 쓰면 **순서는 보장되지 않아요!** (오늘은 id 순이어도 내일은 다를 수 있어요)

---

## 6. 개수 제한 — LIMIT, OFFSET

```sql
SELECT title, price FROM books ORDER BY price DESC LIMIT 3;            -- 가장 비싼 3권
SELECT title, price FROM books ORDER BY price DESC LIMIT 3 OFFSET 3;   -- 4~6번째 (2페이지)
```
`OFFSET n` = 앞에서 n줄 건너뛰기. 스프링의 페이징이 바로 이거예요 ([스프링 10강](../강의/10-페이징정렬검색.md)).
> 💡 MySQL 은 `LIMIT 3, 3` (건너뛸 수, 가져올 수) 으로도 써요. 순서가 헷갈려서 `LIMIT ... OFFSET ...` 이 더 읽기 쉬워요.

---

## 7. 중복 제거 — DISTINCT

```sql
SELECT DISTINCT city FROM members;
```
```
+------+
| city |
+------+
| NULL |
| 대전 |
| 서울 |
| 세종 |
+------+
```
7명이지만 도시는 4가지(NULL 포함)예요. `DISTINCT city, grade` 처럼 여러 칸이면 **조합** 이 같은 것만 하나로 합쳐요.

---

## 😱 자주 하는 실수

| 실수 | 결과 | 바르게 |
|---|---|---|
| `WHERE city = NULL` | 0줄 | `IS NULL` |
| `WHERE price => 20000` | 문법 에러 | `>=` (등호가 뒤) |
| `WHERE title LIKE '자바'` | `%` 없으면 `=` 와 같아요 | `'%자바%'` |
| OR 와 AND 섞어 쓰기 | 원하지 않은 결과 | 괄호 |
| ORDER BY 없이 LIMIT | 매번 다른 3줄이 나올 수 있음 | 항상 ORDER BY 와 함께 |
| 별칭을 WHERE 에서 사용 `WHERE 할인가 > 20000` | 에러 (WHERE 가 SELECT 보다 먼저 실행) | `WHERE price * 0.9 > 20000` |

---

## ✏️ 연습문제
> 📝 **과제 파일**: `src/main/resources/sql/homework/hw02.sql` 의 `[번호]` 아래에 SQL 을 쓰고, `./gradlew -q runSql --args=hw02` 로 결과 보기 → `./gradlew homework -Phw=sql` 로 채점! ([과제 하는 법](../과제하는법.md))

**1.** 소설(category_id = 1) 책의 제목과 가격을 **싼 순서** 로.

<details>
<summary>정답 보기</summary>

```sql
SELECT title, price FROM books WHERE category_id = 1 ORDER BY price;
```
아몬드(12000) → 달러구트 꿈 백화점(13800) → 불편한 편의점(14000)
</details>

**2.** 대전에 사는 VIP 회원의 이름과 이메일.

<details>
<summary>정답 보기</summary>

```sql
SELECT name, email FROM members WHERE grade = 'VIP' AND city = '대전';
```
김철수 한 명이에요.
</details>

**3.** 2000년 **이전** 에 나왔거나 출판년도를 **모르는** 책. 출판년도 순으로.

<details>
<summary>정답 보기</summary>

```sql
SELECT title, published_year FROM books
WHERE published_year < 2000 OR published_year IS NULL
ORDER BY published_year;
```
6권. "분류 없는 책"(NULL)이 **맨 앞** 에 나와요 — MySQL 은 오름차순에서 NULL 이 가장 작아요. `IS NULL` 조건이 없으면 이 책은 빠져요!
</details>

**4.** 재고가 가장 많은 책 3권 (재고가 같으면 제목 순).

<details>
<summary>정답 보기</summary>

```sql
SELECT title, stock FROM books ORDER BY stock DESC, title LIMIT 3;
```
불편한 편의점(3), 원피스 1(3), AWS 시작하기(2) — 재고 2권인 책은 여럿인데 제목 순으로 'AWS' 가 가장 앞이라 뽑혔어요.
</details>

**5.** 이메일에 `u` 가 들어간 회원 이름.

<details>
<summary>정답 보기</summary>

```sql
SELECT name FROM members WHERE email LIKE '%u%';
```
김철수(chulsoo), 이영희(younghee), 박민수(minsu), 정하늘(haneul), 윤별(byul) — 5명
</details>

**6.** 다음 쿼리의 결과에 강바다(city = NULL)가 나올까요? `SELECT name FROM members WHERE city <> '서울';`

<details>
<summary>정답 보기</summary>

**안 나와요.** `NULL <> '서울'` 은 UNKNOWN 이라 WHERE 를 통과하지 못해요. 포함하려면 `WHERE city <> '서울' OR city IS NULL`.
</details>

---

## ✅ 정리
- 뼈대: `SELECT 칸 FROM 표 WHERE 조건 ORDER BY 칸 LIMIT n`
- 조건: `= <> > >= < <=`, `AND OR NOT`(괄호!), `IN (...)`, `BETWEEN a AND b`, `LIKE '%글자%'`
- **NULL 은 `IS NULL` / `IS NOT NULL`** 로만. `=`, `<>` 로 비교하면 빠져요
- 정렬 `ORDER BY 칸 DESC, 칸2` / 개수 `LIMIT n OFFSET m` / 중복 제거 `DISTINCT`
- 순서가 중요하면 **항상 ORDER BY**

---

👈 이전: [01. 데이터베이스란](01-데이터베이스란.md) · 👉 다음: [03. 함수와 집계](03-함수와집계.md)
