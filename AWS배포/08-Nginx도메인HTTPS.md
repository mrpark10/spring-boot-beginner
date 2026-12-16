# 08. Nginx · 도메인 · HTTPS — `https://api.내도메인.com` 만들기

## 🎯 이 장을 마치면
- **리버스 프록시(Nginx)** 를 스프링 앞에 두는 이유를 알고 설정해요
- **도메인** 을 사서 **Route 53** 으로 EC2 에 연결해요
- **Let's Encrypt** 로 무료 HTTPS 인증서를 받고 자동 갱신해요

💻 실습 파일: `deploy/nginx-library.conf`

---

## 1. 왜 스프링 앞에 Nginx 를?

```
                      ┌──────────────── EC2 ────────────────┐
브라우저 ──https:443──▶│ Nginx ──http:8080 (서버 안)──▶ 스프링  │
                      │  · HTTPS 암호 풀기                    │
                      │  · 업로드 크기 제한                    │
                      │  · 정적 파일, 압축, 접속 로그          │
                      └─────────────────────────────────────┘
```
| 이유 | 설명 |
|---|---|
| **HTTPS** | 인증서·암호화를 Nginx 가 처리 (스프링은 신경 안 써도 됨) |
| **80/443 포트** | 1024 아래 포트는 root 권한이 필요해요. 스프링은 일반 사용자로 8080 에서, Nginx 가 대신 443 을 받아요 |
| **보호** | 8080 은 바깥에 안 열고, 이상한 요청·큰 파일을 앞에서 걸러요 |
| **확장** | 나중에 스프링 서버가 2대가 되면 Nginx 가 나눠 줘요 (로드 밸런싱) |
> 💡 **리버스 프록시** = 손님(브라우저) 대신 받아서 뒤의 서버에 전달하는 **안내 데스크**. ([백엔드기초 20](../백엔드기초/20-웹서버와프록시.md))

---

## 2. Nginx 설정 — `deploy/nginx-library.conf`

```nginx
server {
    listen 80;
    server_name api.example.com;            # ← 내 도메인으로

    client_max_body_size 6M;                # 업로드 크기 (스프링 5MB 보다 조금 크게, 13강)

    location / {
        proxy_pass http://127.0.0.1:8080;   # 같은 서버의 스프링으로
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
        proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
        proxy_set_header X-Forwarded-Proto $scheme;   # 원래 http? https?
    }
}
```
| 줄 | 뜻 |
|---|---|
| `proxy_pass` | 받은 요청을 여기로 넘기기 |
| `X-Forwarded-For` | 진짜 손님 IP (안 넘기면 스프링은 모든 요청이 127.0.0.1 에서 온 줄 알아요) |
| `X-Forwarded-Proto` | 원래 https 였다는 정보 → prod 설정 `server.forward-headers-strategy=native` 가 이걸 믿어요 |

```bash
# 내 Mac → 서버
scp -i ~/.ssh/library-key.pem deploy/nginx-library.conf ec2-user@<IP>:~
# 서버
sudo cp ~/nginx-library.conf /etc/nginx/conf.d/library.conf
sudo nano /etc/nginx/conf.d/library.conf      # server_name 을 내 도메인(아직 없으면 IP)으로
sudo nginx -t                                  # 문법 검사 ⭐ (항상!)
sudo systemctl reload nginx
```
이제 브라우저에서 `http://<EC2 IP>/actuator/health` → UP (8080 없이 80 으로!)
→ 보안 그룹에서 **8080 규칙을 삭제** 하세요 (연습용으로 열었다면).

---

## 3. 도메인 연결 — Route 53

### 3-1. 도메인 사기
| 어디서 | 특징 |
|---|---|
| **Route 53 → 도메인 등록** | AWS 안에서 끝, `.com` 1년 십몇 달러 |
| 가비아, 카페24, Cloudflare, Namecheap 등 | 한국어, 결제 편함 → 네임서버만 Route 53 으로 바꾸거나 그 업체 DNS 에서 A 레코드 |
> 💡 도메인이 없으면 이 장의 3~4절은 건너뛰고 **IP 로** 계속해도 돼요. 단, HTTPS 인증서는 도메인이 있어야 받을 수 있어요.

### 3-2. 레코드 만들기
Route 53 → **호스팅 영역** → 내 도메인 → **레코드 생성**
| 항목 | 값 |
|---|---|
| 레코드 이름 | `api` → `api.example.com` |
| 레코드 유형 | **A** (이름 → IPv4) |
| 값 | **탄력적 IP** ([5장](05-EC2만들기.md) 5절) |
| TTL | 300 (초) |

```bash
dig +short api.example.com      # 내 Mac 에서. 탄력적 IP 가 나오면 성공 (몇 분 걸릴 수 있어요)
```
| DNS 레코드 | 뜻 |
|---|---|
| **A** | 이름 → IPv4 주소 |
| **CNAME** | 이름 → 다른 이름 (별명) |
| **NS** | 이 도메인의 전화번호부(네임서버)는 어디 |
| TTL | 다른 컴퓨터가 이 답을 기억해 두는 시간 |

---

## 4. ⭐ HTTPS — Let's Encrypt (무료 인증서)

### 왜 HTTPS?
- HTTP 는 **엽서** 📮 — 중간에서 누구나 읽어요 (비밀번호, 토큰 😱)
- HTTPS 는 **잠긴 상자** 🔒 — 암호화 + "진짜 그 사이트" 확인 (인증서)
- 브라우저는 HTTP 사이트에 "안전하지 않음" 경고, 프론트엔드(https)에서 http API 호출은 막혀요(혼합 콘텐츠)

### certbot 설치와 발급 (Amazon Linux 2023)
certbot 공식 안내의 pip 방식:
```bash
sudo dnf install -y python3 augeas-libs
sudo python3 -m venv /opt/certbot
sudo /opt/certbot/bin/pip install --upgrade pip
sudo /opt/certbot/bin/pip install certbot certbot-nginx
sudo ln -s /opt/certbot/bin/certbot /usr/bin/certbot

sudo certbot --nginx -d api.example.com     # 이메일 입력, 약관 동의
```
certbot 이 하는 일:
1. Let's Encrypt 에 "이 도메인 내 거예요" 증명 (80 포트로 확인 → **보안 그룹 80 열려 있어야** 해요)
2. 인증서 받아서 `/etc/letsencrypt/live/api.example.com/` 에 저장
3. **Nginx 설정에 `listen 443 ssl` 과 http → https 리다이렉트를 자동으로 추가**

```bash
curl -I https://api.example.com/actuator/health     # HTTP/1.1 200 🔒
curl -I http://api.example.com/actuator/health      # 301 → https 로 이동
```

### 자동 갱신
Let's Encrypt 인증서는 **90일** 짜리예요. 자동 갱신을 걸어 둬요.
```bash
sudo certbot renew --dry-run      # 갱신 연습 (성공하면 OK)
echo "0 3 * * * root /opt/certbot/bin/python -c 'import random, time; time.sleep(random.random()*3600)' && certbot renew -q" \
  | sudo tee -a /etc/crontab > /dev/null
```
(하루 한 번, 만료 30일 전이면 갱신. cron 이 없으면 `sudo dnf install -y cronie && sudo systemctl enable --now crond`)

---

## 5. 🧪 최종 확인
- [ ] `https://api.example.com/actuator/health` → UP 🔒
- [ ] `https://api.example.com/lesson8/books` → 책 목록 (RDS 데이터)
- [ ] `http://...` → https 로 자동 이동
- [ ] 보안 그룹: 22(내 IP), 80, 443 만. 8080·3306 ❌
- [ ] 브라우저 자물쇠 클릭 → 인증서 발급자 Let's Encrypt

> 🎨 프론트엔드 저장소(frontend-beginner)의 API 주소를 이 https 주소로 바꾸면 진짜 서비스처럼 동작해요. 다른 도메인에서 부르면 **CORS** 설정이 필요해요 ([백엔드기초 07](../백엔드기초/07-보안기초.md)).

---

## 😱 자주 하는 실수 & 에러
| 증상 | 원인 | 해결 |
|---|---|---|
| **502 Bad Gateway** | Nginx 는 OK, 뒤의 스프링이 꺼짐 | `systemctl status library` |
| **504 Gateway Timeout** | 스프링 응답이 너무 느림 | 느린 API·DB 확인 |
| **413 Request Entity Too Large** | 업로드가 `client_max_body_size` 초과 | 값 늘리기 |
| `nginx: [emerg] ...` (reload 실패) | 설정 문법 오류 | `sudo nginx -t` 로 줄 번호 확인 |
| certbot `Timeout during connect` | 80 포트 막힘 / DNS 가 아직 안 퍼짐 | 보안 그룹 80, `dig` 확인 |
| 로그에 IP 가 전부 127.0.0.1 | X-Forwarded 헤더 안 넘김 | `proxy_set_header` 줄 |
| 스프링이 만든 리다이렉트 주소가 http | Proto 헤더 / `forward-headers-strategy` | 둘 다 설정 (prod 에 있어요) |

---

## ✏️ 연습문제

**1.** 브라우저에 `502 Bad Gateway` 가 떴어요. 서버에서 무엇부터 확인할까요?

<details>
<summary>정답 보기</summary>

Nginx 는 살아 있고 **뒤의 스프링이 대답을 안 한다** 는 뜻이에요. ① `sudo systemctl status library` ② `curl localhost:8080/actuator/health` ③ `sudo journalctl -u library -n 100` ④ `sudo tail /var/log/nginx/error.log`
</details>

**2.** `www.example.com` 도 같은 서버로 보내려면?

<details>
<summary>정답 보기</summary>

Route 53 에 `www` A 레코드(같은 탄력적 IP) 또는 CNAME 추가 → Nginx `server_name api.example.com www.example.com;` → `sudo certbot --nginx -d api.example.com -d www.example.com` 로 인증서에 이름 추가.
</details>

---

## ✅ 정리
- **Nginx** = 리버스 프록시: 443/80 을 받아 `127.0.0.1:8080` 스프링으로. 설정 후 **`nginx -t`**
- 도메인 → **Route 53 A 레코드** → 탄력적 IP
- **certbot --nginx** = 무료 HTTPS + 자동 리다이렉트, 90일 → 자동 갱신
- 보안 그룹 최종: 22(내 IP) · 80 · 443. 8080/3306 은 닫기
- 502 = 스프링 꺼짐, 413 = 업로드 크기, 504 = 너무 느림

---

👈 이전: [07. RDS — MySQL](07-RDS.md) · 👉 다음: [09. Docker](09-Docker.md)
