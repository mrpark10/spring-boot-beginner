package com.example.demo.security;

import jakarta.validation.constraints.NotBlank;

/* 7장: 토큰 발급 요청 */
public record LoginRequest(@NotBlank String email, @NotBlank String password) {
}
