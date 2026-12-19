# 05. DNS — 인터넷의 전화번호부

## 🎯 이 장을 마치면
- 도메인 이름이 IP 로 바뀌는 **조회 순서** 를 그림으로 설명해요
- A, AAAA, CNAME, MX, TXT, NS 레코드를 구별해요
- **TTL** 과 캐시 때문에 "DNS 를 바꿨는데 반영이 안 돼요" 가 생기는 이유를 알아요

💻 실습: `./gradlew -q runNet -Pdemo=NetCh05Dns` (인터넷 필요)

---

## 1. 왜 필요해요?

사람은 `github.com` 을 기억하고, 컴퓨터는 `20.200.245.247` 로 찾아가요.
**DNS (Domain Name System)** = 이름 → IP 를 알려 주는 전 세계 분산 전화번호부.

### 실행 결과
```
🔎 localhost                    → [127.0.0.1, 0:0:0:0:0:0:0:1]  (43 ms)
🔎 example.com                  → [172.66.147.243, 104.20.23.154, 2606:4700:10:0:0:0:6814:179a, 2606:4700:10:0:0:0:ac42:93f3]  (58 ms)
🔎 github.com                   → [20.200.245.247]  (32 ms)
🔎 없는도메인-gujeuk-12345.com       → ❌ 그런 이름 없음 (UnknownHostException)
```
(IP 와 시간은 사는 곳·시점에 따라 달라요)
- 이름 하나에 IP 가 **여러 개** 일 수 있어요 → 여러 서버로 나눠 받기, IPv4 + IPv6
- 없는 이름이면 자바는 `UnknownHostException`

---

## 2. 도메인 이름의 구조 — 오른쪽이 큰 단위

```
       api . library . example . com . (루트)
       └┬┘   └──┬──┘   └──┬──┘   └┬┘
    서브도메인         2단계 도메인   최상위 도메인(TLD)
```
- `.com`, `.kr`, `.io` = 최상위 도메인 (TLD)
- `example.com` = 우리가 돈 내고 사는 부분 (가비아, AWS Route 53 등에서)
- `api.example.com`, `www.example.com` = 산 사람이 마음대로 만드는 서브도메인

---

## 3. 조회 순서 🔍

```
브라우저: "api.example.com 주소가 뭐예요?"
 ① 브라우저 캐시 → ② 운영체제 캐시 / hosts 파일
 ③ 리졸버 (공유기·통신사 DNS 서버, 또는 8.8.8.8 / 1.1.1.1)   ← 여기가 대신 찾아다녀요
      │
      ├─▶ ④ 루트 서버(.)      "com 은 저기 a.gtld-servers.net 에 물어봐"
      ├─▶ ⑤ .com 서버         "example.com 은 ns1.example-dns.com 담당이야"
      └─▶ ⑥ example.com 담당  "api.example.com = 13.125.10.20 (TTL 300초)"
 ⑦ 리졸버가 답을 캐시해 두고 브라우저에게 전달
```

| 단계 | 누구 | 비유 |
|---|---|---|
| 리졸버 | 대신 찾아 주는 DNS 서버 | 114 안내원 |
| 루트 서버 | `.com`, `.kr` 담당이 누군지 앎 | 전국 안내 |
| TLD 서버 | `.com` 아래 도메인 담당이 누군지 앎 | 지역 안내 |
| 권한 있는 서버 (Authoritative) | 최종 답을 가진 곳 (Route 53 등) | 그 회사 대표번호 |

> 💡 대부분은 ①~③ 캐시에서 끝나요. 실습의 "캐시 효과" 를 보세요.

### 캐시 효과
```
⏱ 캐시 효과 (wikipedia.org — 아직 안 물어본 이름)
   1번째: 93.05 ms
   2번째: 0.01 ms
```
두 번째는 자바(JVM)가 저장해 둔 답을 써서 거의 0ms 예요.

---

## 4. 레코드 종류

`dig example.com A` 처럼 종류를 골라 물어볼 수 있어요 (11장).

| 레코드 | 뜻 | 예 | 언제 |
|---|---|---|---|
| **A** | 이름 → IPv4 | `api.example.com → 13.125.10.20` | EC2 고정 IP 연결 |
| **AAAA** | 이름 → IPv6 | `→ 2606:4700::...` | |
| **CNAME** | 이름 → **다른 이름** (별명) | `www.example.com → example.com` | CDN, 로드밸런서 주소 연결 |
| **MX** | 메일 받을 서버 | `example.com → mail.google.com` | 구글 워크스페이스 메일 |
| **TXT** | 아무 글자 (소유 확인, 메일 보안) | `"google-site-verification=..."` | 도메인 주인 인증, SPF |
| **NS** | 이 도메인을 담당하는 DNS 서버 | `example.com → ns-123.awsdns-45.com` | 도메인 사고 Route 53 으로 옮길 때 |

> 💡 [AWS 8장](../AWS배포/08-Nginx도메인HTTPS.md) 에서 Route 53 에 **A 레코드** 로 EC2 의 탄력적 IP 를 연결했죠. certbot 이 인증서를 줄 때도 "이 도메인이 진짜 이 서버를 가리키나?" 를 DNS 로 확인해요.

---

## 5. TTL — 캐시 유효 시간 ⏳

DNS 답에는 **TTL (Time To Live, 초)** 이 붙어 있어요. "이 답은 300초 동안 믿어도 돼".

```
api.example.com.  300  IN  A  13.125.10.20
                  └ TTL 300초 = 5분
```

### "IP 를 바꿨는데 어떤 사람은 옛날 서버로 가요!" 😱
→ 리졸버들이 **TTL 이 끝날 때까지 옛날 답을 캐시** 하고 있어서예요.

**서버 이사 요령**
1. 이사 며칠 전에 TTL 을 짧게 (3600 → 60)
2. 옛 TTL 이 다 지나면 IP 변경
3. 옛 서버도 한동안 켜 두기
4. 안정되면 TTL 다시 길게

### 자바(JVM)의 DNS 캐시
JVM 도 자기만의 캐시가 있어요. 성공한 답은 보통 30초 동안 기억해요 (`networkaddress.cache.ttl` 보안 설정). 아주 오래된 설정에서는 **영원히** 캐시해서, AWS 로드밸런서 IP 가 바뀌면 장애가 난 사례도 있어요.

---

## 6. hosts 파일 — 내 컴퓨터만의 전화번호부

```
/etc/hosts  (macOS, 리눅스)
127.0.0.1   localhost
127.0.0.1   library.local      ← 이렇게 추가하면 http://library.local:8080 이 내 컴퓨터로
```
DNS 서버에 묻기 **전에** 먼저 봐요. 개발할 때 가짜 도메인을 만들 때 써요.
> ⚠️ 악성 프로그램이 hosts 를 바꿔 `bank.com` 을 가짜 사이트로 보내기도 해요. 그래서 수정에 관리자 권한(sudo)이 필요해요.

---

## ⚠️ 자주 하는 실수

| 증상 | 원인 |
|---|---|
| `UnknownHostException` | 도메인 오타, 인터넷 끊김, DNS 서버 문제 |
| 도메인을 샀는데 바로 안 열림 | 네임서버 변경·전파 시간 (보통 몇 분 ~ 길면 48시간) |
| IP 바꾼 뒤 일부 사용자만 옛 서버로 | TTL 캐시 |
| `www` 는 되는데 맨 도메인(`example.com`)은 안 됨 | 둘은 다른 레코드. 둘 다 등록 |

---

## ✏️ 연습문제

**1.** `www.example.com` 을 `example.com` 과 같은 곳으로 보내고 싶어요. 어떤 레코드가 어울릴까요?

<details>
<summary>정답 보기</summary>

CNAME (`www.example.com → example.com`). 별명처럼 다른 이름을 가리켜요.
</details>

**2.** TTL 이 86400(하루)인 A 레코드의 IP 를 바꿨어요. 최악의 경우 언제까지 옛 IP 로 가는 사람이 있을까요?

<details>
<summary>정답 보기</summary>

약 **하루**. 바꾸기 직전에 캐시한 리졸버는 TTL 이 끝날 때까지 옛 답을 써요. 그래서 이사 전에 TTL 을 줄여 둬요.
</details>

**3.** 우리 회사 메일을 구글로 받으려면 어떤 레코드를 설정해야 할까요?

<details>
<summary>정답 보기</summary>

MX 레코드 (구글이 알려 주는 메일 서버 주소). 보통 소유 확인을 위해 TXT 레코드도 같이.
</details>

**4.** `NetCh05Dns` 에서 `localhost` 의 결과에 `0:0:0:0:0:0:0:1` 은 무엇일까요?

<details>
<summary>정답 보기</summary>

IPv6 의 루프백 주소 (`::1`). IPv4 의 127.0.0.1 과 같은 "내 컴퓨터 자신".
</details>

---

## ✅ 정리
- DNS = 이름 → IP. 캐시(브라우저·OS·리졸버) → 루트 → TLD → 권한 서버
- 레코드: **A**(IPv4) · AAAA(IPv6) · **CNAME**(별명) · MX(메일) · TXT(확인) · NS(담당 서버)
- **TTL** 동안 캐시 → 바꿔도 바로 안 바뀜. 이사 전엔 TTL 줄이기
- hosts 파일 = 내 컴퓨터만의 전화번호부

---

👈 [04. TCP 와 UDP](04-TCP와UDP.md) · 👉 다음: [06. HTTP 깊게 보기](06-HTTP깊게보기.md)
