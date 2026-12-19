package com.example.demo.security;

/* 응답에는 비밀번호(암호문 포함)를 절대 넣지 않아요! */
public record UserResponse(Long id, String email, String name, Role role) {

	public static UserResponse from(UserAccount account) {
		return new UserResponse(account.getId(), account.getEmail(), account.getName(), account.getRole());
	}
}
