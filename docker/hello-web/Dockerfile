# =====================================================
# 도커 4장: 내 첫 Dockerfile — HTML 한 장을 nginx 로 보여 주기
#   cd docker/hello-web
#   docker build -t hello-web:1.0 .
#   docker run -d -p 8095:80 --name hello hello-web:1.0   → http://localhost:8095
# =====================================================

# 1) 바탕 이미지: nginx 가 이미 설치된 작은(alpine) 리눅스
FROM nginx:1.27-alpine

# 2) 내 HTML 을 nginx 가 보여 주는 폴더에 복사
COPY index.html /usr/share/nginx/html/index.html

# 3) 이 컨테이너는 80번 포트를 쓴다고 "설명" (실제로 여는 건 docker run -p)
EXPOSE 80

# CMD 는 바탕 이미지(nginx)에 이미 있어서 안 써도 돼요: nginx -g "daemon off;"
