#!/usr/bin/env bash
# 모니터링과 로그 과정: 대시보드·알림을 움직이게 할 가짜 손님들
#   ./monitoring/load.sh            # 60초 동안 (느림 + 가끔 실패)
#   ./monitoring/load.sh 120 0.3    # 120초, 실패율 30%
set -euo pipefail
SECONDS_TO_RUN=${1:-60}
FAIL_RATE=${2:-0.2}
BASE=${BASE:-http://localhost:8089}
end=$((SECONDS + SECONDS_TO_RUN))
echo "▶ ${SECONDS_TO_RUN}초 동안 요청 보내기 (실패율 ${FAIL_RATE}) → ${BASE}"
while [ $SECONDS -lt $end ]; do
  for _ in 1 2 3; do
    curl -s -o /dev/null "${BASE}/monitoring/work?ms=400&failRate=${FAIL_RATE}" &
  done
  curl -s -o /dev/null -X POST "${BASE}/monitoring/loans?result=success" &
  if [ $((RANDOM % 4)) -eq 0 ]; then curl -s -o /dev/null -X POST "${BASE}/monitoring/loans?result=no_stock" & fi
  wait
done
echo "✔ 끝"
