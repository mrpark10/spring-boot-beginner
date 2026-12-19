package com.example.demo.security;

/* 7장: 토큰 발급 응답. expiresIn 은 "몇 초 뒤 만료" */
public record TokenResponse(String accessToken, String tokenType, long expiresIn) {
}
