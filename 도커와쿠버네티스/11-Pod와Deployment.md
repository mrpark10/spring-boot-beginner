# 11. ⭐ Pod 와 Deployment — 죽으면 살리고, 늘리고, 바꿔 끼우기

## 🎯 이 장을 마치면
- **Pod** 가 무엇이고, 왜 Pod 를 직접 만들지 않는지 알아요
- **Deployment** 로 우리 스프링 앱을 2개 띄워요
- **자가 치유 · 확장 · 롤링 업데이트 · 되돌리기** 를 직접 해 봐요
- Deployment → ReplicaSet → Pod 의 관계를 알아요

💻 파일: `k8s/30-app.yaml`, `src/main/java/com/example/demo/kubernetes/PodInfoController.java`

---

## 1. Pod — 쿠버네티스의 최소 단위

**Pod** = 컨테이너를 감싼 상자. 보통 **컨테이너 1개 = Pod 1개** 예요.
- Pod 마다 **IP 가 하나** 있어요 (안의 컨테이너들은 localhost 로 서로 통함)
- 같은 Pod 의 컨테이너는 **항상 같은 노드** 에서 같이 살고 같이 죽어요
- 그래서 "앱 + 그 앱만 돕는 작은 컨테이너(사이드카)" 처럼 꼭 붙어 다녀야 할 때만 여러 개를 넣어요

### Pod 를 직접 만들어 보면
```bash
kubectl -n library run hello --image=nginx:1.27-alpine
kubectl -n library get pod hello -o wide
```
```
NAME    READY   STATUS    RESTARTS   AGE   IP            NODE
hello   1/1     Running   0          6s    10.244.0.42   library-control-plane
```
```bash
kubectl -n library delete pod hello
kubectl -n library get pods -l app=hello
# No resources found in library namespace.      ← 지우면 끝. 아무도 다시 안 만들어요
```
Pod 는 **일회용** 이에요. 노드가 죽거나 지워지면 그대로 사라져요. 그래서 실무에서는 Pod 를 직접 만들지 않고 **Deployment** 에게 맡겨요.

---

## 2. Deployment — "이 Pod 를 항상 N개"

```
Deployment (원하는 상태: library-api 2개, 이미지 1.0)
   └─ ReplicaSet (Pod 개수를 지키는 담당)
        ├─ Pod library-api-57dcdd4bcb-9p5vj
        └─ Pod library-api-57dcdd4bcb-qhdcf
             └┬────────────┘ └┬─┘
          ReplicaSet 이름     Pod 고유 꼬리표
```

`k8s/30-app.yaml` 의 Deployment 부분
```yaml
apiVersion: apps/v1
kind: Deployment
metadata:
  name: library-api
  namespace: library
spec:
  replicas: 2                          # 항상 2개
  selector:
    matchLabels:
      app: library-api                 # ⭐ 이 라벨이 붙은 Pod 가 "내 Pod"
  strategy:
    type: RollingUpdate
    rollingUpdate:
      maxUnavailable: 0                # 바꾸는 동안 줄어드는 Pod 0개 (무중단)
      maxSurge: 1                      # 잠깐 1개까지 더 띄워도 됨
  template:                            # ↓ Pod 를 찍어 낼 틀
    metadata:
      labels:
        app: library-api               # ⭐ 위의 selector 와 똑같아야 해요!
    spec:
      containers:
        - name: app
          image: library-api:1.0
          imagePullPolicy: IfNotPresent
          ports:
            - containerPort: 8080
          # envFrom, 프로브, resources → 13·14장
```
> ⚠️ `selector.matchLabels` 와 `template.metadata.labels` 가 다르면 `selector does not match template labels` 에러로 만들어지지도 않아요. (과제 4번이 이걸 검사해요)

---

## 3. 우리 앱 올리기

### ① 이미지를 kind 노드에 넣기
kind 노드는 별도의 컨테이너라서 **내 컴퓨터의 도커 이미지를 바로 못 봐요.**
```bash
docker build -t library-api:1.0 .
kind load docker-image library-api:1.0 --name library
```
```
Image: "library-api:1.0" with ID "sha256:47679e48..." not yet present on node "library-control-plane", loading...
```
(실무에서는 레지스트리(7장)에 올리고 `image: ghcr.io/...:1.0` 으로 적으면 노드가 직접 받아요)

### ② 준비물 → 앱
앱은 MySQL 과 설정·비밀이 있어야 켜져요. 지금은 순서만 따라 하고, 자세한 건 13·15장에서 봐요.
```bash
kubectl apply -f k8s/00-namespace.yaml            # 방 만들기
./k8s/create-secrets.sh                           # 비밀번호 (13장)
kubectl apply -f k8s/10-mysql.yaml -f k8s/20-app-config.yaml   # MySQL (15장), 설정 (13장)
kubectl apply -f k8s/30-app.yaml                  # ⭐ 앱
kubectl -n library rollout status deploy/library-api
```
```
Waiting for deployment "library-api" rollout to finish: 0 of 2 updated replicas are available...
Waiting for deployment "library-api" rollout to finish: 1 of 2 updated replicas are available...
deployment "library-api" successfully rolled out
```
```bash
kubectl -n library get pods
```
```
NAME                          READY   STATUS    RESTARTS   AGE
library-api-fcf499fcf-fb5j7   1/1     Running   0          25s
library-api-fcf499fcf-glr8s   1/1     Running   0          25s
mysql-0                       1/1     Running   0          25s
```
처음 몇 초는 `Init:0/1` (MySQL 기다리는 중 — 15장) → `Running` 으로 바뀌어요.

### Pod 상태(STATUS) 읽기
| 상태 | 뜻 |
|---|---|
| `Pending` | 아직 노드 배정 전 (자리 부족 등) |
| `ContainerCreating` | 이미지 받는 중 / 컨테이너 만드는 중 |
| `Init:0/1` | initContainer 실행 중 |
| `Running` + `READY 1/1` | 정상 |
| `Running` + `READY 0/1` | 켜졌지만 아직 손님 받을 준비 안 됨 (readiness — 14장) |
| `CrashLoopBackOff` | 켜졌다 죽기를 반복 → 로그 확인 (17장) |
| `ImagePullBackOff` | 이미지를 못 받음 (이름·태그 오타, kind load 안 함) |

---

## 4. 누가 대답했나 — /k8s/info

이 과정을 위해 앱에 작은 API 를 넣어 뒀어요.
```java
@GetMapping("/k8s/info")
public PodInfo info() throws UnknownHostException {
    return new PodInfo(InetAddress.getLocalHost().getHostName(), version, STARTED_AT);
}   // hostname = Pod 이름, version = APP_VERSION 환경변수 (기본 1.0)
```
```bash
kubectl -n library port-forward svc/library-api 8094:80     # 다른 터미널에서 켜 두기
curl localhost:8094/k8s/info
# {"pod":"library-api-57dcdd4bcb-pf89k","version":"1.0","startedAt":"11:49:34"}
```
(여러 번 불러도 같은 Pod 만 나오는 이유는 12장에서!)

---

## 5. 🩹 자가 치유 — Pod 를 지워 보세요

```bash
kubectl -n library delete pod library-api-57dcdd4bcb-547gl
kubectl -n library get pods -l app=library-api
```
```
NAME                           READY   STATUS    RESTARTS   AGE
library-api-57dcdd4bcb-6pphp   0/1     Running   0          3s      ← 3초 만에 새 Pod!
library-api-57dcdd4bcb-pf89k   1/1     Running   0          44s
```
원하는 상태(2개) ≠ 지금(1개) → ReplicaSet 이 바로 하나 더 만들었어요 (9장 컨트롤 루프). 컨테이너가 스스로 죽어도(프로세스 종료) kubelet 이 **재시작** 해요 (RESTARTS 숫자가 올라가요).

---

## 6. 📈 확장 — 숫자만 바꾸기

```bash
kubectl -n library scale deploy/library-api --replicas=3
kubectl -n library get deploy library-api
```
```
NAME          READY   UP-TO-DATE   AVAILABLE   AGE
library-api   3/3     3            3           2m12s
```
> 💡 `scale` 은 빠르지만 YAML 파일과 달라져요. **진짜로 바꾸려면 YAML 의 `replicas` 를 고치고 `apply`** 하는 게 선언형다운 방법이에요. 자동으로 늘리고 줄이는 건 16장 HPA.

---

## 7. 🔄 롤링 업데이트 — 하나씩 바꿔 끼우기

새 버전을 배포해 봐요. 이미지를 새로 만드는 대신 버전 표시 환경변수만 바꿔도 Pod 틀(template)이 바뀌어서 배포가 일어나요.
```bash
kubectl -n library set env deploy/library-api APP_VERSION=2.0
kubectl -n library rollout status deploy/library-api
```
```
Waiting for deployment "library-api" rollout to finish: 1 old replicas are pending termination...
deployment "library-api" successfully rolled out
```
```
[시작]  v1 v1 v1
[1단계] v1 v1 v1 v2(준비 중)     ← maxSurge 1: 하나 더 띄우고
[2단계] v1 v1 v2                ← v2 가 readiness 통과하면 v1 하나 끄기 (maxUnavailable 0)
[...]   v2 v2 v2                ← 손님은 계속 응답받아요 (무중단)
```
실제 이미지 버전을 올릴 때는:
```bash
kubectl -n library set image deploy/library-api app=library-api:1.1   # 또는 YAML 의 image 를 고치고 apply
```

### 기록과 ReplicaSet
```bash
kubectl -n library rollout history deploy/library-api
kubectl -n library get rs
```
```
REVISION  CHANGE-CAUSE
1         <none>
2         <none>
3         <none>

NAME                     DESIRED   CURRENT   READY   AGE
library-api-57dcdd4bcb   0         0         0       68s      ← 예전 버전 (0개로 대기)
library-api-69d747bf78   3         3         3       18s      ← 새 버전
library-api-fcf499fcf    0         0         0       2m30s
```
버전마다 ReplicaSet 이 하나씩 생기고, 예전 것은 0개로 남겨 둬요 → 되돌리기용.

---

## 8. ⏪ 되돌리기 — 문제가 생기면 한 줄로

```bash
kubectl -n library rollout undo deploy/library-api
```
```
Warning: resource deployments/library-api was previously managed with 'kubectl apply'. Rolling back will not
update the kubectl.kubernetes.io/last-applied-configuration annotation, ...
deployment.apps/library-api rolled back
```
```bash
curl localhost:8094/k8s/info     # (port-forward 다시 켜고)
# {"pod":"library-api-57dcdd4bcb-qhdcf","version":"1.0",...}     ← 1.0 으로 돌아왔어요
```
> ⚠️ 경고의 뜻: "YAML 파일(apply)로 관리하던 걸 명령으로 되돌렸으니, 파일과 실제가 달라졌어요". 급할 땐 `undo` 로 살리고, **나중에 YAML 파일도 예전 버전으로 고쳐 두세요** (Git revert). 파일이 진실이 되게 하는 게 GitOps (17장).

---

## ⚠️ 자주 하는 실수

| 증상 | 원인 |
|---|---|
| `ImagePullBackOff` (kind) | `kind load docker-image` 를 안 함, 또는 태그 오타 |
| `selector does not match template labels` | selector 와 template 라벨이 다름 |
| 코드를 고쳐 빌드했는데 Pod 가 옛날 코드 | 같은 태그(1.0)라 쿠버네티스가 바뀐 줄 모름 → 새 태그(1.1)로, 또는 `kubectl rollout restart` |
| 롤링 업데이트가 안 끝남 | 새 Pod 가 readiness 를 통과 못 함 → `describe pod`, `logs` (14장) |
| `CreateContainerConfigError` | envFrom 의 ConfigMap/Secret 이 없음 (13장) |

---

## ✏️ 연습문제

**1.** Pod 를 직접 만들지 않고 Deployment 를 쓰는 이유 두 가지는?

<details>
<summary>정답 보기</summary>

① Pod 가 죽거나 지워져도 Deployment(ReplicaSet)가 다시 만들어 개수를 지켜요 (자가 치유) ② 롤링 업데이트·되돌리기·확장을 해 줘요.
</details>

**2.** `replicas: 3`, `maxSurge: 1`, `maxUnavailable: 0` 일 때 업데이트 중 Pod 는 최대 몇 개까지 떠 있을 수 있나요?

<details>
<summary>정답 보기</summary>

**4개** (3 + maxSurge 1). 그리고 준비된 Pod 가 3개 밑으로 내려가지 않아요.
</details>

**3.** 코드를 고치고 `library-api:1.0` 으로 다시 빌드해 `kind load` 했는데 Pod 가 그대로예요. 왜이고, 어떻게 반영할까요?

<details>
<summary>정답 보기</summary>

Deployment 의 YAML(이미지 이름·태그)이 그대로라 쿠버네티스 입장에서 바뀐 게 없어요. 새 태그(`1.1`)로 빌드해서 `set image` / YAML 수정 후 apply 하는 게 정석이고, 연습 중엔 `kubectl -n library rollout restart deploy/library-api` 로 Pod 를 새로 띄울 수도 있어요 (이 과정에서 `/k8s/info` 를 추가했을 때 이렇게 했어요).
</details>

**4.** `rollout history` 의 CHANGE-CAUSE 가 전부 `<none>` 이에요. 무엇이 바뀌었는지 남기려면?

<details>
<summary>정답 보기</summary>

배포할 때 이유를 적어 둬요: `kubectl -n library annotate deploy/library-api kubernetes.io/change-cause="2.0 배포: 대출 연장 기능" --overwrite`. (YAML 의 metadata.annotations 에 적어도 돼요)
</details>

---

## ✅ 정리
- Pod = 최소 단위, 일회용. 직접 만들지 않아요
- Deployment → ReplicaSet → Pod. selector 와 template 라벨은 **같게**
- kind 에는 `kind load docker-image` 로 이미지 넣기
- 자가 치유(지워도 다시), `scale`(개수), `set image/env`(롤링 업데이트), `rollout undo`(되돌리기)

---

👈 [10. kind 로 클러스터 만들기](10-kind로클러스터만들기.md) · 👉 다음: [12. Service 와 네트워크](12-Service와네트워크.md)
