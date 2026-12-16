package com.example.demo.lesson8;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/*
 * 책 등록 주문서 — 7강에서 배운 검증 스티커를 그대로 써요.
 * 숫자 칸이 Integer + @NotNull 인 이유는 7강 SignUpRequest 의 설명을 보세요.
 */
public record BookRequest(
		@NotBlank(message = "제목은 필수예요") @Size(max = 200) String title,
		@Size(max = 100) String author,
		@NotNull(message = "가격은 필수예요") @Min(value = 0, message = "가격은 0원 이상이에요") Integer price,
		@NotNull(message = "재고는 필수예요") @Min(value = 0, message = "재고는 0권 이상이에요") Integer stock) {
}
