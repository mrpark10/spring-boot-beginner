package com.example.demo.lesson7;

/*
 * ===== 우리가 만든 예외 =====
 * "이미 가입한 이메일" 이라는 상황에 이름을 붙였어요.
 * ResponseStatusException 대신 이렇게 이름 있는 예외를 쓰면
 *   - Service 는 HTTP(404, 409 같은 숫자)를 몰라도 되고
 *   - 응답 모양은 GlobalExceptionHandler 한 곳에서 정해요.
 */
public class DuplicateEmailException extends RuntimeException {

	public DuplicateEmailException(String email) {
		super("이미 가입한 이메일이에요: " + email);
	}
}
