# 04. 데이터베이스와 SQL — 데이터를 안전하게 저장하기

> 🗄️ **손으로 직접 해 보기**: [데이터베이스와 SQL 과정](../데이터베이스/00-커리큘럼.md) — 설치 없이 바로 실행하는 SQL 놀이터로 14장에 걸쳐 자세히 배워요.

## 🎯 이 문서를 읽으면
- 테이블, 기본키, 외래키가 뭔지 알아요
- SQL 로 데이터를 넣고, 찾고, 고치고, 지울 수 있어요
- 조인, 인덱스, 트랜잭션이 왜 필요한지 알아요

---

## 1. 왜 DB 가 필요해요?

`강의/04-CRUD` 에서는 `List` 에 저장했죠. 문제가 있었어요.

| List 저장 | 데이터베이스 |
|---|---|
| 서버 끄면 **다 사라짐** 💨 | 디스크에 저장 → **영구 보관** |
| 서버 2대면 데이터가 따로 놂 | 여러 서버가 **같은 DB** 를 봄 |
| 100만 개에서 찾기 느림 | 인덱스로 **빠르게** 검색 |
| 동시에 수정하면 꼬임 | 트랜잭션으로 **안전하게** |

---

## 2. 관계형 데이터베이스 (RDB)

데이터를 **엑셀 표**처럼 저장해요. 대표: **MySQL, PostgreSQL**, MariaDB, Oracle

### 용어
```
                  users 테이블
         ┌────┬────────┬──────────────┬─────┐
         │ id │ name   │ email        │ age │  ← 컬럼 (열) = 항목
         ├────┼────────┼──────────────┼─────┤
  행 →   │ 1  │ 철수    │ cs@mail.com  │ 17  │
 (row)   │ 2  │ 영희    │ yh@mail.com  │ 18  │
         │ 3  │ 민수    │ ms@mail.com  │ 17  │
         └────┴────────┴──────────────┴─────┘
```

| 용어 | 뜻 | 자바로 치면 |
|---|---|---|
| **테이블** | 표 하나 | 클래스 (`User`) |
| **컬럼 (열)** | 항목 | 필드 (`name`, `age`) |
| **행 (row, 레코드)** | 데이터 한 줄 | 객체 하나 (`new User(...)`) |
| **스키마** | 테이블 구조 설계도 | 클래스 정의 |

---

## 3. 키 (Key) — 데이터를 구분하고 연결하기

### 기본키 (PK, Primary Key) — 주민번호
각 행을 **유일하게 구분**하는 값. 중복 ❌, 빈 값 ❌
```
users.id = 1, 2, 3 ...    ← 보통 자동 증가 숫자
```
> 💡 이름이나 이메일을 PK 로 쓰면? 동명이인, 이메일 변경 때 곤란해요. 그래서 **의미 없는 숫자**를 써요.

### 외래키 (FK, Foreign Key) — 다른 표를 가리키는 화살표
```
       users                          posts
┌────┬──────┐            ┌────┬──────────┬─────────┐
│ id │ name │            │ id │ title    │ user_id │ ← FK: users.id 를 가리킴
├────┼──────┤            ├────┼──────────┼─────────┤
│ 1  │ 철수  │ ◀──────────│ 10 │ 안녕하세요 │ 1       │
│ 2  │ 영희  │ ◀────┐     │ 11 │ 질문있어요 │ 1       │
└────┴──────┘      └─────│ 12 │ 반가워요  │ 2       │
                         └────┴──────────┴─────────┘
```
"10번 글은 1번 유저(철수)가 썼다" 를 이렇게 연결해요.
FK 가 있으면 **없는 유저(user_id=99)의 글**은 DB 가 아예 못 넣게 막아줘요.

### 관계의 종류
| 관계 | 예시 | 구현 |
|---|---|---|
| **1 : 1** | 유저 ↔ 프로필 | 한쪽에 FK |
| **1 : N** | 유저 1명 → 글 여러 개 | **N 쪽(posts)에 FK** |
| **N : M** | 학생 ↔ 수업 (학생은 여러 수업, 수업엔 여러 학생) | **중간 테이블** (`enrollments`: student_id, class_id) |

---

## 4. SQL — DB 에게 말 거는 언어

### 4-1. 테이블 만들기 (CREATE)
```sql
CREATE TABLE users (
    id         BIGINT AUTO_INCREMENT PRIMARY KEY,   -- 자동 증가 기본키
    name       VARCHAR(50)  NOT NULL,               -- 최대 50자, 필수
    email      VARCHAR(100) NOT NULL UNIQUE,        -- 중복 불가
    age        INT,                                 -- 빈 값 허용
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP  -- 기본값: 지금 시간
);

CREATE TABLE posts (
    id      BIGINT AUTO_INCREMENT PRIMARY KEY,
    title   VARCHAR(200) NOT NULL,
    content TEXT,
    user_id BIGINT NOT NULL,
    FOREIGN KEY (user_id) REFERENCES users(id)     -- 외래키
);
```

| 제약조건 | 뜻 |
|---|---|
| `PRIMARY KEY` | 기본키 |
| `NOT NULL` | 빈 값 금지 |
| `UNIQUE` | 중복 금지 |
| `DEFAULT 값` | 안 넣으면 이 값 |
| `FOREIGN KEY` | 다른 테이블 참조 |

### 4-2. CRUD — 강의 4강의 DB 버전!

| CRUD | SQL | HTTP |
|---|---|---|
| Create | `INSERT` | POST |
| Read | `SELECT` | GET |
| Update | `UPDATE` | PUT/PATCH |
| Delete | `DELETE` | DELETE |

```sql
-- [C] 넣기
INSERT INTO users (name, email, age) VALUES ('철수', 'cs@mail.com', 17);

-- [R] 전부 조회
SELECT * FROM users;

-- [R] 조건 조회
SELECT name, age FROM users WHERE age >= 18;
SELECT * FROM users WHERE name LIKE '김%';        -- '김'으로 시작
SELECT * FROM users ORDER BY age DESC;            -- 나이 많은 순
SELECT * FROM users ORDER BY id LIMIT 20 OFFSET 40; -- 3페이지 (20개씩)

-- [U] 수정
UPDATE users SET age = 18 WHERE id = 1;

-- [D] 삭제
DELETE FROM users WHERE id = 1;
```

> 🚨 **UPDATE / DELETE 에 WHERE 를 빼먹으면?**
> `DELETE FROM users;` → **모든 유저가 삭제돼요.** 실무에서 실제로 일어나는 대참사예요.
> 항상 WHERE 를 먼저 쓰고, 같은 조건으로 SELECT 해서 확인한 다음 실행하세요.

### 4-3. 집계 함수
```sql
SELECT COUNT(*) FROM users;                       -- 몇 명?
SELECT AVG(age), MAX(age), MIN(age) FROM users;   -- 평균/최대/최소
SELECT age, COUNT(*) FROM users GROUP BY age;     -- 나이별 인원수
SELECT age, COUNT(*) FROM users GROUP BY age HAVING COUNT(*) >= 2;  -- 2명 이상인 나이만
```

### 4-4. JOIN — 두 표 합치기
"글 목록을 **작성자 이름과 함께** 보여줘" 는 posts 만으로는 안 돼요. (이름은 users 에 있으니까)

```sql
SELECT p.title, u.name
FROM posts p
JOIN users u ON p.user_id = u.id;
```
결과:
```
title       | name
안녕하세요   | 철수
질문있어요   | 철수
반가워요     | 영희
```

| 종류 | 뜻 |
|---|---|
| `INNER JOIN` (=`JOIN`) | **양쪽 다 있는 것만** |
| `LEFT JOIN` | 왼쪽은 **전부** + 오른쪽은 있으면 (글 없는 유저도 나옴) |

```
INNER JOIN         LEFT JOIN
  ┌──┬──┐          ┌──┬──┐
  │  │██│  │       │██│██│  │
  └──┴──┘          └──┴──┘
  교집합만           왼쪽 전부
```

---

## 5. 인덱스 — 책의 색인(찾아보기)

100만 명 중에 `email = 'cs@mail.com'` 을 찾으려면?
- **인덱스 없음**: 1번부터 100만 번까지 **전부** 확인 (풀 스캔) 🐢
- **인덱스 있음**: 정렬된 색인에서 바로 찾음 🚀

📖 **비유**: 두꺼운 책에서 "트랜잭션" 을 찾을 때, 처음부터 넘기지 않고 **맨 뒤 찾아보기**를 보죠.

```sql
CREATE INDEX idx_users_email ON users(email);
```

### 언제 만들어요?
- `WHERE`, `JOIN`, `ORDER BY` 에 **자주** 쓰는 컬럼
- PK 와 UNIQUE 는 **자동으로** 인덱스가 생겨요

### 단점은?
- 데이터를 **넣고/고칠 때마다 색인도 고쳐야** 해서 쓰기가 느려져요
- 저장 공간을 더 써요
- 그래서 **아무 데나 막 만들면 안 돼요**

---

## 6. 트랜잭션 — 전부 성공 or 전부 취소

### 💸 계좌이체 예시
철수가 영희에게 1만 원 보내기:
```sql
UPDATE accounts SET balance = balance - 10000 WHERE name = '철수';  -- ① 철수 -1만
UPDATE accounts SET balance = balance + 10000 WHERE name = '영희';  -- ② 영희 +1만
```
**①만 실행되고 서버가 죽으면?** → 1만 원이 **증발** 💨

트랜잭션으로 묶으면:
```sql
BEGIN;                 -- 시작
UPDATE ... 철수 -1만;
UPDATE ... 영희 +1만;
COMMIT;                -- 둘 다 성공하면 확정
-- 중간에 실패하면 ROLLBACK; → 처음 상태로 되돌림
```

### ACID — 트랜잭션의 4가지 약속
| 글자 | 이름 | 뜻 |
|---|---|---|
| **A** | Atomicity 원자성 | **전부 되거나, 전부 안 되거나** |
| **C** | Consistency 일관성 | 규칙(잔액 ≥ 0 등)을 항상 지킴 |
| **I** | Isolation 격리성 | 동시에 실행해도 서로 간섭 안 함 |
| **D** | Durability 지속성 | COMMIT 된 건 정전이 나도 안 사라짐 |

### 스프링에서는
```java
@Service
public class TransferService {

    @Transactional   // ← 이 메서드 전체가 하나의 트랜잭션
    public void transfer(Long fromId, Long toId, int amount) {
        Account from = accountRepository.findById(fromId).orElseThrow();
        Account to = accountRepository.findById(toId).orElseThrow();
        from.withdraw(amount);   // 여기서 예외가 나면
        to.deposit(amount);      // → 위에 것까지 전부 자동 ROLLBACK
    }
}
```
> 💡 `@Transactional` 은 **런타임 예외**(RuntimeException)가 나면 자동 롤백해요.

---

## 7. 정규화 (간단히) — 중복 없애기

```
❌ 정규화 전: 글마다 작성자 정보를 복사
┌────┬──────────┬────────┬──────────────┐
│ id │ title    │ name   │ email        │
│ 10 │ 안녕하세요 │ 철수    │ cs@mail.com  │
│ 11 │ 질문있어요 │ 철수    │ cs@mail.com  │  ← 철수가 이메일 바꾸면 여기저기 다 고쳐야 함
└────┴──────────┴────────┴──────────────┘

✅ 정규화 후: users 와 posts 로 나누고 FK 로 연결 (3번 그림처럼)
```
**같은 정보는 한 곳에만** 저장하는 게 원칙이에요.
(단, 조회 성능 때문에 일부러 중복을 허용하기도 해요 = 반정규화)

---

## 8. NoSQL 도 있어요

| 종류 | 대표 | 특징 | 사용처 |
|---|---|---|---|
| 키-값 | **Redis** | 메모리에 저장, 엄청 빠름 | 캐시, 세션, 랭킹, 인증번호 |
| 문서 | **MongoDB** | JSON 처럼 저장, 구조가 자유로움 | 로그, 구조가 자주 바뀌는 데이터 |
| 와이드컬럼 | Cassandra | 대용량 쓰기 | 채팅, 시계열 |

> 💡 처음엔 **RDB(MySQL/PostgreSQL)** 부터 확실히! 대부분의 서비스는 RDB 로 충분해요.

---

## 9. 🧪 직접 해보기

### 방법 1. 웹에서 바로
https://www.db-fiddle.com 에서 위 SQL 을 그대로 실행해 볼 수 있어요. (설치 불필요)

### 방법 2. 스프링 + H2 (내장 DB)
H2 는 **설치 없이** 스프링 안에서 돌아가는 DB 예요. 👉 [05. JPA와 ORM](05-JPA와ORM.md) 에서 해봐요.

### 방법 3. MySQL 설치
```bash
brew install mysql
brew services start mysql
mysql -u root
```

---

## ✅ 정리
- **테이블** = 표, **행** = 데이터 1개, **컬럼** = 항목
- **PK** = 유일한 번호, **FK** = 다른 표를 가리키는 화살표
- CRUD = `INSERT` / `SELECT` / `UPDATE` / `DELETE` — **WHERE 꼭!**
- **JOIN** = 표 합치기, **인덱스** = 색인 (읽기 🚀 쓰기 🐢)
- **트랜잭션** = 전부 성공 or 전부 취소 (`@Transactional`)

---

👈 이전: [03. REST API 설계](03-REST-API설계.md) · 👉 다음: [05. JPA와 ORM](05-JPA와ORM.md)
