package com.example.demo.security;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

/*
 * ===== 시큐리티 4장: 로그인 계정 엔티티 (users 테이블) =====
 *
 * 9강의 Member(도서관 회원)와 따로 만든 이유:
 *   Member  = "도서관 업무" 정보 (대출 등)
 *   UserAccount = "로그인" 정보 (이메일, 비밀번호 암호문, 역할)
 * 실무에서도 로그인 계정과 업무 정보를 나누는 경우가 많아요.
 *
 * ⚠️ password 칸에는 BCrypt 암호문만! (예: $2a$10$Xy...  60글자)
 */
@Entity
@Table(name = "users")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class UserAccount {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(nullable = false, unique = true, length = 100)
	private String email;

	@Column(nullable = false, length = 100)
	private String password;  // 암호문

	@Column(nullable = false, length = 50)
	private String name;

	@Enumerated(EnumType.STRING)  // DB 에 0, 1 대신 "USER", "ADMIN" 글자로 저장 (순서가 바뀌어도 안전)
	@Column(nullable = false, length = 20)
	private Role role;

	@Column(nullable = false, updatable = false)
	private LocalDateTime createdAt;

	public UserAccount(String email, String encodedPassword, String name, Role role) {
		this.email = email;
		this.password = encodedPassword;
		this.name = name;
		this.role = role;
		this.createdAt = LocalDateTime.now();
	}

	/* 과제용: 새 비밀번호(암호문)로 바꾸기 */
	public void changePassword(String encodedPassword) {
		this.password = encodedPassword;
	}

	public void changeRole(Role role) {
		this.role = role;
	}
}
