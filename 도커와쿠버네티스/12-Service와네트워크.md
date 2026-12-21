# 12. Service 와 네트워크 — Pod 는 바뀌어도 주소는 하나

## 🎯 이 장을 마치면
- Pod IP 대신 **Service** 를 쓰는 이유를 알아요
- **라벨 · 셀렉터** 로 Service 가 Pod 를 찾는 원리를 알아요
- ClusterIP / NodePort / LoadBalancer 의 차이와, **클러스터 안 DNS** 를 써요
- `port-forward` 가 로드밸런싱을 **하지 않는다** 는 걸 직접 확인해요

💻 파일: `k8s/30-app.yaml` 의 Service 부분, `k8s/10-mysql.yaml`

---

## 1. Pod IP 를 쓰면 안 되는 이유

```bash
kubectl -n library get pods -o wide
```
```
NAME                           READY   STATUS    RESTARTS   AGE   IP            NODE
library-api-57dcdd4bcb-9p5vj   1/1     Running   0          17m   10.244.0.24   library-control-plane
library-api-57dcdd4bcb-qhdcf   1/1     Running   0          17m   10.244.0.23   library-control-plane
```
Pod 는 죽으면 **새 IP** 로 다시 태어나요 (11장 자가 치유). 개수도 늘었다 줄었다 해요. IP 를 적어 두면 금방 틀려요.

→ **Service** = 바뀌지 않는 **이름 + 가상 IP**. 뒤에 있는 Pod 들에게 요청을 나눠 줘요 ([네트워크 9장 로드밸런서](../네트워크/09-프록시로드밸런서CDN.md)).

```
            [Service library-api]  10.96.163.115:80   ← 고정
             selector: app=library-api
              │        │         │
        [Pod 10.244.0.24] [Pod 10.244.0.23] [새 Pod ...]   ← 바뀌어도 OK (라벨만 맞으면 자동으로 포함)
```

---

## 2. Service YAML

```yaml
apiVersion: v1
kind: Service
metadata:
  name: library-api          # ← 이 이름이 클러스터 안 주소가 돼요
  namespace: library
spec:
  type: ClusterIP
  selector:
    app: library-api         # ⭐ 이 라벨이 붙은 Pod 들에게 보내요 (Deployment 의 template 라벨)
  ports:
    - port: 80               # Service 가 받는 포트
      targetPort: 8080       # Pod(스프링)의 포트
```
```bash
kubectl -n library get svc
```
```
NAME          TYPE        CLUSTER-IP      EXTERNAL-IP   PORT(S)    AGE
library-api   ClusterIP   10.96.163.115   <none>        80/TCP     31s
mysql         ClusterIP   10.96.44.26     <none>        3306/TCP   37s
```
```bash
kubectl -n library get endpointslices      # 지금 Service 뒤에 붙은 Pod IP 들
```

### 라벨과 셀렉터 🏷️
쿠버네티스는 객체끼리 **이름이 아니라 라벨로** 연결해요.
| 누가 | 무엇을 찾나 | 라벨 |
|---|---|---|
| Deployment → | 자기 Pod | `selector.matchLabels: app=library-api` |
| Service → | 요청 보낼 Pod | `selector: app=library-api` |
| `kubectl get pods -l app=library-api` → | 그 Pod 들 | |

> ⚠️ Service 의 selector 에 오타가 있으면 **에러 없이** 만들어지지만, 붙은 Pod 가 0개라서 요청이 실패해요. `get endpointslices` 가 비어 있으면 라벨부터 확인! (과제 5번이 이걸 검사해요)

---

## 3. Service 종류

| type | 어디서 접근 | 용도 |
|---|---|---|
| **ClusterIP** (기본) | **클러스터 안에서만** | 앱 ↔ DB, 서비스끼리 (이 과정) |
| NodePort | 노드 IP:30000~32767 | 테스트용으로 밖에 열기 |
| LoadBalancer | 클라우드 로드밸런서 공인 IP | EKS 등에서 밖에 열기 (AWS NLB/ALB 자동 생성) |
| (Ingress) | HTTP 경로·도메인으로 | 웹 서비스의 정석 입구 (16장) |

---

## 4. 클러스터 안 DNS — 이름이 곧 주소

클러스터에는 **CoreDNS** 가 있어서 Service 이름을 IP 로 바꿔 줘요.
```
library-api                              ← 같은 네임스페이스에서
library-api.library                      ← 다른 네임스페이스에서 (이름.네임스페이스)
library-api.library.svc.cluster.local    ← 정식 이름 (FQDN)
```
그래서 ConfigMap 의 DB 주소가 이렇게 생겼어요.
```yaml
DB_URL: jdbc:mysql://mysql:3306/library?...      # mysql = Service 이름
```
docker compose 의 `db:3306` (5·6장)과 같은 원리예요.

### 클러스터 안에서 직접 불러 보기
임시 Pod 를 하나 띄워서 안에서 curl 해요.
```bash
kubectl -n library run curl --image=curlimages/curl:8.11.1 --restart=Never --rm -i --quiet -- sh -c \
  'for i in 1 2 3 4 5 6; do curl -s http://library-api/k8s/info; echo; done'
```
```
{"pod":"library-api-57dcdd4bcb-547gl","version":"1.0","startedAt":"11:49:40"}
{"pod":"library-api-57dcdd4bcb-547gl","version":"1.0","startedAt":"11:49:40"}
{"pod":"library-api-57dcdd4bcb-547gl","version":"1.0","startedAt":"11:49:40"}
{"pod":"library-api-57dcdd4bcb-547gl","version":"1.0","startedAt":"11:49:40"}
{"pod":"library-api-57dcdd4bcb-547gl","version":"1.0","startedAt":"11:49:40"}
{"pod":"library-api-57dcdd4bcb-pf89k","version":"1.0","startedAt":"11:49:34"}      ← 다른 Pod!
```
- 요청(연결)마다 Service 가 Pod 를 **무작위로** 골라요 (차례대로가 아니라 확률). 그래서 몰릴 때도 있어요
- 같은 연결을 계속 쓰면(keep-alive) 같은 Pod 로 가요

```bash
# 정식 이름으로도
curl -s http://library-api.library.svc.cluster.local/actuator/health
# {"groups":["liveness","readiness"],"status":"UP"}
```

---

## 5. ⚠️ port-forward 는 로드밸런싱을 안 해요

```bash
kubectl -n library port-forward svc/library-api 8094:80
for i in 1 2 3 4 5 6; do curl -s localhost:8094/k8s/info; echo; done
```
```
{"pod":"library-api-57dcdd4bcb-pf89k","version":"1.0","startedAt":"11:49:34"}
{"pod":"library-api-57dcdd4bcb-pf89k",...}       ← 6번 모두 같은 Pod
...
```
`port-forward svc/...` 는 시작할 때 Service 뒤의 **Pod 하나를 골라 그 Pod 에만** 연결해요. 개발·디버깅용 터널이지 운영 입구가 아니에요. 밖에서 여러 Pod 로 나눠 받으려면 Ingress (16장).

| | port-forward | Service (클러스터 안) | Ingress |
|---|---|---|---|
| 누가 써요 | 개발자 (내 컴퓨터) | Pod 끼리 | 밖의 손님 |
| 로드밸런싱 | ❌ Pod 하나 | ⭕ | ⭕ |
| kubectl 을 끄면 | 끊김 | 계속 | 계속 |

---

## 6. 쿠버네티스 네트워크 규칙 (간단히)

1. 모든 Pod 는 **자기 IP** 를 가져요
2. 모든 Pod 는 NAT 없이 **다른 모든 Pod 와 통신** 할 수 있어요 (기본은 다 열려 있음!)
3. Service 는 가상 IP 로, 노드마다 있는 **kube-proxy** 가 실제 Pod 로 보내 줘요

> 💡 기본이 "다 열림" 이라, 운영에서는 **NetworkPolicy** 로 "mysql 은 library-api 에서만 접속 가능" 처럼 막아요 (17장).

---

## ⚠️ 자주 하는 실수

| 증상 | 원인 |
|---|---|
| Service 로 요청하면 연결 실패 | selector 라벨 오타 → `get endpointslices` 가 비어 있음 |
| `targetPort` 를 80 으로 둠 | 스프링은 8080 → `targetPort: 8080` |
| 다른 네임스페이스 Service 를 이름만으로 | `이름.네임스페이스` 로 |
| port-forward 로 테스트하니 한 Pod 만 | 정상. 로드밸런싱 확인은 클러스터 안에서 |
| 앱이 `localhost:3306` 으로 DB 접속 | Pod 안 localhost = 자기 자신 → `mysql:3306` |

---

## ✏️ 연습문제

**1.** Service 가 Pod 를 찾는 기준은? Pod 가 새로 생기면 Service 설정을 바꿔야 하나요?

<details>
<summary>정답 보기</summary>

**라벨 셀렉터** 예요. 라벨이 맞는 Pod 는 새로 생겨도 자동으로 포함돼서 Service 를 바꿀 필요가 없어요.
</details>

**2.** `monitoring` 네임스페이스의 Pod 에서 `library` 네임스페이스의 `library-api` Service 를 부를 주소는?

<details>
<summary>정답 보기</summary>

`http://library-api.library` (또는 `library-api.library.svc.cluster.local`), 포트 80 이라 생략 가능.
</details>

**3.** `port: 80`, `targetPort: 8080` 의 차이는?

<details>
<summary>정답 보기</summary>

`port` 는 Service 가 받는 포트(손님이 부르는 포트), `targetPort` 는 요청을 전달할 Pod 컨테이너의 포트예요. 손님은 80 으로 부르고, 스프링은 8080 에서 받아요.
</details>

**4.** port-forward 로 6번 불렀더니 같은 Pod 만 대답해요. Service 가 고장 난 걸까요?

<details>
<summary>정답 보기</summary>

아니요. port-forward 는 시작할 때 Pod 하나를 골라 그 Pod 에만 연결해요. 클러스터 안에서 curl 해 보면 여러 Pod 가 대답해요.
</details>

---

## ✅ 정리
- Pod IP 는 바뀜 → **Service** = 고정 이름 + 가상 IP + 로드밸런서
- 연결은 **라벨 셀렉터**. endpointslices 로 실제로 붙은 Pod 확인
- ClusterIP(안) / NodePort / LoadBalancer / Ingress(16장)
- DNS: `이름`, `이름.네임스페이스`, `이름.네임스페이스.svc.cluster.local`
- port-forward = 개발용 터널, Pod 하나에만

---

👈 [11. Pod 와 Deployment](11-Pod와Deployment.md) · 👉 다음: [13. ConfigMap 과 Secret](13-ConfigMap과Secret.md)
