# 13. ConfigMap 과 Secret — 설정과 비밀은 이미지 밖으로

## 🎯 이 장을 마치면
- 같은 이미지를 개발·스테이징·운영에서 쓰기 위해 설정을 **밖으로** 빼는 이유를 알아요
- **ConfigMap** 으로 설정을, **Secret** 으로 비밀번호를 Pod 에 넣어요
- Secret 이 **암호화가 아니라 Base64** 라는 걸 직접 확인하고, 안전하게 다루는 법을 알아요
- 설정을 바꾸면 **Pod 를 다시 띄워야** 반영된다는 걸 확인해요

💻 파일: `k8s/20-app-config.yaml`, `k8s/create-secrets.sh`, `k8s/30-app.yaml`(envFrom)

---

## 1. 왜 밖으로?

스프링 강의 12강의 원칙 그대로예요: **이미지(코드)는 하나, 환경마다 다른 값은 밖에서.**
```
library-api:1.0 이미지 ─┬─ 개발:   DB_URL=jdbc:mysql://mysql:3306/library
                        ├─ 스테이징: DB_URL=jdbc:mysql://mysql.library-staging:3306/library  (99장)
                        └─ 운영:   DB_URL=jdbc:mysql://rds주소:3306/library
```
`application-prod.properties` 가 `${DB_URL}`, `${DB_PASSWORD}`, `${JWT_SECRET}` 을 환경변수에서 읽게 해 두었으니, 쿠버네티스는 **환경변수만 넣어 주면** 돼요.

| | ConfigMap | Secret |
|---|---|---|
| 무엇을 | 비밀이 아닌 설정 (프로필, DB 주소, 기능 스위치) | 비밀번호, 토큰, 키 |
| 저장 모양 | 그대로 | **Base64** (암호화 아님!) |
| 권한 | 보통 넓게 | 따로 좁게 (RBAC) |
| Git | 올려도 됨 | ❌ **올리지 않기** |

---

## 2. ConfigMap

`k8s/20-app-config.yaml`
```yaml
apiVersion: v1
kind: ConfigMap
metadata:
  name: library-config
  namespace: library
data:
  SPRING_PROFILES_ACTIVE: prod
  DB_URL: jdbc:mysql://mysql:3306/library?serverTimezone=Asia/Seoul&characterEncoding=UTF-8
  LOGGING_FILE_NAME: ""          # 로그를 파일이 아니라 화면으로만 → kubectl logs 로 보기
```
> 💡 `LOGGING_FILE_NAME` → 스프링의 `logging.file.name` 설정을 덮어써요. 스프링은 `LOGGING_FILE_NAME` 같은 **대문자_밑줄** 환경변수를 `logging.file.name` 으로 알아들어요 (relaxed binding). prod 설정이 로그를 파일에도 쓰게 돼 있어서, 컨테이너에서는 꺼요 (컨테이너 로그는 화면으로 — 2장).

---

## 3. Secret — 스크립트로 만들기

비밀번호를 YAML 에 적으면 Git 에 올라가기 쉬워요. 그래서 이 저장소는 **스크립트로 무작위 비밀번호를 만들어 클러스터에만** 넣어요.

`k8s/create-secrets.sh` (요약)
```bash
NS=${1:-library}
DB_USER=library
DB_PASSWORD=$(openssl rand -hex 16)           # 매번 새 무작위 값
JWT_SECRET=$(openssl rand -base64 48)

kubectl -n "$NS" create secret generic mysql-secret \
  --from-literal=MYSQL_DATABASE=library \
  --from-literal=MYSQL_USER="$DB_USER" \
  --from-literal=MYSQL_PASSWORD="$DB_PASSWORD" \
  --from-literal=MYSQL_ROOT_PASSWORD="$(openssl rand -hex 16)"

# 앱용 비밀 — DB_PASSWORD 는 위의 MySQL 비밀번호와 같은 값
kubectl -n "$NS" create secret generic library-secret \
  --from-literal=DB_USERNAME="$DB_USER" \
  --from-literal=DB_PASSWORD="$DB_PASSWORD" \
  --from-literal=JWT_SECRET="$JWT_SECRET"
```
```bash
./k8s/create-secrets.sh
```
```
secret/mysql-secret created
secret/library-secret created
✅ mysql-secret, library-secret 를 만들었어요 (값은 화면에 안 보여요)
```

### ⚠️ Secret 은 암호화가 아니에요
```bash
kubectl -n library get secret library-secret -o yaml
```
```yaml
data:
  DB_PASSWORD: NmY5ZGY0MjYzMzk4Nzc1YWYxNzMwYTFmZDZkYTU4ODM=
  DB_USERNAME: bGlicmFyeQ==
  JWT_SECRET: elZlb2hXMlZEZnpTVnRlVXhyc1VxUUNjSXUrVUN0VjM3YVpRaFlWY0xaWjJkUEZ2dTA5L2JhYW15V1JnUFRKQQ==
```
```bash
kubectl -n library get secret library-secret -o jsonpath='{.data.DB_USERNAME}' | base64 -d
# library
```
**Base64 는 누구나 풀 수 있는 글자 바꾸기** 예요 ([시큐리티 2장](../스프링시큐리티/02-시큐리티시작하기.md)의 Basic 과 같아요). Secret 이 지켜 주는 건:
- `describe` 나 화면에 값이 **바로 안 보이게** (아래)
- **권한(RBAC)** 으로 "Secret 은 이 사람만 읽기" 를 나눌 수 있게
- (클러스터 설정에 따라) etcd 에 **암호화해서 저장** — 관리형 쿠버네티스는 대부분 켜져 있어요

```bash
kubectl -n library describe secret library-secret
```
```
Data
====
DB_PASSWORD:  32 bytes        ← 값 대신 크기만
DB_USERNAME:  7 bytes
JWT_SECRET:   64 bytes
```

### 운영에서는?
| 방법 | 설명 |
|---|---|
| 이 저장소 방식 | 스크립트로 만들어 클러스터에만 (작은 규모) |
| **External Secrets Operator** | AWS Secrets Manager / Parameter Store 의 값을 Secret 으로 자동 동기화 |
| **Sealed Secrets** | 클러스터만 풀 수 있게 **암호화한** YAML 을 Git 에 올리기 |
| SOPS | 파일을 암호화해서 Git 에 |

---

## 4. Pod 에 넣기

### ① 통째로 환경변수로 — envFrom (이 저장소)
```yaml
containers:
  - name: app
    envFrom:
      - configMapRef:
          name: library-config      # 키가 그대로 환경변수 이름
      - secretRef:
          name: library-secret
```
```bash
kubectl -n library exec deploy/library-api -c app -- printenv SPRING_PROFILES_ACTIVE DB_USERNAME
# prod
# library
```
```bash
kubectl -n library describe pod <파드이름> | grep -A3 "Environment Variables from"
```
```
    Environment Variables from:
      library-config  ConfigMap  Optional: false
      library-secret  Secret     Optional: false
```

### ② 하나씩 골라서 — env + valueFrom
```yaml
    env:
      - name: APP_VERSION
        value: "1.0"                 # 직접 값
      - name: DB_PASSWORD
        valueFrom:
          secretKeyRef:
            name: library-secret
            key: DB_PASSWORD
```

### ③ 파일로 — volume
```yaml
    volumeMounts:
      - name: config
        mountPath: /config
  volumes:
    - name: config
      configMap:
        name: library-config         # /config/SPRING_PROFILES_ACTIVE 같은 파일이 생겨요
```
설정 파일(`application-k8s.yml` 등)을 통째로 넣을 때 써요.

---

## 5. ⚠️ 값을 바꾸면? — Pod 를 다시 띄워야 해요

ConfigMap 에 `APP_VERSION: from-configmap` 을 넣어 보면:
```bash
kubectl -n library patch configmap library-config --type merge -p '{"data":{"APP_VERSION":"from-configmap"}}'
# 클러스터 안에서 /k8s/info
# {"pod":"library-api-57dcdd4bcb-9p5vj","version":"1.0",...}            ← 그대로!

kubectl -n library rollout restart deploy/library-api
# {"pod":"library-api-76847fb969-kztmf","version":"from-configmap",...}  ← 다시 띄우니 반영
```
- **환경변수는 Pod 가 시작할 때 한 번** 읽어요. 실행 중엔 안 바뀌어요
- (파일로 넣은 경우는 잠시 뒤 파일이 바뀌지만, 스프링이 다시 읽진 않아요)
- 그래서 설정을 바꾸면 `kubectl rollout restart` — 롤링이라 무중단이에요

> 💡 kustomize 의 `configMapGenerator` 는 내용이 바뀌면 이름 끝 해시를 바꿔서 Pod 가 **자동으로** 다시 뜨게 해 줘요 (17장).

---

## ⚠️ 자주 하는 실수

| 증상 | 원인 |
|---|---|
| Pod 가 `CreateContainerConfigError` | envFrom 의 ConfigMap/Secret 이 없음 (이름 오타, 네임스페이스 다름) → `describe pod` 의 Events |
| 비밀번호가 GitHub 에 | Secret YAML 을 커밋함 → 비밀번호 바꾸고 기록에서 지우기 |
| 값을 바꿨는데 그대로 | Pod 재시작 안 함 → `rollout restart` |
| `stringData` 대신 `data` 에 원문 | `data` 는 Base64 여야 해요. 원문을 쓰려면 `stringData:` |
| 앱이 DB 비밀번호 불일치로 실패 | mysql-secret 과 library-secret 의 비밀번호가 다름 (스크립트는 같게 만들어요) |

---

## ✏️ 연습문제

**1.** ConfigMap 과 Secret 중 어디에 넣을까요? ① `SPRING_PROFILES_ACTIVE` ② DB 비밀번호 ③ 외부 API 키 ④ 한 페이지 책 수(20) ⑤ JWT 비밀 열쇠

<details>
<summary>정답 보기</summary>

ConfigMap: ①④ / Secret: ②③⑤
</details>

**2.** `echo bGlicmFyeQ== | base64 -d` 의 결과는? 이게 말해 주는 것은?

<details>
<summary>정답 보기</summary>

`library`. Secret 의 data 는 암호화가 아니라 Base64 라서 권한만 있으면 누구나 풀 수 있다는 것 → RBAC 로 읽기 권한을 막고, Git 에 올리지 않아야 해요.
</details>

**3.** ConfigMap 의 `DB_URL` 을 고쳤는데 앱이 예전 DB 에 접속해요. 왜이고 어떻게 할까요?

<details>
<summary>정답 보기</summary>

환경변수는 Pod 시작 때만 읽어요. `kubectl -n library rollout restart deploy/library-api` 로 Pod 를 새로 띄우면 반영돼요.
</details>

**4.** `APP_VERSION` 하나만 Secret 이 아닌 직접 값 `"2.0"` 으로 넣으려면 컨테이너에 무엇을 추가할까요?

<details>
<summary>정답 보기</summary>

```yaml
env:
  - name: APP_VERSION
    value: "2.0"
```
숫자처럼 보이는 값은 따옴표로 감싸요 (환경변수 값은 글자여야 해요).
</details>

---

## ✅ 정리
- 이미지는 하나, 환경마다 다른 값은 **ConfigMap(설정) / Secret(비밀)**
- Secret = **Base64, 암호화 아님** → Git 금지, RBAC, (운영) External Secrets·Sealed Secrets
- 넣는 법: `envFrom` 통째로 / `env.valueFrom` 하나씩 / volume 파일로
- 바꾸면 `rollout restart`

---

👈 [12. Service 와 네트워크](12-Service와네트워크.md) · 👉 다음: [14. 프로브와 리소스](14-프로브와리소스.md)
