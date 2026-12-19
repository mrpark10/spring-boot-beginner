package com.example.demo.security;

/*
 * ===== 시큐리티 6장: 역할(Role) =====
 *
 * 스프링 시큐리티는 권한을 "글자" 로 다뤄요.
 *   역할 USER  → 권한 이름 "ROLE_USER"
 *   역할 ADMIN → 권한 이름 "ROLE_ADMIN"
 * hasRole("ADMIN") 이라고 쓰면 스프링이 앞에 "ROLE_" 을 붙여서 찾아요.
 */
public enum Role {
	USER, ADMIN
}
