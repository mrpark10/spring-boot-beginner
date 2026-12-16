package com.example.demo.lesson7;

import java.util.List;

/*
 * ===== 에러 응답 모양을 하나로 통일 =====
 *
 * 프론트엔드 개발자가 제일 싫어하는 것: 에러마다 모양이 다른 것 😩
 * 그래서 모든 에러를 이 모양으로 보내요.
 *
 * {
 *   "code": "VALIDATION_FAILED",
 *   "message": "입력값을 확인해 주세요",
 *   "fieldErrors": [ {"field": "email", "reason": "이메일 형식이 아니에요"} ]
 * }
 */
public record ErrorResponse(String code, String message, List<FieldError> fieldErrors) {

	public record FieldError(String field, String reason) {
	}

	public static ErrorResponse of(String code, String message) {
		return new ErrorResponse(code, message, List.of());
	}
}
