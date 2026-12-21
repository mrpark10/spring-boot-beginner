#!/usr/bin/env bash
# 쿠버네티스 과정: kind 클러스터를 통째로 지워요 (안의 데이터도 전부 사라져요)
set -euo pipefail
kind delete cluster --name library
