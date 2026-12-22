# 04. ⭐ URL 단축기 — 설계 문제 하나를 끝까지

## 🎯 이 장을 마치면
- 1장의 4단계로 URL 단축기를 설계해요
- 짧은 코드를 만드는 방법(해시 vs id + **Base62**)을 비교해요
- 서버 여러 대에서 안 겹치는 id — **Snowflake** — 를 만들어요
- **301 vs 302** 의 차이를 설명해요

💻 `Base62.java`, `SnowflakeIdGenerator.java`, `UrlShortenerController.java`

---

## ① 요구사항

| 기능 | 비기능 (2장 추정) |
|---|---|
| 긴 URL → 짧은 URL (최대한 짧게) | 하루 100만 개 생성 → 쓰기 최대 ~35 QPS |
| 짧은 URL → 원래 URL 로 이동 | 읽기 최대 ~3,500 QPS, 이동은 빠르게 |
| (선택) 만료, 통계 | 5년 18억 개 → 코드 공간 충분해야 |

## ② 큰 그림

```
POST /design/urls {"url":"https://..."}  →  201 {"code":"9vCGR36K5O"}
GET  /design/urls/9vCGR36K5O             →  302 Location: https://...

손님 ─▶ LB ─▶ API ──(읽기)──▶ Redis 캐시 ──(없으면)──▶ DB: urls(code PK, long_url, created_at)
                   └─(쓰기)─▶ id 생성 → Base62 → DB
```
이 저장소의 `UrlShortenerController` 는 저장소를 메모리 Map 으로 줄인 연습판이에요:
```bash
curl -X POST localhost:8089/design/urls -H 'Content-Type: application/json' -d '{"url":"https://spring.io/projects/spring-boot"}'
# {"shortUrl":"/design/urls/9vCGR36K5O","code":"9vCGR36K5O"}

curl -i localhost:8089/design/urls/9vCGR36K5O
# HTTP/1.1 302
# Location: https://spring.io/projects/spring-boot
```

---

## ③ 깊게 1 — 짧은 코드를 어떻게 만들까

### 방법 A: 해시 (MD5/SHA) 앞부분 자르기
`md5("https://...")` → 앞 7글자
- 같은 URL → 같은 코드 (자동으로 중복 제거)
- ❌ **충돌**: 다른 URL 이 같은 7글자가 될 수 있음 → DB 확인 후 다시 (소금 추가) → 쓰기마다 조회

### 방법 B: 고유 id → Base62 (이 저장소)
숫자 id 를 62진법(0-9, a-z, A-Z)으로:
```bash
./gradlew -q runDesign -Pdemo=base62
```
```
                   0 → 0        → 0
                  61 → Z        → 61
                  62 → 10       → 62
                 125 → 21       → 125
           1,000,000 → 4c92     → 1,000,000
   3,521,614,606,207 → ZZZZZZZ  → 3,521,614,606,207
7자리로 만들 수 있는 개수: 62^7 = 3,521,614,606,208
```
- 7자리 = **3.5조 개** — 5년 18억 개의 약 2000배 여유
- 충돌 없음 (id 가 고유하니까)
- ❌ 순서대로 id 면 코드를 **예측** 할 수 있음 (`4c92` 다음은 `4c93`) → 남의 링크 훑어보기. 필요하면 id 를 섞거나(XOR·셔플) 무작위 id

```java
public static String encode(long value) {
    StringBuilder sb = new StringBuilder();
    while (value > 0) {
        sb.append(ALPHABET.charAt((int) (value % 62)));
        value /= 62;
    }
    return sb.reverse().toString();
}
```
| | 해시 | id + Base62 |
|---|---|---|
| 충돌 | 있음 (확인 필요) | 없음 |
| 같은 URL 재사용 | 자동 | 따로 조회 (long_url 인덱스) |
| 예측 가능 | 어려움 | 쉬움 (순서 id 면) |
| id 생성기 | 필요 없음 | 필요 ↓ |

---

## ③ 깊게 2 — 서버 여러 대에서 안 겹치는 id

| 방법 | 문제 |
|---|---|
| DB AUTO_INCREMENT | DB 한 대에 의존, 쓰기마다 DB 왕복 |
| UUID (128비트) | 안 겹치지만 길어요 → Base62 로도 22자 |
| 범위 나눠 주기 (서버 1은 1~100만...) | 범위 관리 서버 필요 |
| **Snowflake** | 각 서버가 혼자 만들어도 안 겹침, 64비트, 시간 순 |

### Snowflake 구조
```
| 0 | 시간 41비트 (ms, 약 69년) | 서버 번호 10비트 (1024대) | 순번 12비트 (ms당 4096개) |
```
```java
return ((now - EPOCH) << (MACHINE_BITS + SEQUENCE_BITS)) | (machineId << SEQUENCE_BITS) | sequence;
```
```bash
./gradlew -q runDesign -Pdemo=snowflake
```
```
128737965894561792  (time=2026-12-22T05:58:42.905Z machine=7 seq=0)  base62=9vCw5aWYAE
128737965953282048  (time=2026-12-22T05:58:42.919Z machine=7 seq=0)  base62=9vCw5eVmpy
128737965953282049  (time=2026-12-22T05:58:42.919Z machine=7 seq=1)  base62=9vCw5eVmpz
1,000,000개 만들기: 274 ms, 겹친 것: 0개
```
- 같은 ms 의 두 번째 id 는 `seq=1` → 1 차이
- 백만 개 274ms, 겹침 0
- Base62 로 바꾸면 **10글자** (7글자보다 길어요 — 시간 비트 때문. 짧은 게 최우선이면 DB 시퀀스·범위 방식 + Base62 로 7글자)

### ⚠️ 시계가 거꾸로 가면
서버 시간이 NTP 동기화로 뒤로 가면 같은 id 가 다시 나올 수 있어요. 이 구현은 **멈추고 예외** 를 던져요:
```java
if (now < lastMillis) {
    throw new IllegalStateException("시계가 거꾸로 갔어요 ... — id 가 겹칠 수 있어서 멈춰요");
}
```
(테스트 `Snowflake_시계가_거꾸로_가면_멈춘다` 에서 시계를 바꿔 끼워 확인해요)

---

## ③ 깊게 3 — 301 vs 302

| | 301 Moved Permanently | 302 Found (임시) |
|---|---|---|
| 브라우저 | **기억** 해서 다음부터 단축 서버를 안 거침 | 매번 단축 서버를 거침 |
| 서버 부하 | 적음 | 많음 |
| 클릭 통계 | ❌ (두 번째부터 모름) | ⭕ |
| 링크 수정·만료 | 어려움 (브라우저가 기억) | 쉬움 |

이 저장소는 **302** — 통계와 만료를 할 수 있게. 부하는 캐시로 해결해요.

## ③ 깊게 4 — 읽기 3,500 QPS

- **캐시**: 코드 → URL 은 거의 안 바뀌어서 캐시에 딱. 자주 읽는 20% = 10GB → Redis 한 대 (2장)
- **CDN·엣지**: 전 세계 손님이면 리다이렉트를 엣지에서
- 생성은 **처리율 제한** (스팸 방지) — 이 저장소는 토큰 버킷 10개, 초당 1개 (5장):
```bash
for i in $(seq 1 12); do curl -s -o /dev/null -w "%{http_code} " -X POST localhost:8089/design/urls ...; done
# 201 201 201 201 201 201 201 201 201 429 429 429     (앞에서 1개 만든 뒤라 9개 + 429)
```
- 입력 검증: `http://`·`https://` 만 (`javascript:` 같은 위험한 주소 거절 — 테스트 `http_주소가_아니면_400`)

## ④ 정리

| 선택 | 포기 |
|---|---|
| id + Base62 (충돌 없음) | 같은 URL 자동 재사용, 코드 예측 어려움 |
| Snowflake (DB 없이 id) | 7글자보다 긴 코드 |
| 302 (통계·만료) | 서버 부하 (→ 캐시) |
장애: 캐시가 죽으면 DB 로 3,500 QPS → 읽기 Replica 로 대비. id 생성기 서버 번호가 겹치면 id 충돌 → 서버 번호를 배포 설정으로 관리.

---

## ✏️ 연습문제

**1.** 6자리 Base62 로 만들 수 있는 코드 수는? 하루 100만 개면 몇 년 쓸 수 있나요?

<details>
<summary>정답 보기</summary>

62^6 ≈ 568억 개. 하루 100만 개면 약 56,800일 ≈ **155년**. (6자리로도 충분하다는 결론 — 추정이 설계를 바꿔요)
</details>

**2.** 같은 긴 URL 을 여러 사람이 줄이면 같은 코드를 주고 싶어요. id + Base62 방식에서 어떻게 할까요?

<details>
<summary>정답 보기</summary>

`long_url` 에 인덱스(또는 해시 칸에 유니크 인덱스)를 두고, 만들기 전에 조회해서 있으면 그 코드를 돌려줘요. (사용자별 통계가 필요하면 오히려 따로 만드는 게 맞을 수도 — 요구사항에 따라)
</details>

**3.** 광고 회사가 "클릭 수를 정확히 세 주세요" 라고 해요. 301 과 302 중 무엇을, 왜?

<details>
<summary>정답 보기</summary>

302. 301 은 브라우저가 기억해서 두 번째 클릭부터 단축 서버에 오지 않아 셀 수 없어요.
</details>

---

## ✅ 정리
- 요구사항·추정 → API(POST 생성, GET 302) → 저장(code PK) + 캐시
- 코드: 해시(충돌) vs **id + Base62** (62^7 ≈ 3.5조)
- id: **Snowflake** = 시간 41 + 서버 10 + 순번 12 (실측 백만 개 겹침 0), 시계 역행 주의
- 301(부하↓, 통계✗) vs 302(통계·만료⭕). 읽기는 캐시, 생성은 처리율 제한

---

👈 [03. 확장의 기본](03-확장의기본.md) · 👉 다음: [05. 처리율 제한기](05-처리율제한기.md)
