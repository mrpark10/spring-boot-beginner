package com.example.demo.homework.hw7;

/* 7강 과제 — "그런 회원 없어요" 라는 이름 있는 예외 */
public class Hw7MemberNotFoundException extends RuntimeException {

	public Hw7MemberNotFoundException(Long id) {
		super(id + "번 회원을 찾을 수 없어요");
	}
}
