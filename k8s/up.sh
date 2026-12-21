#!/usr/bin/env bash
# =====================================================
# 쿠버네티스 과정: 도서관 앱을 내 컴퓨터 쿠버네티스(kind)에 한 번에 올리기
#   ./k8s/up.sh        → 끝나면 http://localhost:8088/k8s/info
#   ./k8s/down.sh      → 클러스터 통째로 지우기
#
# 처음엔 이 스크립트 대신 문서(쿠버네티스 10~16장)를 따라 한 줄씩 해 보세요!
# =====================================================
set -euo pipefail
cd "$(dirname "$0")/.."

CLUSTER=library
IMAGE=library-api:1.0

# 1) 클러스터 (없을 때만 만들기)
if ! kind get clusters | grep -qx "$CLUSTER"; then
  kind create cluster --name "$CLUSTER" --config k8s/kind-config.yaml
fi

# 2) Ingress 컨트롤러 (16장)
kubectl apply -f https://kind.sigs.k8s.io/examples/ingress/deploy-ingress-nginx.yaml
# (바로 kubectl wait 를 하면 Pod 가 아직 안 만들어져서 "no matching resources" 에러가 나요 → rollout status 로 기다리기)
kubectl -n ingress-nginx rollout status deployment/ingress-nginx-controller --timeout=300s

# 3) 이미지 만들고 kind 노드에 넣기 (11장)
docker build -t "$IMAGE" .
kind load docker-image "$IMAGE" --name "$CLUSTER"

# 4) 네임스페이스 → 비밀 → 나머지 전부 (13·15장)
kubectl apply -f k8s/00-namespace.yaml
if ! kubectl -n library get secret library-secret >/dev/null 2>&1; then
  ./k8s/create-secrets.sh library
fi
kubectl apply -k k8s/

# 5) 다 뜰 때까지 기다리기
kubectl -n library rollout status statefulset/mysql --timeout=300s
kubectl -n library rollout status deployment/library-api --timeout=300s

echo ""
echo "✅ 완료!  curl http://localhost:8088/k8s/info"
kubectl -n library get pods
