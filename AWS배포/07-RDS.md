# 07. RDS — 관리형 MySQL 붙이기 ⭐

## 🎯 이 장을 마치면
- **RDS MySQL** 을 만들고, **EC2 에서만** 접속되게 보안 그룹을 설정해요
- EC2 에서 `mysql` 로 접속해 **앱 전용 계정** 을 만들어요
- 스프링을 RDS 에 연결해서 Flyway 가 테이블을 만드는 걸 확인해요
- 자동 백업 · 스냅샷 · 시간대 설정을 알아요

---

## 1. 왜 EC2 에 MySQL 을 직접 안 깔고 RDS 를?

| 일 | EC2 에 직접 설치 | **RDS** |
|---|---|---|
| 설치·업그레이드 | 내가 | AWS 가 (버전 고르기만) |
| 백업 | 직접 스크립트 | **자동 백업 + 특정 시각으로 복구(PITR)** |
| 서버 고장 | 내가 복구 | (Multi-AZ 켜면) 자동 전환 |
| 모니터링 | 직접 | CloudWatch 그래프 기본 제공 |
| 비용 | 싸요 | 조금 더 비싸요 |
| SSH 접속 | 가능 | ❌ (DB 접속만) |
> 💡 **데이터는 서버보다 소중해요.** 서버(EC2)는 날아가도 jar 로 다시 만들면 되지만, 데이터는 백업이 없으면 끝이에요. 그래서 DB 는 관리형을 많이 써요.

---

## 2. RDS 만들기 (콘솔)

콘솔 검색 → **Aurora and RDS** → **데이터베이스 생성**

| 항목 | 선택 | 메모 |
|---|---|---|
| 생성 방식 | **표준 생성** | 옵션을 직접 봐요 |
| 엔진 | **MySQL**, 버전 **8.4.x** | Aurora 는 더 비싸요 |
| 템플릿 | **프리 티어** (내 계정에 없으면 **개발/테스트** + 아래처럼 최소 사양) | |
| 배포 옵션 | **단일 AZ** | Multi-AZ 는 2배 비용 (운영용) |
| DB 인스턴스 식별자 | `library-db` | |
| 마스터 사용자 이름 | `admin` | |
| 자격 증명 관리 | **자체 관리** → 긴 비밀번호 직접 입력 (비밀번호 관리자에 저장!) | (AWS Secrets Manager 도 있어요 — 월 요금) |
| 인스턴스 클래스 | **db.t4g.micro** 또는 **db.t3.micro** | 프리 티어 대상인지 화면에서 확인 |
| 스토리지 | gp3 **20 GiB**, **스토리지 자동 조정 끄기** | 모르는 사이 커지지 않게 |
| 연결 | ⭐ **EC2 컴퓨팅 리소스에 연결** → `library-api` 선택 | 보안 그룹을 **자동으로** 짝지어 줘요 |
| 퍼블릭 액세스 | **아니요** ⭐ | 인터넷에서 DB 직접 접속 금지 |
| 추가 구성 → 초기 데이터베이스 이름 | **`library`** | 안 적으면 DB 가 없어서 직접 만들어야 해요 |
| 백업 보존 기간 | 1~7일 | 연습이면 1일 |
| 암호화 | 기본(켜짐) 그대로 | |

→ **데이터베이스 생성** → 상태가 **사용 가능** 이 될 때까지 5~10분 ☕

### "EC2 컴퓨팅 리소스에 연결" 이 해 주는 일
```
library-api (EC2)                         library-db (RDS)
 └ 보안 그룹 ec2-rds-1  ──3306──▶  보안 그룹 rds-ec2-1 (소스 = ec2-rds-1 만 허용)
```
[4장](04-네트워크기초.md) 에서 설계한 "**DB 는 EC2 보안 그룹에서만**" 을 자동으로 만들어 줘요. 직접 만들려면 `library-rds-sg` 인바운드 3306 소스 = `library-ec2-sg`.

### 엔드포인트 확인
RDS → `library-db` → **연결 및 보안** → **엔드포인트**
```
library-db.abcdefg12345.ap-northeast-2.rds.amazonaws.com   포트 3306
```
이게 DB 의 주소예요. (IP 대신 이름 — 장애 전환 때도 이름은 그대로)

---

## 3. EC2 에서 접속해 보기

```bash
ssh library
sudo dnf install -y mariadb105        # mysql 명령어 (MySQL 호환 클라이언트)
mysql -h library-db.abcdefg12345.ap-northeast-2.rds.amazonaws.com -u admin -p
```
```sql
SHOW DATABASES;            -- library 가 보이면 OK
SELECT NOW(), @@time_zone; -- 시간대 확인 (기본 UTC)
```
> ❌ 내 Mac 에서 직접 `mysql -h ...` 하면 **안 돼요** (퍼블릭 액세스 끔 + 보안 그룹). 정상이에요! 내 컴퓨터의 GUI 로 보고 싶으면 **SSH 터널**:
> ```bash
> ssh -i ~/.ssh/library-key.pem -N -L 3307:<RDS엔드포인트>:3306 ec2-user@<EC2 IP>
> # 이제 내 Mac 의 localhost:3307 = RDS (DBeaver 등으로 접속)
> ```

### 앱 전용 계정 만들기 (최소 권한)
```sql
CREATE USER 'library_app'@'%' IDENTIFIED BY '또-다른-긴-비밀번호';
GRANT SELECT, INSERT, UPDATE, DELETE, CREATE, ALTER, INDEX, DROP, REFERENCES ON library.* TO 'library_app'@'%';
```
`'%'` 지만 **보안 그룹이 EC2 만 통과시키니까** 실제로는 EC2 에서만 들어와요. 마스터(admin)는 관리용으로만 쓰고 앱에는 이 계정을. ([데이터베이스 14장](../데이터베이스/14-MySQL실전.md) 2절)

---

## 4. ⭐ 스프링을 RDS 에 연결

서버의 `~/app/app.env`:
```bash
SPRING_PROFILES_ACTIVE=prod
DB_URL=jdbc:mysql://library-db.abcdefg12345.ap-northeast-2.rds.amazonaws.com:3306/library?serverTimezone=Asia/Seoul&characterEncoding=UTF-8
DB_USERNAME=library_app
DB_PASSWORD=또-다른-긴-비밀번호
```
```bash
sudo systemctl restart library
sudo journalctl -u library -n 50 --no-pager | grep -i -E "flyway|started|error"
# Migrating schema `library` to version "1 - create library tables"
# Migrating schema `library` to version "2 - insert sample data"
# Started DemoApplication in 9.8 seconds
curl -s localhost:8080/lesson8/books | head -c 200     # V2 연습 데이터 5권
```
그리고 RDS 에서:
```sql
USE library;
SHOW TABLES;                         -- books, flyway_schema_history, loans, members
SELECT version, description FROM flyway_schema_history;
```
이제 `POST /lesson8/books` 로 만든 책은 **서버를 재시작해도 남아요!** 🎉 (H2 메모리와의 차이)

---

## 5. 운영 설정

### 5-1. 시간대 — 파라미터 그룹
RDS 의 기본 시간대는 **UTC**. `NOW()` 가 한국보다 9시간 느려요.
1. RDS → **파라미터 그룹** → 생성: 패밀리 `mysql8.4`, 이름 `library-mysql84`
2. 편집 → `time_zone` = `Asia/Seoul` 저장
3. `library-db` → 수정 → DB 파라미터 그룹 = `library-mysql84` → **즉시 적용** → 재부팅
> 우리 JDBC URL 에 `serverTimezone=Asia/Seoul` 도 있어서, 자바에서 넣는 날짜는 이미 맞게 들어가요. 파라미터 그룹은 DB 안의 `NOW()` 같은 함수를 위해서예요.

### 5-2. 백업과 복구
| 기능 | 설명 |
|---|---|
| **자동 백업** | 매일 + 트랜잭션 로그 → 보존 기간 안의 **아무 시각으로나 복구** (새 DB 로 만들어져요) |
| **수동 스냅샷** | 큰 변경 전에 찍어 두기. **DB 를 지워도 남아요** (용량 요금) |
| 삭제할 때 | "최종 스냅샷 생성" 을 물어봐요 — 연습이면 끄고, 운영이면 꼭 켜기 |

### 5-3. 비용 아끼기
- RDS 는 **켜져 있는 시간** 만큼 과금. 며칠 안 쓸 땐 **일시 중지(stop)** 가능 (단, **7일 뒤 자동으로 다시 켜져요!**)
- 다 끝나면 **삭제** ([12장](12-운영과비용정리.md))

---

## 😱 자주 하는 실수 & 에러
| 에러 / 증상 | 원인 | 해결 |
|---|---|---|
| `Communications link failure` (EC2 에서) | RDS 보안 그룹이 EC2 를 허용 안 함 / 엔드포인트 오타 | 인바운드 3306 소스 = EC2 보안 그룹 |
| 내 Mac 에서 접속 안 됨 | 퍼블릭 액세스 끔 (정상) | SSH 터널 |
| `Unknown database 'library'` | 초기 DB 이름 안 적음 | `CREATE DATABASE library CHARACTER SET utf8mb4;` |
| `Access denied for user 'library_app'` | 비밀번호 / 권한 | GRANT 다시, app.env 확인 |
| 날짜가 9시간 차이 | 시간대 | 5-1 |
| 생각보다 요금이 큼 | Multi-AZ, 큰 클래스, 자동 조정 스토리지, 스냅샷 | 설정 확인 |
| 퍼블릭 액세스를 "예" + 3306 `0.0.0.0/0` | 😱 전 세계 공격 대상 | 절대 ❌ |

---

## ✏️ 연습문제

**1.** RDS 에 접속해서 `SHOW VARIABLES LIKE 'character_set_server';` 를 확인하세요. utf8mb4 가 아니면 어떻게 할까요?

<details>
<summary>정답 보기</summary>

MySQL 8.x RDS 는 기본이 `utf8mb4` 예요. 아니라면 5-1 의 파라미터 그룹에서 `character_set_server=utf8mb4`, `collation_server=utf8mb4_0900_ai_ci` 를 설정해요. (DB 를 만들 때 `CREATE DATABASE ... CHARACTER SET utf8mb4` 로도)
</details>

**2.** 친구가 "DB 를 내 노트북 DBeaver 에서 보고 싶어서 퍼블릭 액세스를 켜고 3306 을 0.0.0.0/0 으로 열었어" 라고 해요. 더 안전한 방법은?

<details>
<summary>정답 보기</summary>

SSH 터널 (`ssh -N -L 3307:<RDS>:3306 ec2-user@<EC2>`) 로 EC2 를 거쳐 접속해요. RDS 는 계속 비공개, 보안 그룹도 그대로. 꼭 공개해야 한다면 소스를 **내 IP/32** 로만.
</details>

**3.** 실수로 `DELETE FROM books;` 를 실행했어요 (오후 3시 10분). RDS 에서 어떻게 살릴까요?

<details>
<summary>정답 보기</summary>

자동 백업이 켜져 있다면 **특정 시점으로 복원** → 오후 3시 9분 → **새 DB 인스턴스** 가 만들어져요. 거기서 books 를 꺼내 원래 DB 에 다시 넣거나(덤프), 앱의 DB_URL 을 새 DB 로 바꿔요. 그래서 백업 보존 기간을 0으로 두면 안 돼요!
</details>

---

## ✅ 정리
- RDS = AWS 가 관리하는 MySQL (백업·패치·모니터링)
- 만들 때: MySQL 8.4 · 단일 AZ · micro · 20GiB(자동 조정 끔) · **EC2 컴퓨팅 리소스에 연결** · **퍼블릭 액세스 아니요** · 초기 DB `library`
- 접속은 EC2 에서 (`mariadb105`), 내 Mac 은 SSH 터널
- 앱은 전용 계정 + `app.env` 의 `DB_URL` → Flyway 가 테이블 생성
- 시간대는 파라미터 그룹, 백업 보존 기간 > 0, 큰 변경 전 스냅샷

---

👈 이전: [06. EC2 에서 스프링 실행](06-EC2에서스프링실행.md) · 👉 다음: [08. Nginx · 도메인 · HTTPS](08-Nginx도메인HTTPS.md)
