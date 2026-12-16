package com.example.demo.lesson9;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record MemberRequest(
		@NotBlank(message = "이름은 필수예요") @Size(max = 50) String name,
		@NotBlank(message = "이메일은 필수예요") @Email(message = "이메일 형식이 아니에요") String email) {
}
