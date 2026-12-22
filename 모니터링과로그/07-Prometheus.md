# 07. Prometheus — 지표를 모으고 물어보기

## 🎯 이 장을 마치면
- Prometheus 의 **pull 방식** 과 `/actuator/prometheus` 형식을 이해해요
- 도커로 Prometheus 를 띄우고 스프링을 수집 대상으로 등록해요
- **PromQL** 기본 — `rate`, `increase`, `sum by`, `histogram_quantile` — 을 써요

💻 파일: `monitoring/docker-compose.yml`, `monitoring/prometheus.yml`

---

## 1. pull 방식

```
Prometheus ──(5초마다 GET /actuator/prometheus)──▶ 스프링
     │  저장 (시계열 DB)
     ├─▶ PromQL 로 질문 (화면, Grafana)
     └─▶ 알림 규칙 검사 (9장)
```
앱이 "보내는(push)" 게 아니라 Prometheus 가 **가져가요(pull).**
| pull 의 장점 | |
|---|---|
| 앱이 죽으면 바로 앎 | 가져가기 실패 → `up == 0` |
| 앱은 그냥 주소 하나만 열면 됨 | 어디로 보낼지 몰라도 돼요 |
| 개발 중에 브라우저로 바로 확인 | `curl /actuator/prometheus` |

### 앱이 보여 주는 형식
`micrometer-registry-prometheus` 를 넣고 `exposure` 에 `prometheus` 를 추가하면:
```bash
curl localhost:8089/actuator/prometheus | grep library_
```
```
# HELP library_loans_total 대출 시도 수
# TYPE library_loans_total counter
library_loans_total{application="library-api",result="success"} 1.0
# HELP library_notification_queue_size 보내지 못하고 쌓인 알림 수
# TYPE library_notification_queue_size gauge
library_notification_queue_size{application="library-api"} 0.0
library_work_seconds_bucket{application="library-api",le="0.001"} 0
library_work_seconds_bucket{application="library-api",le="0.001048576"} 0
...
```
| Micrometer 이름 | Prometheus 이름 |
|---|---|
| `library.loans` (Counter) | `library_loans_total` (점 → 밑줄, Counter 는 `_total`) |
| `library.work` (Timer) | `library_work_seconds_count` / `_sum` / `_max` / `_bucket` (단위가 이름에) |
| `library.notification.queue.size` (Gauge) | `library_notification_queue_size` |

`_bucket{le="0.5"}` = "0.5초 이하로 끝난 요청 수". `publishPercentileHistogram()` 을 켜서 이런 칸이 **69개** 생겼어요 → 이걸로 백분위수를 계산해요 (4절).

---

## 2. 띄우기

```yaml
# monitoring/prometheus.yml
global:
  scrape_interval: 5s          # 연습이라 짧게 (운영은 15s~1m)
  evaluation_interval: 5s
rule_files:
  - /etc/prometheus/alert-rules.yml
scrape_configs:
  - job_name: library-api
    metrics_path: /actuator/prometheus
    static_configs:
      - targets: ["host.docker.internal:8089"]
```
```yaml
# docker-compose.yml 중
  prometheus:
    image: prom/prometheus:v3.5.0
    ports: ["9090:9090"]
    volumes:
      - ./prometheus.yml:/etc/prometheus/prometheus.yml:ro
      - ./alert-rules.yml:/etc/prometheus/alert-rules.yml:ro
    extra_hosts:
      - "host.docker.internal:host-gateway"
```
- 스프링은 **내 컴퓨터** 에서, Prometheus 는 **컨테이너** 안에서 돌아요. 컨테이너 안의 `localhost` 는 컨테이너 자신이라, 내 컴퓨터는 `host.docker.internal` 로 불러요 ([도커 과정 네트워크 장](../도커와쿠버네티스/00-커리큘럼.md)). `extra_hosts` 는 이 이름이 없는 환경(리눅스, colima)에서도 되게 해 줘요.

```bash
docker compose -f monitoring/docker-compose.yml up -d
./gradlew bootRun --args='--spring.profiles.active=monitoring --server.port=8089'
```
http://localhost:9090 → Status → Targets:
```
http://host.docker.internal:8089/actuator/prometheus   up
```
> 💡 쿠버네티스에서는 `static_configs` 대신 **서비스 디스커버리** (`kubernetes_sd_configs`)나 Prometheus Operator 의 `ServiceMonitor` 로 Pod 들을 자동으로 찾아요.

---

## 3. PromQL 기초

Prometheus 화면의 Query 칸에 써요. (아래 숫자는 `./monitoring/load.sh 40 0.3` 을 돌린 뒤 실제 결과)

### 그대로 보기와 고르기
```promql
library_loans_total                              # 모든 시계열
library_loans_total{result="no_stock"}           # 라벨로 고르기
http_server_requests_seconds_count{status=~"5.."}  # 정규식 (5로 시작하는 세 자리)
up{job="library-api"}                            # 1 = 살아 있음, 0 = 가져가기 실패
```

### ⭐ rate — Counter 는 그대로 보지 않아요
Counter 는 계속 커지기만 해서 "1234" 자체는 의미가 없어요. **얼마나 빠르게 늘고 있나** 를 봐요.
```promql
sum by (result) (rate(library_loans_total{job="library-api"}[1m]))
```
```
{result="no_stock"}  0.284      ← 초당 0.28번
{result="success"}   1.254      ← 초당 1.25번
```
- `rate(x[1m])` = 최근 1분 동안 **초당** 평균 증가량
- 서버가 재시작해서 Counter 가 0 으로 돌아가도 rate 는 알아서 보정해요

### increase — 기간 동안 몇 번
```promql
sum by (result) (increase(library_loans_total{job="library-api"}[1m]))
```
```
{result="no_stock"}  17.074
{result="success"}   75.304
```
횟수인데 소수점이 나와요? 수집 간격 사이를 **추정(외삽)** 해서 그래요. 대략적인 값으로 읽어요.

### sum by — 묶어서 더하기
```promql
sum by (uri) (rate(http_server_requests_seconds_count{job="library-api"}[1m]))
```
```
{uri="/monitoring/work"}   3.696
{uri="/monitoring/loans"}  1.557
```
서버가 10대여도 `sum` 으로 전체, `sum by (instance)` 로 서버별.

### 나누기 — 비율
```promql
# 5xx 에러 비율
sum(rate(http_server_requests_seconds_count{job="library-api", status=~"5.."}[1m]))
  / sum(rate(http_server_requests_seconds_count{job="library-api"}[1m]))
# → 0.19  (19%)

# 평균 작업 시간
sum(rate(library_work_seconds_sum[1m])) / sum(rate(library_work_seconds_count[1m]))
# → 0.407 초
```
> 💡 5xx 비율이 30% 가 아니라 19% 인 이유: `load.sh` 가 실패율 30% 인 `/monitoring/work` 말고 항상 성공하는 `/monitoring/loans` 도 같이 불러서 전체 비율이 내려가요. **분모에 무엇이 들어가는지** 늘 확인하세요.

---

## 4. ⭐ 백분위수 — histogram_quantile

```promql
histogram_quantile(0.95, sum by (le) (rate(library_work_seconds_bucket[1m])))
```
| | 결과 |
|---|---|
| 평균 | 0.407 초 |
| p50 (중앙값) | 0.406 초 |
| **p95** | **0.603 초** |
| p99 | 0.622 초 |

**p95 = 0.6초** → "요청 100개 중 95개는 0.6초 안에 끝났다". 나머지 5% 손님이 더 느린 경험을 해요.
작업이 `ms=400` 의 0.5~1.5배(0.2~0.6초)로 흩어지게 만들었으니 p95 가 0.6 근처인 게 맞아요.

| 왜 평균 말고 백분위수? |
|---|
| 1000명 중 990명 0.1초 + 10명 10초 → 평균 0.2초 (괜찮아 보임) 😐 / p99 = 10초 (1% 는 끔찍) 😱 |

- `le` (less than or equal) 라벨은 꼭 `by (le)` 로 남겨야 해요
- 버킷 경계 사이를 추정하는 값이라 약간의 오차가 있어요

---

## 5. 자주 쓰는 함수 모음

| 함수 | 뜻 |
|---|---|
| `rate(c[5m])` | Counter 의 초당 증가율 (그래프·알림의 기본) |
| `irate(c[5m])` | 마지막 두 점으로 계산 (순간 변화, 튀는 값) |
| `increase(c[1h])` | 기간 동안 증가량 |
| `sum / avg / max / min by (라벨)` | 묶기 |
| `topk(5, ...)` | 상위 5개 |
| `histogram_quantile(0.95, ...)` | 백분위수 |
| `avg_over_time(g[10m])` | Gauge 의 기간 평균 |
| `absent(up{job="x"})` | 지표가 아예 없음 (수집 대상이 사라짐) |

---

## ✏️ 연습문제

**1.** "최근 5분 동안 `/monitoring/work` 의 초당 요청 수" 를 PromQL 로 쓰세요.

<details>
<summary>정답 보기</summary>

`sum(rate(http_server_requests_seconds_count{job="library-api", uri="/monitoring/work"}[5m]))`
</details>

**2.** `library_loans_total` 을 그래프로 그렸더니 계속 올라가기만 하는 선이에요. 무엇을 그려야 할까요?

<details>
<summary>정답 보기</summary>

`rate(library_loans_total[1m])` (초당) 이나 `increase(library_loans_total[1m])` (분당 횟수). Counter 는 누적값이라 그 자체보다 **변화량** 을 봐요.
</details>

**3.** HTTP 응답 시간 p99 를 주소(uri)별로 보려면?

<details>
<summary>정답 보기</summary>

`histogram_quantile(0.99, sum by (le, uri) (rate(http_server_requests_seconds_bucket{job="library-api"}[5m])))` — `by` 에 `le` 를 꼭 남기고 `uri` 를 추가해요. (`percentiles-histogram.http.server.requests=true` 설정이 있어야 `_bucket` 이 생겨요)
</details>

---

## ✅ 정리
- Prometheus 는 `/actuator/prometheus` 를 **가져가요(pull)**. 못 가져가면 `up == 0`
- 이름 규칙: 점 → 밑줄, Counter `_total`, Timer `_seconds_count/_sum/_bucket`
- Counter 는 `rate` / `increase` 로, 묶기는 `sum by`, 비율은 나누기
- 느림은 평균 말고 **p95/p99** — `histogram_quantile(0.95, sum by (le) (rate(..._bucket[1m])))`

---

👈 [06. Micrometer 지표](06-Micrometer지표.md) · 👉 다음: [08. Grafana](08-Grafana.md)
