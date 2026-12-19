# 04. ⭐ TCP 와 UDP — 전화와 엽서

## 🎯 이 장을 마치면
- TCP 가 **빠짐없이, 순서대로** 를 어떻게 지키는지 알아요 (번호표, 확인 응답, 재전송)
- **3-way handshake** 와 **4-way handshake** 를 그림으로 그려요
- `ServerSocket` / `Socket` 으로 TCP 에코 서버를 직접 만들어요
- UDP 를 언제 쓰는지 판단해요

💻 실습: `./gradlew -q runNet -Pdemo=NetCh04TcpEcho`, `-Pdemo=NetCh04Udp`

---

## 1. 한눈에 비교

| | TCP | UDP |
|---|---|---|
| 비유 | 📞 전화 (먼저 연결, 대화, 끊기) | 📮 엽서 (주소 적어서 던지기) |
| 연결 | 먼저 연결 (handshake) | 없음 |
| 도착 보장 | ⭕ 안 오면 다시 보냄 | ❌ |
| 순서 보장 | ⭕ | ❌ |
| 속도 | 상대적으로 느림 | 빠름 |
| 헤더 크기 | 20바이트 이상 | 8바이트 |
| 쓰는 곳 | **HTTP(1.1, 2)**, SSH, DB 연결, 이메일 | DNS 질문, 게임, 영상 통화, 스트리밍, **HTTP/3 (QUIC)** |

> 💡 백엔드에서 만나는 거의 모든 것(HTTP, MySQL, Redis)은 **TCP** 예요.

---

## 2. TCP 가 약속을 지키는 방법

### ① 번호표 (Sequence Number)
보내는 바이트마다 번호를 붙여요. 받는 쪽은 순서가 뒤바뀌어 와도 **번호대로 다시 정렬** 해요.

### ② 확인 응답 (ACK)
"1000번까지 잘 받았어요" 라고 답장해요.

### ③ 재전송
일정 시간 안에 확인 응답이 안 오면 **다시 보내요.**

```
보내는 쪽                          받는 쪽
[1~1000]    ─────────────▶        ✅ "ACK 1001 (다음은 1001번 주세요)"
[1001~2000] ─────── 💥 (분실)
[2001~3000] ─────────────▶        "어? 1001 이 안 왔는데... ACK 1001"
   (시간 초과 또는 중복 ACK)
[1001~2000] ─────────────▶ 재전송  ✅ "ACK 3001"
```

### ④ 흐름 제어 · 혼잡 제어
- **흐름 제어**: 받는 쪽이 "나 지금 이만큼만 받을 수 있어(윈도우 크기)" → 보내는 속도 조절
- **혼잡 제어**: 네트워크가 막히면(분실이 늘면) 스스로 천천히 보내기 → 인터넷 전체가 무너지지 않게

---

## 3. 3-way handshake — 연결하기 🤝

```
손님 (Client)                               서버 (Server, LISTEN 중)
     │──── ① SYN  "연결해도 돼요? (내 번호 100)" ────▶│
     │◀─── ② SYN+ACK "좋아요 (내 번호 300, 101 받을게)" ─│
     │──── ③ ACK  "확인! (301 받을게)" ─────────────▶│
     │                  ESTABLISHED (연결됨)             │
     │════════════ 이제 데이터 주고받기 ════════════════│
```
- 세 번 주고받는 이유: **양쪽 모두** "내가 보낸 게 상대에게 가고, 상대가 보낸 게 나에게 오는지" 확인하려고
- 그래서 TCP 연결 하나 만드는 데 **왕복 1번(1 RTT)** 이 들어요. 서울 ↔ 미국이면 130ms!
- → HTTP keep-alive, DB 커넥션 풀이 **연결을 재사용** 하는 이유 (6장, 12장)

## 4. 4-way handshake — 끊기 👋

```
손님 ── FIN "다 보냈어요" ──────────▶ 서버
손님 ◀── ACK "알겠어요" ──────────── 서버   (서버는 아직 보낼 게 남았을 수도)
손님 ◀── FIN "저도 다 보냈어요" ───── 서버
손님 ── ACK "확인" ─────────────────▶ 서버
   (손님은 TIME_WAIT 상태로 잠시 기다렸다가 완전히 정리)
```

---

## 5. 직접 해 보기 — TCP 에코 서버

```java
try (ServerSocket server = new ServerSocket(0)) {          // 포트 0 = 운영체제가 빈 포트를 골라 줌
    int port = server.getLocalPort();
    // 서버 스레드: server.accept() 로 손님 기다리기 → 받은 줄을 "메아리: ..." 로 돌려줌
    try (Socket client = new Socket("127.0.0.1", port)) {  // ← 여기서 3-way handshake!
        PrintWriter out = new PrintWriter(client.getOutputStream(), true, UTF_8);
        BufferedReader in = new BufferedReader(new InputStreamReader(client.getInputStream(), UTF_8));
        out.println("안녕하세요");
        in.readLine();   // "메아리: 안녕하세요"
    }                    // close() → FIN (4-way handshake)
}
```

### 실행 결과
```
🏠 서버: 63229번 포트에서 손님 기다리는 중 (LISTEN)
🏠 서버: 손님 입장 — /127.0.0.1:63230
🙋 손님: 연결됨! 내 쪽 포트 = 63230 (운영체제가 임시로 준 포트), 서버 포트 = 63229
🙋 손님 → 안녕하세요
🙋 손님 ← 메아리: 안녕하세요
🙋 손님 → TCP 는 순서를 지켜요
🙋 손님 ← 메아리: TCP 는 순서를 지켜요
🙋 손님 → bye
🙋 손님 ← 메아리: bye
```
(포트 번호는 실행할 때마다 달라요)

| 자바 클래스 | 역할 | TCP 상태 |
|---|---|---|
| `new ServerSocket(port)` | 가게 문 열기 | LISTEN |
| `server.accept()` | 손님이 올 때까지 기다렸다가 연결 받기 | ESTABLISHED |
| `new Socket(host, port)` | 문 두드리기 (연결) | SYN → ESTABLISHED |
| `getInputStream()` / `getOutputStream()` | 듣기 / 말하기 (바이트) | |
| `close()` | 끊기 | FIN |

> 💡 **스프링의 내장 톰캣도 결국 이 `ServerSocket` 위에서** HTTP 글자를 읽고 써요. 6장에서 HTTP 를 직접 읽어 봐요.

### TCP 는 "줄" 을 몰라요 — 바이트의 흐름(stream)
TCP 는 바이트를 순서대로 흘려보낼 뿐, "어디까지가 메시지 하나" 인지 몰라요. 그래서 **약속** 이 필요해요.
- 이 예제: 줄바꿈(`\n`)까지가 메시지 하나 (`readLine`)
- HTTP: 빈 줄까지가 헤더, 본문은 `Content-Length` 바이트만큼 (6장)

---

## 6. UDP — 엽서 던지기

```java
try (DatagramSocket receiver = new DatagramSocket(0); DatagramSocket sender = new DatagramSocket()) {
    byte[] data = "엽서1".getBytes(UTF_8);
    sender.send(new DatagramPacket(data, data.length, InetAddress.getLoopbackAddress(), receiver.getLocalPort()));
    // 연결 과정 없이 바로!
    DatagramPacket packet = new DatagramPacket(new byte[1024], 1024);
    receiver.setSoTimeout(2000);   // 안 올 수도 있으니 기다릴 시간 제한
    receiver.receive(packet);
}
```
```
📮 보냄: 엽서1 (연결 과정 없이 바로!)
📮 보냄: 엽서2 (연결 과정 없이 바로!)
📮 보냄: 엽서3 (연결 과정 없이 바로!)
📬 받음: 엽서1  ← 보낸 곳 /127.0.0.1:57865
📬 받음: 엽서2  ← 보낸 곳 /127.0.0.1:57865
📬 받음: 엽서3  ← 보낸 곳 /127.0.0.1:57865
```
내 컴퓨터 안이라 다 도착했지만, 인터넷에서는 빠지거나 순서가 바뀔 수 있어요.

### UDP 를 쓰는 이유
- **DNS**: 질문 하나, 답 하나. 연결 맺는 시간이 아까워요 (안 오면 다시 물어보면 됨)
- **영상 통화·게임**: 0.5초 전 화면 조각을 다시 받아 봐야 소용없어요. 빠짐보다 **늦음** 이 더 나빠요
- **HTTP/3 (QUIC)**: UDP 위에 "필요한 신뢰성만" 직접 얹어서 TCP 의 handshake 지연을 줄였어요

---

## ⚠️ 자주 하는 실수

| 증상 | 원인 |
|---|---|
| `readLine()` 에서 영원히 멈춤 | 상대가 줄바꿈 없이 보냈거나 아무것도 안 보냄 → 약속 확인, `setSoTimeout` |
| 한글이 깨짐 | 양쪽 인코딩이 다름 → 둘 다 `UTF_8` |
| 서버를 재시작했더니 `Address already in use` | 이전 연결의 TIME_WAIT, 또는 이전 프로세스가 살아 있음 → 12장 |
| UDP 로 보냈는데 안 옴 | UDP 는 보장 없음. 방화벽이 UDP 를 막는 경우도 많아요 |

---

## ✏️ 연습문제

**1.** 다음에 TCP / UDP 중 무엇이 어울릴까요? ① 은행 송금 API ② 온라인 FPS 게임 위치 ③ 파일 다운로드 ④ DNS 질문 ⑤ 화상 회의

<details>
<summary>정답 보기</summary>

① TCP ② UDP ③ TCP ④ UDP ⑤ UDP. 한 바이트도 틀리면 안 되면 TCP, 늦게 오는 것보다 빠진 게 나으면 UDP.
</details>

**2.** 3-way handshake 의 세 메시지 이름을 순서대로.

<details>
<summary>정답 보기</summary>

SYN → SYN+ACK → ACK
</details>

**3.** HTTP 요청마다 TCP 연결을 새로 맺으면 어떤 손해가 있을까요? 서울↔미국(RTT 130ms)이라면?

<details>
<summary>정답 보기</summary>

요청마다 handshake 왕복이 추가돼요. 최소 130ms 가 더 걸려요 (HTTPS 면 TLS 악수까지 더). 그래서 keep-alive 로 연결을 재사용해요.
</details>

**4.** `NetCh04TcpEcho` 를 고쳐서 서버가 받은 글자를 **거꾸로** 돌려주게 하려면 어디를 바꿀까요?

<details>
<summary>정답 보기</summary>

`serve()` 의 `out.println("메아리: " + line);` 을 `out.println(new StringBuilder(line).reverse());` 로.
</details>

---

## ✅ 정리
- **TCP** = 연결 + 번호표 + 확인 응답 + 재전송 → 빠짐없이 순서대로. HTTP·DB 는 TCP
- **UDP** = 연결 없이 빠르게, 보장 없음. DNS·게임·영상·HTTP/3
- 연결: SYN → SYN+ACK → ACK / 끊기: FIN·ACK 두 번씩
- 자바: `ServerSocket`(LISTEN) · `accept()` · `Socket`(connect) · 스트림. TCP 는 바이트 흐름이라 메시지 경계는 약속으로

---

👈 [03. IP 주소와 포트](03-IP주소와포트.md) · 👉 다음: [05. DNS](05-DNS.md)
