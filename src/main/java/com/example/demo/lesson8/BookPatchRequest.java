package com.example.demo.lesson8;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;

/*
 * 일부 수정 주문서. 보낸 칸만 바꿔요 (안 보낸 칸은 null).
 * 그래서 int 대신 Integer — int 는 null 이 될 수 없거든요 (자바기초 13장).
 */
public record BookPatchRequest(
		@Size(min = 1, max = 200, message = "제목은 1~200자예요") String title,
		@Size(max = 100) String author,
		@Min(value = 0, message = "가격은 0원 이상이에요") Integer price) {
}
