# =====================================================
# 도커·쿠버네티스 과제 1번 — 우리 스프링 앱의 Dockerfile 을 직접 써 보세요
#   (도커와쿠버네티스/04-Dockerfile작성.md 를 보면서. 루트의 Dockerfile 은 보지 말고!)
#
# 조건 (채점기가 확인해요)
#   ① 멀티 스테이지: 빌드 단계는 JDK 이미지(eclipse-temurin:21-jdk)에 이름(AS build)을 붙이고,
#      실행 단계는 JRE 이미지(eclipse-temurin:21-jre)
#   ② 캐시를 잘 쓰게: build.gradle 등을 먼저 COPY 하고, src 는 나중에 COPY
#   ③ 빌드 단계에서 ./gradlew bootJar 로 jar 만들기
#   ④ 실행 단계는 COPY --from=build 로 jar 만 가져오기
#   ⑤ root 가 아닌 사용자로 실행 (USER)
#   ⑥ EXPOSE 8080,  ENTRYPOINT 로 java -jar 실행
#
# ▶ 채점: ./gradlew homework -Phw=docker
# ▶ 진짜로 빌드해 보기 (프로젝트 폴더에서):
#     docker build -f homework/infra/Dockerfile -t my-library:1.0 .
# =====================================================

# ----- 1단계: 빌드 -----
FROM ??? AS build
WORKDIR /app
# TODO: gradlew, settings.gradle, build.gradle, gradle 폴더 복사

# TODO: src 복사 → bootJar


# ----- 2단계: 실행 -----
FROM ???
WORKDIR /app
# TODO: 일반 사용자 만들고 USER 로 바꾸기

# TODO: 1단계에서 만든 jar 만 가져오기 (build/libs/*-SNAPSHOT.jar → app.jar)

# TODO: EXPOSE, ENTRYPOINT
