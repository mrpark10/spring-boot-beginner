package com.example.demo.lesson7;

public class MemberNotFoundException extends RuntimeException {

	public MemberNotFoundException(Long id) {
		super(id + "번 회원을 찾을 수 없어요");
	}
}
