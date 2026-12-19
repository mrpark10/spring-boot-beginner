package com.example.demo.security;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/* 4장: 회원가입 요청. 비밀번호는 8~64자 */
public record SignUpRequest(
		@NotBlank @Email String email,
		@NotBlank @Size(min = 8, max = 64, message = "비밀번호는 8~64자예요") String password,
		@NotBlank @Size(max = 50) String name) {
}
