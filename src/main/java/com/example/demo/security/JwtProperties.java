package com.example.demo.security;

import org.springframework.boot.context.properties.ConfigurationProperties;

/*
 * ===== 시큐리티 7장: JWT 설정값 =====
 *
 *   security.jwt.secret          : 토큰 도장을 찍는 비밀 열쇠 (32글자 이상)
 *   security.jwt.expires-minutes : 토큰 유효 시간 (분)
 *
 * ⚠️ secret 은 비밀번호와 같아요. 운영에서는 반드시 환경변수 JWT_SECRET 으로만 넣어요.
 */
@ConfigurationProperties(prefix = "security.jwt")
public record JwtProperties(String secret, long expiresMinutes) {
}
