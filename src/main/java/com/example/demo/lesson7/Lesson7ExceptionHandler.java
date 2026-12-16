package com.example.demo.lesson7;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/*
 * ===== 7강: 전역 예외 처리 — "고객센터" =====
 *
 * Controller 어디서든 예외가 터지면 여기로 와요.
 * "이 예외는 몇 번 상태코드, 어떤 모양으로 보낼지" 를 한 곳에서 정합니다.
 *
 * basePackages = "...lesson7" : 이 강의 코드에서 난 예외만 맡아요.
 *   (실무에선 보통 basePackages 없이 앱 전체를 맡겨요)
 */
@RestControllerAdvice(basePackages = "com.example.demo.lesson7")
public class Lesson7ExceptionHandler {

	// @Valid 검사에서 떨어졌을 때 → 400
	@ExceptionHandler(MethodArgumentNotValidException.class)
	@ResponseStatus(HttpStatus.BAD_REQUEST)
	public ErrorResponse handleValidation(MethodArgumentNotValidException e) {
		List<ErrorResponse.FieldError> errors = e.getBindingResult().getFieldErrors().stream()
				.map(fe -> new ErrorResponse.FieldError(fe.getField(), fe.getDefaultMessage()))
				.toList();
		return new ErrorResponse("VALIDATION_FAILED", "입력값을 확인해 주세요", errors);
	}

	// JSON 모양이 깨졌을 때 (쉼표 빠짐, 숫자 칸에 글자 등) → 400
	// 이게 없으면 맨 아래 Exception 담당이 받아서 500 이 나가요. 손님 잘못인데 500 이면 안 되죠!
	@ExceptionHandler(HttpMessageNotReadableException.class)
	@ResponseStatus(HttpStatus.BAD_REQUEST)
	public ErrorResponse handleBadJson(HttpMessageNotReadableException e) {
		return ErrorResponse.of("INVALID_JSON", "요청 JSON 모양이 올바르지 않아요");
	}

	// 이메일 중복 → 409 Conflict (요청은 멀쩡한데 지금 상태와 충돌)
	@ExceptionHandler(DuplicateEmailException.class)
	@ResponseStatus(HttpStatus.CONFLICT)
	public ErrorResponse handleDuplicate(DuplicateEmailException e) {
		return ErrorResponse.of("DUPLICATE_EMAIL", e.getMessage());
	}

	// 없는 회원 → 404
	@ExceptionHandler(MemberNotFoundException.class)
	@ResponseStatus(HttpStatus.NOT_FOUND)
	public ErrorResponse handleNotFound(MemberNotFoundException e) {
		return ErrorResponse.of("MEMBER_NOT_FOUND", e.getMessage());
	}

	// 예상 못 한 모든 에러 → 500 (내부 사정은 숨기고 정중하게)
	@ExceptionHandler(Exception.class)
	@ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
	public ErrorResponse handleEtc(Exception e) {
		return ErrorResponse.of("INTERNAL_ERROR", "잠시 후 다시 시도해 주세요");
	}
}
