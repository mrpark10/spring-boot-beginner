package com.example.demo.security;

import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;

/*
 * ===== 시큐리티 4장: "이 사람 누구예요?" 를 DB 에서 찾아 주는 담당 =====
 *
 * 로그인 요청이 오면 스프링 시큐리티가 이렇게 물어봐요.
 *   시큐리티: "chulsoo@example.com 이라는 사람 정보 주세요"
 *   우리 코드: (DB 에서 찾아서) "여기요. 암호문은 $2a$10$..., 역할은 USER 예요"
 *   시큐리티: (손님이 보낸 비밀번호를 BCrypt 로 검사) → 맞으면 로그인 성공!
 *
 * 비밀번호 비교는 우리가 하지 않아요. 시큐리티가 PasswordEncoder 로 해요.
 * 우리는 "정보를 찾아서 건네주기" 만 하면 돼요.
 */
@Service
@RequiredArgsConstructor
public class AccountUserDetailsService implements UserDetailsService {

	private final UserAccountRepository userAccountRepository;

	@Override
	public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
		UserAccount account = userAccountRepository.findByEmail(email)
				.orElseThrow(() -> new UsernameNotFoundException("없는 계정: " + email));
		return User.withUsername(account.getEmail())
				.password(account.getPassword())
				.roles(account.getRole().name())  // "ADMIN" → 권한 "ROLE_ADMIN"
				.build();
	}
}
