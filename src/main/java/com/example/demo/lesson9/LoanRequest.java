package com.example.demo.lesson9;

import jakarta.validation.constraints.NotNull;

public record LoanRequest(
		@NotNull(message = "회원 번호는 필수예요") Long memberId,
		@NotNull(message = "책 번호는 필수예요") Long bookId) {
}
