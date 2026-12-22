# 08. Grafana — 한눈에 보는 대시보드

## 🎯 이 장을 마치면
- Grafana 에 Prometheus 를 연결하고 패널을 만들어요
- 대시보드를 **코드(JSON)로 관리** 하고 자동으로 등록해요 (provisioning)
- 서비스 대시보드에 무엇을 넣을지 — **RED · USE 방법** — 을 알아요

💻 파일: `monitoring/grafana/provisioning/`, `monitoring/grafana/dashboards/library-api.json`

---

## 1. 띄우고 들어가기

```bash
docker compose -f monitoring/docker-compose.yml up -d
./gradlew bootRun --args='--spring.profiles.active=monitoring --server.port=8089'
./monitoring/load.sh 90 0.3            # 그래프가 움직이게
```
http://localhost:3000 → 대시보드 → 📁 도서관 → **도서관 API**
(연습용으로 로그인 없이 볼 수 있게 했어요. 편집하려면 admin / admin 으로 로그인)

이 과정을 만들 때 실제로 본 화면:
```
┌ 초당 요청 수 (주소별) ──────────────┐ ┌ 5xx 에러 비율 ─────────────────────┐
│ /monitoring/work  ~8 req/s  ↗       │ │ 20% ~ 26% 사이를 오르내림           │
│ /monitoring/loans ~3.5 req/s        │ │                                     │
└─────────────────────────────────────┘ └─────────────────────────────────────┘
┌ 응답 시간 p50 / p95 / p99 ─────────┐ ┌ 대출 시도 (결과별, 분당) ───────────┐
│ p99 ~620ms, p95 ~600ms, p50 ~320ms  │ │ success ~160, no_stock ~45          │
└─────────────────────────────────────┘ └─────────────────────────────────────┘
┌ 알림 대기열 ───────────────────────┐ ┌ JVM 힙 메모리 (사용 / 최대) ────────┐
```
> 💡 HTTP 전체의 p50 이 `library.work` 의 p50(0.4초)보다 낮은 이유: 빨리 끝나는 `/monitoring/loans` 요청이 섞여서예요. 어떤 요청들을 묶어서 보는지가 숫자를 바꿔요.

---

## 2. 자동 등록 (provisioning) — 클릭 대신 파일

화면에서 클릭으로 만든 대시보드는 컨테이너를 지우면 사라지고, 다른 사람과 공유하기도 어려워요. **파일로 두고 Git 에 넣어요.**
```yaml
# grafana/provisioning/datasources/prometheus.yml — 데이터 소스
apiVersion: 1
datasources:
  - name: Prometheus
    uid: prometheus
    type: prometheus
    url: http://prometheus:9090      # 같은 compose 안이라 서비스 이름으로
    isDefault: true
```
```yaml
# grafana/provisioning/dashboards/dashboards.yml — "이 폴더의 JSON 을 대시보드로"
apiVersion: 1
providers:
  - name: library
    folder: 도서관
    type: file
    options:
      path: /var/lib/grafana/dashboards
```
```json
// grafana/dashboards/library-api.json 의 패널 하나
{ "type": "timeseries", "title": "5xx 에러 비율",
  "fieldConfig": { "defaults": { "unit": "percentunit" } },
  "targets": [{ "expr": "sum(rate(http_server_requests_seconds_count{job=\"library-api\", status=~\"5..\"}[1m])) / sum(rate(http_server_requests_seconds_count{job=\"library-api\"}[1m]))" }] }
```
화면에서 고친 대시보드는 ⚙️ → JSON Model 을 복사해 파일에 붙여 넣으면 돼요. (이걸 더 발전시키면 Terraform, Grafonnet 같은 "대시보드 as 코드")

---

## 3. 패널 만들기 (화면에서)

1. 대시보드 → **Add → Visualization** → 데이터 소스 Prometheus
2. Query 칸에 PromQL ([7장](07-Prometheus.md))
3. **Legend** 에 `{{result}}` → 선 이름이 라벨 값으로
4. 오른쪽 **Standard options → Unit**: 초(s), 퍼센트(0.0-1.0), bytes, req/s
5. **Thresholds** 로 기준선 (예: p95 0.5초 넘으면 빨강)

| 패널 종류 | 언제 |
|---|---|
| Time series | 시간에 따른 변화 (대부분) |
| Stat | 지금 숫자 하나 크게 (현재 에러율) |
| Gauge | 한도 대비 (커넥션 7/10) |
| Table | 상위 N개 목록 (느린 주소 Top 5) |
| Heatmap | 응답 시간 분포 (`_bucket`) |

### 변수 — 하나의 대시보드로 여러 서비스
Settings → Variables 에 `application` 변수 (`label_values(up, application)`) 를 만들고 쿼리에 `{application="$application"}` 을 쓰면, 위쪽 드롭다운으로 서비스를 바꿔 봐요.

---

## 4. 무엇을 그릴까 — RED 와 USE

### 서비스(API)는 RED
| | 뜻 | 이 대시보드 |
|---|---|---|
| **R**ate | 초당 요청 수 | 초당 요청 수 (주소별) |
| **E**rrors | 실패 비율 | 5xx 에러 비율 |
| **D**uration | 응답 시간 (p95/p99) | 응답 시간 p50/p95/p99 |

### 자원(서버·DB·커넥션 풀)은 USE
| | 뜻 | 예 |
|---|---|---|
| **U**tilization | 얼마나 쓰나 | CPU 70%, 커넥션 8/10 |
| **S**aturation | 얼마나 밀려 있나 | `hikaricp_connections_pending`, 대기열 크기 |
| **E**rrors | 자원 오류 | 커넥션 타임아웃 |

+ **비즈니스 지표** (대출 결과별 횟수) — 기술 지표는 멀쩡한데 "대출 성공이 0" 이면 그게 진짜 장애예요.

> 💡 좋은 대시보드는 **위에서 아래로 읽혀요**: 맨 위 "손님이 괜찮나?" (RED) → 아래 "왜?" (자원, JVM, DB). 패널 50개짜리 대시보드는 아무도 안 봐요.

---

## ✏️ 연습문제

**1.** "DB 커넥션이 부족한가?" 를 보는 패널의 PromQL 은?

<details>
<summary>정답 보기</summary>

`hikaricp_connections_pending{job="library-api"}` (기다리는 요청 수 — Saturation) 와 `hikaricp_connections_active / hikaricp_connections_max` (사용률 — Utilization). pending 이 0 보다 크게 계속 유지되면 부족해요.
</details>

**2.** 대시보드를 화면에서만 만들면 생기는 문제와 해결책은?

<details>
<summary>정답 보기</summary>

Grafana 를 다시 만들거나 다른 환경(스테이징)에 옮기면 사라지고, 누가 언제 바꿨는지 기록도 없어요. JSON 을 Git 에 넣고 provisioning 으로 자동 등록해요.
</details>

**3.** 대출 API 대시보드에 RED 패널 세 개를 만든다면 각각의 PromQL 은? ([99 종합 실습](99-종합실습.md)의 `library.borrow` 지표 기준)

<details>
<summary>정답 보기</summary>

- Rate: `sum(rate(library_borrow_seconds_count[1m]))`
- Errors: `sum(rate(library_borrow_seconds_count{result!="success"}[1m])) / sum(rate(library_borrow_seconds_count[1m]))`
- Duration: `histogram_quantile(0.95, sum by (le) (rate(library_borrow_seconds_bucket[1m])))` (Observation 지표에 히스토그램을 켜야 해요: `management.metrics.distribution.percentiles-histogram.library.borrow=true`)
</details>

---

## ✅ 정리
- Grafana = Prometheus 지표를 그래프로. 데이터 소스·대시보드는 **provisioning 파일 + Git**
- 패널: PromQL + Legend `{{라벨}}` + Unit + Threshold
- 서비스는 **RED**, 자원은 **USE**, 그리고 비즈니스 지표. 위에서 아래로 읽히게

---

👈 [07. Prometheus](07-Prometheus.md) · 👉 다음: [09. 알림](09-알림.md)
