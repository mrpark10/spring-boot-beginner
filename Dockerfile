# =====================================================
# AWS 배포 9장 / 도커 4장: 도커 이미지 설명서 (멀티 스테이지)
#   docker build -t library-api .
#   docker run -p 8080:8080 library-api
# =====================================================

# ----- 1단계: 빌드 (JDK 가 있는 큰 상자에서 jar 만들기) -----
FROM eclipse-temurin:21-jdk AS build
WORKDIR /app
# 의존성 파일을 먼저 복사 → 코드만 바뀌면 이 단계는 캐시를 재사용해서 빨라요
COPY gradlew settings.gradle build.gradle ./
COPY gradle gradle
RUN ./gradlew dependencies --no-daemon -q > /dev/null || true
COPY src src
RUN ./gradlew bootJar --no-daemon -x test

# ----- 2단계: 실행 (JRE 만 있는 작은 상자에 jar 만 옮기기) -----
FROM eclipse-temurin:21-jre
WORKDIR /app
# 보안: root 가 아닌 일반 사용자로 실행
RUN useradd --system --create-home spring
USER spring
COPY --from=build /app/build/libs/*-SNAPSHOT.jar app.jar
EXPOSE 8080
# 컨테이너 메모리의 75% 까지만 자바가 쓰게 (작은 서버에서 뻗지 않게)
ENTRYPOINT ["java", "-XX:MaxRAMPercentage=75", "-jar", "app.jar"]
