# 10. kind 로 클러스터 만들기 — kubectl 기본기

## 🎯 이 장을 마치면
- kind 로 내 컴퓨터에 쿠버네티스 클러스터를 만들고 지워요
- `kubectl get / describe / logs / exec / apply / delete` 를 써요
- YAML 의 4가지 공통 칸(`apiVersion`, `kind`, `metadata`, `spec`)을 읽어요

💻 파일: `k8s/kind-config.yaml`

---

## 1. 클러스터 만들기

```bash
kind create cluster --name library --config k8s/kind-config.yaml
```
```
Set kubectl context to "kind-library"
You can now use your cluster with:

kubectl cluster-info --context kind-library
```
`k8s/kind-config.yaml`
```yaml
kind: Cluster
apiVersion: kind.x-k8s.io/v1alpha4
nodes:
  - role: control-plane
    kubeadmConfigPatches:          # 16장 Ingress 용 표시
      - |
        kind: InitConfiguration
        nodeRegistration:
          kubeletExtraArgs:
            node-labels: "ingress-ready=true"
    extraPortMappings:             # 내 컴퓨터 8088 → 노드 80 (Ingress 입구)
      - containerPort: 80
        hostPort: 8088
        protocol: TCP
```

### kind 는 어떻게 동작해요?
```bash
docker ps --format "table {{.Names}}\t{{.Image}}\t{{.Ports}}"
```
```
NAMES                   IMAGE                  PORTS
library-control-plane   kindest/node:v1.37.0   0.0.0.0:8088->80/tcp, 127.0.0.1:57776->6443/tcp
```
**도커 컨테이너 하나가 쿠버네티스 노드(서버) 한 대** 예요. 그 안에서 진짜 쿠버네티스가 돌아요 (Kubernetes IN Docker). 6443 은 API 서버 포트.

| 도구 | 특징 |
|---|---|
| **kind** | 도커 컨테이너로 노드. 가볍고 빠름. CI 에서도 많이 씀 (이 과정) |
| minikube | VM 또는 도커로. 부가 기능(대시보드 등)이 많음 |
| Docker Desktop 내장 | 설정에서 체크 하나 |
| k3d / k3s | 가벼운 쿠버네티스 배포판 |

### 확인
```bash
kubectl get nodes
kubectl cluster-info
```
```
NAME                    STATUS   ROLES           AGE   VERSION
library-control-plane   Ready    control-plane   22m   v1.37.0

Kubernetes control plane is running at https://127.0.0.1:57776
CoreDNS is running at https://127.0.0.1:57776/api/v1/namespaces/kube-system/services/kube-dns:dns/proxy
```
막 만든 직후엔 `NotReady` 일 수 있어요. 몇 초 뒤 `Ready`.

```bash
kubectl get pods -A        # -A = 모든 네임스페이스
```
```
NAMESPACE     NAME                                            READY   STATUS    RESTARTS   AGE
kube-system   etcd-library-control-plane                      1/1     Running   0          2s
kube-system   kube-apiserver-library-control-plane            1/1     Running   0          1s
kube-system   kube-controller-manager-library-control-plane   1/1     Running   0          1s
kube-system   kube-scheduler-library-control-plane            0/1     Running   0          1s
```
9장에서 본 컨트롤 플레인 부품들도 결국 **Pod** 로 돌아가요!

### 지우기
```bash
kind delete cluster --name library     # 안의 모든 것(데이터 포함)이 사라져요
```

---

## 2. kubectl 과 context — 어느 클러스터에 명령해요?

kubectl 은 `~/.kube/config` 에 적힌 **context(어느 클러스터 + 어느 사용자)** 로 명령을 보내요.
```bash
kubectl config get-contexts             # 목록 (* 가 지금 것)
kubectl config use-context kind-library # 바꾸기
```
> ⚠️ 회사에서 운영 클러스터와 연습 클러스터를 같이 쓸 때 **엉뚱한 클러스터에 delete** 하는 사고가 실제로 나요. 명령 전에 context 확인하는 습관!

---

## 3. YAML 의 공통 4칸

```yaml
apiVersion: apps/v1          # ① 이 객체의 API 버전 (종류마다 정해져 있어요)
kind: Deployment             # ② 무엇을 만들지
metadata:                    # ③ 이름표: 이름, 네임스페이스, 라벨
  name: library-api
  namespace: library
  labels:
    app: library-api
spec:                        # ④ 원하는 상태 (종류마다 내용이 달라요)
  replicas: 2
  ...
status:                      # (쿠버네티스가 채우는 "지금 상태" — 우리가 쓰지 않아요)
```
```bash
kubectl explain deployment.spec.replicas    # 칸 설명서 (영어)
kubectl api-resources                       # 종류 목록과 줄임말
```
| 종류 | 줄임말 | apiVersion |
|---|---|---|
| pods | po | v1 |
| services | svc | v1 |
| configmaps | cm | v1 |
| secrets | | v1 |
| persistentvolumeclaims | pvc | v1 |
| deployments | deploy | apps/v1 |
| statefulsets | sts | apps/v1 |
| horizontalpodautoscalers | hpa | autoscaling/v2 |
| ingresses | ing | networking.k8s.io/v1 |

---

## 4. kubectl 기본 명령

| 하고 싶은 것 | 명령 |
|---|---|
| YAML 적용 (만들기·바꾸기) | `kubectl apply -f 파일또는폴더` |
| 목록 | `kubectl get pods` / `get deploy,svc` / `get all` |
| 자세히 + 이벤트 | `kubectl describe pod 이름` |
| 로그 | `kubectl logs 이름 [-f] [--previous] [-c 컨테이너]` |
| 안으로 | `kubectl exec -it 이름 -- sh` |
| 지우기 | `kubectl delete -f 파일` / `delete pod 이름` |
| 내 컴퓨터로 포트 연결 | `kubectl port-forward svc/이름 8094:80` |
| 네임스페이스 지정 | `-n library` (매번 쓰기 귀찮으면 아래) |
| YAML 로 보기 | `kubectl get deploy 이름 -o yaml` |
| 더 많은 칸 | `-o wide` |
| 계속 지켜보기 | `-w` (watch) |

```bash
kubectl config set-context --current --namespace=library   # 기본 네임스페이스를 library 로
alias k=kubectl                                            # 실무자들은 k 로 줄여 써요
```

### apply vs create
| | `kubectl create -f` | `kubectl apply -f` |
|---|---|---|
| 처음 | 만들기 | 만들기 |
| 이미 있으면 | 에러 | **바뀐 부분만 반영** |
| 성격 | 명령형 | **선언형** (이 과정은 apply) |

---

## ⚠️ 자주 하는 실수

| 증상 | 원인 |
|---|---|
| `The connection to the server localhost:8080 was refused` | 클러스터가 없거나 context 가 비어 있음 → `kind get clusters`, `use-context` |
| `Cannot connect to the Docker daemon` (kind 만들 때) | `colima start` |
| `No resources found in default namespace` | 다른 네임스페이스에 있음 → `-n library` 또는 `-A` |
| `error: error parsing ... yaml` | 들여쓰기(스페이스 2칸), 탭 금지, `-` 목록 위치 |
| 노드가 계속 `NotReady` | 막 만든 직후면 기다리기. 오래가면 colima 메모리 부족 |

---

## ✏️ 연습문제

**1.** 모든 네임스페이스의 Pod 를 보는 명령과, `library` 네임스페이스의 Deployment 와 Service 만 보는 명령은?

<details>
<summary>정답 보기</summary>

`kubectl get pods -A` / `kubectl -n library get deploy,svc`
</details>

**2.** kind 의 "노드" 는 실제로 무엇일까요? 확인하는 명령은?

<details>
<summary>정답 보기</summary>

도커 컨테이너예요 (`kindest/node` 이미지). `docker ps` 로 `library-control-plane` 을 볼 수 있어요.
</details>

**3.** 같은 YAML 을 두 번 `kubectl create -f` 하면? `apply` 는?

<details>
<summary>정답 보기</summary>

create 두 번째는 `AlreadyExists` 에러, apply 는 바뀐 게 없으면 `unchanged` 라고 하고 끝나요.
</details>

---

## ✅ 정리
- `kind create cluster --name library --config k8s/kind-config.yaml` / `kind delete cluster --name library`
- kind 노드 = 도커 컨테이너. 컨트롤 플레인 부품도 Pod
- YAML 공통: `apiVersion` · `kind` · `metadata` · `spec`
- kubectl: `apply` `get` `describe` `logs` `exec` `delete` `port-forward`, `-n`, `-o yaml/wide`, `-w`
- 명령 전에 **context 확인**

---

👈 [09. 쿠버네티스란?](09-쿠버네티스란.md) · 👉 다음: [11. Pod 와 Deployment](11-Pod와Deployment.md)
