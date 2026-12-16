#!/usr/bin/env bash
# =====================================================
# AWS 배포 5~6장: EC2(Amazon Linux 2023)에 처음 한 번만 실행
#   scp -i key.pem deploy/setup-ec2.sh ec2-user@<IP>:~
#   ssh -i key.pem ec2-user@<IP> 'bash setup-ec2.sh'
# =====================================================
set -euo pipefail

echo "☕ 1. 자바 21 설치 (Amazon Corretto)"
sudo dnf install -y java-21-amazon-corretto-headless

echo "💾 2. 스왑 메모리 2GB 만들기 (메모리 1GB 서버에서 스프링이 뻗지 않게)"
if [ ! -f /swapfile ]; then
  sudo dd if=/dev/zero of=/swapfile bs=128M count=16
  sudo chmod 600 /swapfile
  sudo mkswap /swapfile
  sudo swapon /swapfile
  echo '/swapfile swap swap defaults 0 0' | sudo tee -a /etc/fstab
fi

echo "🕘 3. 서버 시간을 한국 시간으로"
sudo timedatectl set-timezone Asia/Seoul

echo "📁 4. 앱 폴더 만들기"
mkdir -p ~/app/logs

echo "🌐 5. Nginx 설치 (8장에서 사용)"
sudo dnf install -y nginx
sudo systemctl enable --now nginx

echo "✅ 끝! java -version 으로 확인해 보세요"
java -version
