#!/usr/bin/env bash
# =====================================================
# AWS 배포 6장: 내 컴퓨터 → EC2 로 새 버전 올리기
#   EC2_HOST=12.34.56.78 KEY=~/.ssh/library-key.pem ./deploy/deploy.sh
# =====================================================
set -euo pipefail
: "${EC2_HOST:?EC2_HOST 를 지정하세요 (예: 12.34.56.78)}"
: "${KEY:?KEY 를 지정하세요 (예: ~/.ssh/library-key.pem)}"
KEY="${KEY/#\~/$HOME}"   # ~ 를 홈 폴더 경로로 바꾸기

echo "🔨 1. 테스트하고 jar 만들기"
./gradlew clean bootJar

JAR=$(ls build/libs/*-SNAPSHOT.jar | grep -v plain | head -1)
echo "📤 2. 서버로 복사: $JAR"
scp -i "$KEY" "$JAR" "ec2-user@$EC2_HOST:/home/ec2-user/app/app.jar.new"

echo "🔄 3. 바꿔 끼우고 다시 시작"
ssh -i "$KEY" "ec2-user@$EC2_HOST" '
  cd ~/app
  [ -f app.jar ] && mv app.jar app.jar.bak   # 한 단계 전 버전 보관 (되돌리기용)
  mv app.jar.new app.jar
  sudo systemctl restart library
'

echo "🩺 4. 헬스 체크 (최대 60초 기다림)"
for i in $(seq 1 30); do
  if ssh -i "$KEY" "ec2-user@$EC2_HOST" 'curl -sf http://localhost:8080/actuator/health' > /dev/null; then
    echo "✅ 배포 성공!"
    exit 0
  fi
  sleep 2
done
echo "❌ 서버가 안 떠요. 로그 보기: ssh ... 'sudo journalctl -u library -n 100'"
exit 1
