# 10. GitHub Actions CI/CD — push 하면 알아서 테스트·배포

## 🎯 이 장을 마치면
- **CI** 와 **CD** 가 뭔지, 왜 필요한지 알아요
- 저장소에 이미 있는 **`.github/workflows/ci.yml`** 을 읽고 결과를 확인해요
- **Secrets** 를 등록하고 **자동 배포(`deploy/github-actions-deploy.yml`)** 를 켜요
- 더 안전한 배포 방법(OIDC, SSM, CodeDeploy)을 알아요

---

## 1. CI / CD

```
개발자 ──git push──▶ GitHub
                       │
                       ├─ CI (지속적 통합): 자동으로 빌드 + 테스트 → ✅/❌ 표시
                       │     "이 코드 합쳐도 안 망가지나?"
                       │
                       └─ CD (지속적 배포): 테스트 통과하면 자동으로 서버에 배포
                             "사람 손 안 대고 운영까지"
```
| 사람이 할 때 😩 | 자동으로 😎 |
|---|---|
| 테스트 돌리는 걸 깜빡 | push 마다 무조건 |
| "내 컴퓨터에선 됐는데" | 깨끗한 서버에서 매번 같은 방식 |
| 배포 순서 실수 (빌드 안 하고 올림 등) | 스크립트 그대로 |
| 누가 언제 뭘 배포했는지 모름 | Actions 탭에 기록 |

---

## 2. ⭐ 이미 동작 중인 CI — `.github/workflows/ci.yml`

```yaml
name: CI

on:
  push:
    branches: [main]          # main 에 push 하면
  pull_request:               # PR 을 열거나 업데이트하면

jobs:
  test:
    runs-on: ubuntu-latest    # GitHub 가 빌려 주는 깨끗한 리눅스 서버에서
    steps:
      - uses: actions/checkout@v4           # ① 코드 받기
      - uses: actions/setup-java@v4         # ② 자바 21 설치
        with:
          distribution: temurin
          java-version: '21'
      - uses: gradle/actions/setup-gradle@v4   # ③ Gradle 캐시 (빨라져요)
      - name: 테스트
        run: ./gradlew test                 # ④ 테스트 전부 (스프링 11강 + SQL 장별 테스트)
      - name: jar 만들기
        run: ./gradlew bootJar -x test      # ⑤ jar 가 만들어지는지
```
| 용어 | 뜻 |
|---|---|
| **workflow** | `.github/workflows/*.yml` 파일 하나 = 자동화 하나 |
| `on` | 언제 실행할지 (push, pull_request, 시간 예약, 버튼) |
| **job** | 한 서버에서 순서대로 도는 작업 묶음 |
| **step** | job 안의 한 단계 |
| `uses` | 남이 만든 **액션** 가져다 쓰기 |
| `run` | 셸 명령 실행 |

### 결과 확인
GitHub 저장소 → **Actions** 탭 → 최근 실행 → ✅ / ❌. 커밋 옆에도 초록 체크가 붙어요.
❌ 면 단계를 눌러 로그를 보세요 — 어느 테스트가 왜 실패했는지 나와요.

> 💡 **PR 에서 ❌ 면 합치지 않기** 규칙을 걸 수 있어요: Settings → Branches → 브랜치 보호 규칙 → "Require status checks to pass".

---

## 3. CD — 자동 배포 켜기

`deploy/github-actions-deploy.yml` 은 **견본** 이라 `deploy/` 폴더에 있어요 (EC2 가 없는데 켜지면 매번 실패하니까요). 6~8장을 마친 뒤:

### 3-1. Secrets 등록 — 비밀은 여기에만
GitHub 저장소 → **Settings → Secrets and variables → Actions → New repository secret**
| 이름 | 값 |
|---|---|
| `EC2_HOST` | EC2 의 탄력적 IP 또는 도메인 |
| `EC2_SSH_KEY` | `library-key.pem` 파일의 **내용 전체** (`cat ~/.ssh/library-key.pem` 복사) |
> 🔐 Secrets 는 등록 후 **다시 볼 수 없고**, 로그에는 `***` 로 가려져요. 워크플로 파일에는 `${{ secrets.EC2_HOST }}` 처럼 이름만 써요.

### 3-2. 워크플로 복사
```bash
cp deploy/github-actions-deploy.yml .github/workflows/deploy.yml
git add .github/workflows/deploy.yml && git commit -m "chore: EC2 자동 배포 워크플로 추가" && git push
```
```yaml
on:
  push:
    branches: [main]
  workflow_dispatch:          # Actions 탭에서 "Run workflow" 버튼으로도
concurrency: deploy           # 배포가 동시에 두 번 돌지 않게

steps:
  - 코드 받기 → 자바 21 → Gradle
  - name: 테스트 + jar 만들기
    run: ./gradlew clean bootJar test
  - name: SSH 키 준비
    run: |
      mkdir -p ~/.ssh
      echo "${{ secrets.EC2_SSH_KEY }}" > ~/.ssh/deploy.pem
      chmod 600 ~/.ssh/deploy.pem
      ssh-keyscan -H "${{ secrets.EC2_HOST }}" >> ~/.ssh/known_hosts
  - name: EC2 로 배포
    env:
      EC2_HOST: ${{ secrets.EC2_HOST }}
      KEY: /home/runner/.ssh/deploy.pem
    run: ./deploy/deploy.sh                 # 6장의 그 스크립트 그대로!
```
→ 이제 main 에 push 하면: **테스트 → jar → 업로드 → 재시작 → 헬스 체크** 가 자동이에요. 🎉

### ⚠️ 이 방식의 약점 — SSH 22 포트
GitHub 의 서버 IP 는 계속 바뀌어서, 보안 그룹 22 를 **내 IP 만** 으로 두면 배포가 실패해요. 연습 단계에서 고를 수 있는 방법:
| 방법 | 보안 | 난이도 |
|---|---|---|
| 22 를 `0.0.0.0/0` 로 열기 | 😟 키 인증이라 당장 위험하진 않지만 공격 시도가 많아요 | 쉬움 |
| 배포할 때만 워크플로에서 보안 그룹에 러너 IP 를 잠깐 추가·제거 | 🙂 | 중간 (AWS 자격 증명 필요 → OIDC) |
| **AWS SSM Run Command / CodeDeploy** — SSH 없이 배포 | 😎 22 를 아예 닫아요 | 중간 |

### 🔍 더 나아가기 — OIDC (키 없이 AWS 접근)
GitHub Actions 에서 AWS 를 써야 할 때(ECR push, SSM) **액세스 키를 Secrets 에 넣지 않고**, `aws-actions/configure-aws-credentials` 액션 + IAM **역할** 로 짧게만 유효한 권한을 받는 방식이에요. 2장의 "키는 만들지 않는다" 원칙의 CI 버전이에요.

---

## 4. 브랜치 전략 (간단 버전)
```
feature/xxx ──PR──▶ main ──(CI ✅ 후 자동)──▶ 운영 서버
              CI 실행
```
- 작업은 브랜치에서 → PR → CI ✅ + 리뷰 → main 에 합치기 → 자동 배포
- main 에 직접 push 하지 않기 (브랜치 보호 규칙)
([백엔드기초 14. Git 과 협업](../백엔드기초/14-Git과협업.md))

---

## 😱 자주 하는 실수 & 에러
| 증상 | 원인 | 해결 |
|---|---|---|
| `./gradlew: Permission denied` | gradlew 실행 권한이 Git 에 없음 | `git update-index --chmod=+x gradlew` 후 커밋 |
| 로컬에선 통과, CI 에선 실패 | 시간대·순서·로컬 파일에 기댄 테스트 | 테스트를 독립적으로 ([스프링 11강](../강의/11-테스트.md)) |
| `Permission denied (publickey)` (배포 단계) | Secrets 의 키 내용이 잘림 / 사용자 이름 | `-----BEGIN ... END-----` 전체 붙여넣기 |
| `Operation timed out` (배포 단계) | 보안 그룹 22 가 러너를 막음 | 3-2 의 약점 표 |
| 비밀이 로그에 찍힘 | `echo $SECRET` | 비밀은 출력하지 않기 |
| 워크플로가 안 돌아요 | 파일 위치·YAML 들여쓰기 | `.github/workflows/` 안, 스페이스로 들여쓰기 |

---

## ✏️ 연습문제

**1.** 일부러 테스트 하나를 실패하게 바꿔서 PR 을 올려 보세요. Actions 와 PR 화면에 무엇이 보이나요? (확인 후 되돌리기!)

<details>
<summary>정답 보기</summary>

PR 하단에 **CI / test — Failing** ❌, Actions 탭의 "테스트" 단계 로그에 실패한 테스트 이름과 기대값/실제값이 보여요. 브랜치 보호 규칙을 켰다면 Merge 버튼이 막혀요.
</details>

**2.** 매일 아침 9시(한국)에 테스트를 돌리려면 `on` 에 무엇을 추가할까요?

<details>
<summary>정답 보기</summary>

```yaml
on:
  schedule:
    - cron: '0 0 * * *'    # GitHub cron 은 UTC → 한국 9시 = UTC 0시
```
</details>

**3.** `deploy.yml` 이 테스트 실패 시에도 배포될까요?

<details>
<summary>정답 보기</summary>

아니요. `./gradlew clean bootJar test` 단계가 실패하면 **그 뒤 단계(배포)는 실행되지 않아요.** step 은 앞이 실패하면 멈추는 게 기본이에요.
</details>

---

## ✅ 정리
- **CI** = push/PR 마다 자동 빌드·테스트 (`ci.yml`, 이미 동작 중) · **CD** = 통과하면 자동 배포
- workflow → `on`(언제) → job → step(`uses` 액션 / `run` 명령)
- 비밀은 **GitHub Secrets** 에만, 파일엔 `${{ secrets.이름 }}`
- 자동 배포는 `deploy/github-actions-deploy.yml` 을 `.github/workflows/` 로 복사 → 6장 `deploy.sh` 재사용
- SSH 배포의 약점(22 포트) → SSM/CodeDeploy, AWS 접근은 OIDC

---

👈 이전: [09. Docker](09-Docker.md) · 👉 다음: [11. S3 파일 저장](11-S3파일저장.md)
