package com.example.demo.security;

import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;

/*
 * ===== 연습용 계정 두 개 (내 컴퓨터에서만!) =====
 *
 *   user@example.com  / user1234   (USER)
 *   admin@example.com / admin1234  (ADMIN)
 *
 * @Profile("!prod") : prod 프로필(AWS)에서는 만들지 않아요.
 *   비밀번호가 GitHub 에 공개된 관리자 계정이 운영 서버에 있으면 큰일이니까요!
 * SQL 파일 대신 코드로 만드는 이유: 비밀번호를 PasswordEncoder 로 암호화해서 넣으려고요.
 */
@Configuration
@Profile("!prod")
public class DemoAccounts {

	@Bean
	public ApplicationRunner createDemoAccounts(UserAccountRepository repository, PasswordEncoder passwordEncoder) {
		return args -> {
			if (!repository.existsByEmail("user@example.com")) {
				repository.save(new UserAccount("user@example.com", passwordEncoder.encode("user1234"), "연습유저", Role.USER));
			}
			if (!repository.existsByEmail("admin@example.com")) {
				repository.save(new UserAccount("admin@example.com", passwordEncoder.encode("admin1234"), "관리자", Role.ADMIN));
			}
		};
	}
}
