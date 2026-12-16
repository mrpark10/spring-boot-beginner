package com.example.demo.lesson7;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/*
 * ===== 7강: 검증 스티커 (Bean Validation) =====
 *
 * 5강에서는 Service 에서 if 문으로 하나하나 검사했죠.
 *   if (title == null || title.isBlank()) throw ...
 * 칸이 10개면 if 도 10개... 😵
 *
 * 이제는 칸 위에 "규칙 스티커" 를 붙이고, Controller 에서 @Valid 만 쓰면
 * 스프링이 전부 검사하고, 틀리면 MethodArgumentNotValidException 을 던져요.
 *
 *   @NotBlank : null, "", "   " 전부 안 됨 (문자열용)
 *   @Email    : 이메일 모양이어야 함
 *   @Size     : 글자 수 범위
 *   @Min/@Max : 숫자 범위
 *   @NotNull  : null 이면 안 됨 (숫자·객체용)
 *
 * 왜 age 가 int 가 아니라 Integer 예요?
 *   int 는 null 이 될 수 없어서, 손님이 age 를 빼먹으면 JSON 을 객체로 바꾸는 단계에서
 *   "Cannot map null into type int" 에러가 먼저 나요 (검증 스티커까지 가지도 못해요).
 *   Integer + @NotNull 로 두면 "나이는 필수예요" 라는 친절한 검증 메시지가 나가요.
 */
public record SignUpRequest(
		@NotBlank(message = "이름은 필수예요")
		@Size(max = 20, message = "이름은 20자 이하로 써 주세요")
		String name,

		@NotBlank(message = "이메일은 필수예요")
		@Email(message = "이메일 형식이 아니에요")
		String email,

		@NotNull(message = "나이는 필수예요")
		@Min(value = 8, message = "8살 이상만 가입할 수 있어요")
		@Max(value = 120, message = "나이를 다시 확인해 주세요")
		Integer age) {
}
