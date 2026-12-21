# 16. Ingress 와 오토스케일링 — 밖에서 들어오는 문, 바쁘면 늘리기

## 🎯 이 장을 마치면
- **Ingress** 로 클러스터 밖의 HTTP 요청을 Service 로 보내요 (`localhost:8088`)
- ingress-nginx 의 **은퇴(2026년 3월)** 와 그 후계자 **Gateway API** 를 알아요
- **metrics-server** 를 설치하고 `kubectl top` 으로 사용량을 봐요
- **HPA** 로 부하를 줬을 때 Pod 가 3개 → 5개로 늘어나는 걸 직접 봐요

💻 파일: `k8s/40-ingress.yaml`, `k8s/50-hpa.yaml`, `k8s/kind-config.yaml`

---

## 1. Ingress — HTTP 안내 데스크 🛎️

12장의 Service(ClusterIP)는 클러스터 **안** 에서만 보여요. 밖의 손님을 받으려면:
```
브라우저 ─▶ localhost:8088 ─(kind 포트 연결)─▶ 노드:80 ─▶ [Ingress 컨트롤러 (nginx)]
                                                            │ 규칙: /  → library-api:80
                                                            ▼
                                                   [Service library-api] ─▶ Pod 들
```
| 단어 | 설명 |
|---|---|
| **Ingress (리소스)** | "이 주소·경로는 이 Service 로" 라는 **규칙** (YAML) |
| **Ingress 컨트롤러** | 규칙을 읽고 실제로 요청을 나눠 주는 **프로그램** (nginx, Traefik, AWS ALB...) — 따로 설치해야 해요 |

[네트워크 9장](../네트워크/09-프록시로드밸런서CDN.md)의 **L7 리버스 프록시** 가 클러스터 안에 들어온 거예요. 도메인·경로로 나누고, HTTPS 인증서도 여기서 처리해요.

### ① 컨트롤러 설치 (kind 용 ingress-nginx)
```bash
kubectl apply -f https://kind.sigs.k8s.io/examples/ingress/deploy-ingress-nginx.yaml
kubectl -n ingress-nginx rollout status deployment/ingress-nginx-controller --timeout=300s
# deployment "ingress-nginx-controller" successfully rolled out
```
(10장의 `kind-config.yaml` 에서 노드에 `ingress-ready=true` 표시와 8088→80 포트 연결을 해 둔 이유예요)

### ② 규칙 적용
`k8s/40-ingress.yaml`
```yaml
apiVersion: networking.k8s.io/v1
kind: Ingress
metadata:
  name: library
  namespace: library
spec:
  ingressClassName: nginx            # 어느 컨트롤러가 맡을지
  rules:
    - http:                          # host 를 안 적으면 모든 도메인
        paths:
          - path: /
            pathType: Prefix         # / 로 시작하는 모든 경로
            backend:
              service:
                name: library-api
                port:
                  number: 80
```
```bash
kubectl apply -f k8s/40-ingress.yaml
kubectl -n library get ingress
```
```
NAME      CLASS   HOSTS   ADDRESS   PORTS   AGE
library   nginx   *                 80      5s
```
```bash
curl localhost:8088/k8s/info
# {"pod":"library-api-57dcdd4bcb-9p5vj","version":"1.0","startedAt":"11:50:54"}
curl -i localhost:8088/nothing-here | head -1
# HTTP/1.1 404                      ← 스프링이 준 404 (Ingress 를 지나 앱까지 갔어요)
```
port-forward 없이 **내 컴퓨터에서 바로**, 그리고 여러 Pod 로 나눠서 받아요.

### 도메인·경로로 나누기
```yaml
  rules:
    - host: api.library.com            # 이 도메인은
      http:
        paths:
          - path: /
            pathType: Prefix
            backend: { service: { name: library-api, port: { number: 80 } } }
    - host: admin.library.com          # 이 도메인은 다른 Service 로
      http: ...
  tls:                                 # HTTPS (인증서는 Secret 으로, 보통 cert-manager 가 자동 발급)
    - hosts: [api.library.com]
      secretName: library-tls
```
99장에서 `staging.localhost` 로 들어온 요청만 스테이징 환경으로 보내 봐요.

---

## 2. ⚠️ ingress-nginx 은퇴와 Gateway API

쿠버네티스 SIG Network 는 2025년 11월에 **ingress-nginx 프로젝트의 은퇴** 를 발표했어요. **2026년 3월** 까지만 최소한의 유지보수를 했고, 그 뒤로는 **새 버전·버그 수정·보안 패치가 없어요.** 이미 설치된 것은 계속 동작하고 설치 파일도 남아 있어서, 이 과정처럼 **내 컴퓨터 연습용** 으로는 여전히 쓸 수 있어요.

| | Ingress (+ ingress-nginx) | **Gateway API** |
|---|---|---|
| 상태 | Ingress API 자체는 그대로지만, 가장 많이 쓰던 컨트롤러가 은퇴 | 쿠버네티스가 권장하는 **다음 세대** |
| 구조 | Ingress 하나에 다 | `GatewayClass` → `Gateway`(입구) → `HTTPRoute`(경로 규칙) 로 역할 분리 |
| 기능 | 고급 기능은 컨트롤러별 annotation | 헤더 기반 라우팅, 가중치(카나리 배포) 등이 표준에 |
| 운영 추천 | 새로 시작한다면 ❌ | ⭕ (Envoy Gateway, NGINX Gateway Fabric, Istio, 클라우드 컨트롤러 등) |

같은 규칙을 Gateway API 로 쓰면 이런 모양이에요 (개념용 — 이 과정에서는 Gateway 컨트롤러를 설치해 실행해 보지 않았어요):
```yaml
apiVersion: gateway.networking.k8s.io/v1
kind: HTTPRoute
metadata:
  name: library
  namespace: library
spec:
  parentRefs:
    - name: main-gateway             # 운영팀이 만든 Gateway(입구)에 붙기
  rules:
    - matches:
        - path: { type: PathPrefix, value: / }
      backendRefs:
        - name: library-api
          port: 80
```
> 💡 개념(밖의 HTTP → 규칙 → Service → Pod)은 똑같아요. Ingress 로 원리를 익히고, 실무 프로젝트에선 팀이 쓰는 Gateway / 클라우드 컨트롤러(AWS Load Balancer Controller 등)를 따르세요.

---

## 3. metrics-server — 사용량 재기

```bash
kubectl apply -f https://github.com/kubernetes-sigs/metrics-server/releases/latest/download/components.yaml
# kind 는 노드 인증서가 자체 서명이라 이 옵션이 필요해요 (연습용 — 운영에선 쓰지 않기)
kubectl -n kube-system patch deployment metrics-server --type=json \
  -p='[{"op":"add","path":"/spec/template/spec/containers/0/args/-","value":"--kubelet-insecure-tls"}]'
kubectl -n kube-system rollout status deploy/metrics-server
```
1분쯤 기다렸다가:
```bash
kubectl top nodes
kubectl -n library top pods
```
```
NAME                    CPU(cores)   CPU(%)   MEMORY(bytes)   MEMORY(%)
library-control-plane   208m         5%       2753Mi          46%

NAME                           CPU(cores)   MEMORY(bytes)
library-api-57dcdd4bcb-9p5vj   10m          374Mi
library-api-57dcdd4bcb-qhdcf   12m          384Mi
library-api-57dcdd4bcb-wbqpq   15m          375Mi
mysql-0                        11m          439Mi
```

---

## 4. HPA — 바쁘면 늘리고, 한가하면 줄이고 📈📉

`k8s/50-hpa.yaml`
```yaml
apiVersion: autoscaling/v2
kind: HorizontalPodAutoscaler
metadata:
  name: library-api
  namespace: library
spec:
  scaleTargetRef:                    # 무엇을 늘리고 줄일지
    apiVersion: apps/v1
    kind: Deployment
    name: library-api
  minReplicas: 2
  maxReplicas: 5
  metrics:
    - type: Resource
      resource:
        name: cpu
        target:
          type: Utilization
          averageUtilization: 70     # Pod 평균 CPU 가 requests(250m)의 70% 를 넘으면 늘리기
```
```bash
kubectl apply -f k8s/50-hpa.yaml
kubectl -n library get hpa
```
```
NAME          REFERENCE                TARGETS       MINPODS   MAXPODS   REPLICAS   AGE
library-api   Deployment/library-api   cpu: 3%/70%   2         5         3          20s
```

### 💥 직접 부하 주기
클러스터 안에서 8개의 반복문으로 계속 요청을 보내요.
```bash
kubectl -n library run load --image=curlimages/curl:8.11.1 --restart=Never -- sh -c \
  'for j in 1 2 3 4 5 6 7 8; do (while true; do curl -s -o /dev/null http://library-api/lesson8/books; done) & done; wait'
kubectl -n library get hpa -w        # 20초마다 지켜보기 (Ctrl+C)
```
실제로 본 결과 (20초 간격):
```
library-api   Deployment/library-api   cpu: 164%/70%   2   5   3   46s     ← 기준(70%)의 두 배 넘음!
library-api   Deployment/library-api   cpu: 85%/70%    2   5   5   66s     ← 3 → 5개로 늘림 (max)
library-api   Deployment/library-api   cpu: 85%/70%    2   5   5   86s
library-api   Deployment/library-api   cpu: 74%/70%    2   5   5   106s
library-api   Deployment/library-api   cpu: 62%/70%    2   5   5   2m27s   ← 5개가 나눠 받으니 내려감
```
```bash
kubectl -n library delete pod load --now      # 부하 멈추기
```
부하를 멈추고 기다리면 **약 5분 뒤** 2개로 줄어요. 금방 줄였다가 다시 몰리면 늘리는 걸 반복(출렁임)하지 않게, 줄일 때는 일부러 천천히 해요 (`behavior.scaleDown.stabilizationWindowSeconds`, 기본 300초).

### 계산 방법
```
원하는 Pod 수 = ⌈ 지금 Pod 수 × (지금 사용률 ÷ 목표 사용률) ⌉
             = ⌈ 3 × (164 ÷ 70) ⌉ = ⌈ 7.03 ⌉ = 8  → maxReplicas 5 에서 멈춤
```

> ⚠️ HPA 를 쓰면 Deployment 의 `replicas` 는 HPA 가 관리해요. `kubectl apply -f 30-app.yaml` 을 다시 하면 YAML 의 `replicas: 2` 로 잠깐 되돌아갈 수 있어요. HPA 를 쓰는 Deployment 는 YAML 에서 `replicas` 를 빼는 경우도 많아요.

### 노드도 모자라면?
HPA 는 **Pod** 를 늘려요. Pod 를 둘 노드 자리가 없으면 `Pending` 이 돼요 → **Cluster Autoscaler / Karpenter**(EKS)가 노드(EC2)를 늘려 줘요.

---

## ⚠️ 자주 하는 실수

| 증상 | 원인 |
|---|---|
| 설치 직후 `kubectl wait ... pod` 가 `no matching resources found` | Pod 가 아직 안 만들어짐 → `rollout status` 로 기다리기 |
| `curl localhost:8088` 연결 거부 | Ingress 컨트롤러 미설치 / kind-config 의 포트 연결 없이 클러스터를 만듦 |
| Ingress 404 (nginx 화면) | 규칙의 Service 이름·포트 오타, `ingressClassName` 없음 |
| HPA TARGETS 가 `<unknown>` | metrics-server 없음, 또는 컨테이너에 **requests.cpu 가 없음** |
| `kubectl top` → `Metrics API not available` | metrics-server 가 아직 준비 중(1분 대기) / kind 에서 `--kubelet-insecure-tls` 빠짐 |
| 부하를 멈췄는데 안 줄어요 | 정상. 5분 안정화 시간 |

---

## ✏️ 연습문제

**1.** Ingress 리소스와 Ingress 컨트롤러의 차이는?

<details>
<summary>정답 보기</summary>

리소스 = "이 주소는 이 Service 로" 라는 **규칙(YAML)**, 컨트롤러 = 그 규칙을 읽고 실제로 요청을 나눠 주는 **프로그램**(nginx 등). 컨트롤러가 없으면 규칙은 아무 일도 안 해요.
</details>

**2.** requests.cpu 250m 인 Pod 3개가 평균 CPU 210m 를 쓰고 있어요. 목표가 70% 면 HPA 는 몇 개로 늘릴까요? (max 5)

<details>
<summary>정답 보기</summary>

사용률 = 210 ÷ 250 = 84%. ⌈3 × 84/70⌉ = ⌈3.6⌉ = **4개**.
</details>

**3.** HPA 의 TARGETS 가 계속 `<unknown>/70%` 예요. 확인할 두 가지는?

<details>
<summary>정답 보기</summary>

① metrics-server 가 설치·준비됐는지 (`kubectl top pods` 가 되는지) ② Deployment 의 컨테이너에 `resources.requests.cpu` 가 있는지 (사용률 계산의 분모).
</details>

**4.** 새 프로젝트에서 Ingress 컨트롤러로 ingress-nginx 를 고르는 게 좋을까요?

<details>
<summary>정답 보기</summary>

권하지 않아요. 2026년 3월에 은퇴해서 보안 패치가 없어요. Gateway API 구현체(Envoy Gateway, NGINX Gateway Fabric 등)나 클라우드 컨트롤러를 써요. 연습용으로 원리를 배우는 건 괜찮아요.
</details>

---

## ✅ 정리
- **Ingress** = 밖의 HTTP → 규칙 → Service. 컨트롤러를 따로 설치. kind 는 `localhost:8088`
- ingress-nginx 는 **2026년 3월 은퇴** → 새 프로젝트는 **Gateway API**
- metrics-server → `kubectl top`. **HPA** 는 CPU 사용률(÷requests)로 Pod 수 조절, 줄일 땐 5분 안정화
- 노드가 모자라면 Cluster Autoscaler / Karpenter

---

👈 [15. 스토리지와 DB](15-스토리지와DB.md) · 👉 다음: [17. 운영과 다음 단계](17-운영과다음단계.md)
