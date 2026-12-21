#!/usr/bin/env bash
# =====================================================
# 쿠버네티스 13장: 비밀번호(Secret) 만들기
#   ./k8s/create-secrets.sh              → library 네임스페이스
#   ./k8s/create-secrets.sh library-staging  → 다른 네임스페이스 (99 종합 실습)
#
# ⚠️ 비밀번호를 YAML 파일에 적어서 Git 에 올리지 않으려고 스크립트로 만들어요.
#    실행할 때마다 무작위 비밀번호를 새로 만들어서 클러스터에만 넣어요.
# =====================================================
set -euo pipefail

NS=${1:-library}
DB_USER=library
DB_PASSWORD=$(openssl rand -hex 16)
DB_ROOT_PASSWORD=$(openssl rand -hex 16)
JWT_SECRET=$(openssl rand -base64 48)

# 이미 있으면 지우고 새로 (처음이면 "없음" 메시지는 무시)
kubectl -n "$NS" delete secret mysql-secret library-secret --ignore-not-found

# MySQL 컨테이너가 읽는 비밀
kubectl -n "$NS" create secret generic mysql-secret \
  --from-literal=MYSQL_DATABASE=library \
  --from-literal=MYSQL_USER="$DB_USER" \
  --from-literal=MYSQL_PASSWORD="$DB_PASSWORD" \
  --from-literal=MYSQL_ROOT_PASSWORD="$DB_ROOT_PASSWORD"

# 스프링 앱이 읽는 비밀 (application-prod.properties 의 ${DB_USERNAME} 등)
kubectl -n "$NS" create secret generic library-secret \
  --from-literal=DB_USERNAME="$DB_USER" \
  --from-literal=DB_PASSWORD="$DB_PASSWORD" \
  --from-literal=JWT_SECRET="$JWT_SECRET"

echo "✅ mysql-secret, library-secret 를 만들었어요 (값은 화면에 안 보여요)"
