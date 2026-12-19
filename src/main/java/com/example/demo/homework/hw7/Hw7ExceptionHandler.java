package com.example.demo.homework.hw7;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import com.example.demo.lesson7.ErrorResponse;

/*
 * 7강 과제 — hw7 폴더의 에러를 한 곳에서 처리해요. (다른 강의 코드에는 영향 없음)
 * TODO 3번: MethodArgumentTypeMismatchException → 400 + "INVALID_PARAMETER"
 */
@RestControllerAdvice(basePackages = "com.example.demo.homework.hw7")
public class Hw7ExceptionHandler {

	@ExceptionHandler(MethodArgumentNotValidException.class)
	@ResponseStatus(HttpStatus.BAD_REQUEST)
	public ErrorResponse handleValidation(MethodArgumentNotValidException e) {
		List<ErrorResponse.FieldError> fieldErrors = e.getBindingResult().getFieldErrors().stream()
				.map(error -> new ErrorResponse.FieldError(error.getField(), error.getDefaultMessage()))
				.toList();
		return new ErrorResponse("VALIDATION_FAILED", "입력값을 확인해 주세요", fieldErrors);
	}

	@ExceptionHandler(Hw7MemberNotFoundException.class)
	@ResponseStatus(HttpStatus.NOT_FOUND)
	public ErrorResponse handleNotFound(Hw7MemberNotFoundException e) {
		return ErrorResponse.of("MEMBER_NOT_FOUND", e.getMessage());
	}

	@ExceptionHandler(Exception.class)
	@ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
	public ErrorResponse handleUnknown(Exception e) {
		return ErrorResponse.of("INTERNAL_ERROR", "서버에 문제가 생겼어요");
	}
}
