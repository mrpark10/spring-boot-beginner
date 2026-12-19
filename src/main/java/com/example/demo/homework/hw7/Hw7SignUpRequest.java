package com.example.demo.homework.hw7;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

/* 7강 과제 — 가입 요청. TODO 1번: phone 칸 추가 */
public record Hw7SignUpRequest(
		@NotBlank(message = "이름을 입력해 주세요")
		String name,

		@NotBlank(message = "이메일을 입력해 주세요")
		@Email(message = "이메일 형식이 아니에요")
		String email) {
}
