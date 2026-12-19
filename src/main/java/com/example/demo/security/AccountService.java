package com.example.demo.security;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import lombok.RequiredArgsConstructor;

/*
 * ===== 시큐리티 4·6장: 계정 Service =====
 *
 * 회원가입에서 제일 중요한 한 줄:  passwordEncoder.encode(비밀번호)
 *   "user1234" → "$2a$10$N9qo8uLOickgx2ZMRZoMye..."  (같은 비밀번호도 매번 다른 암호문!)
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AccountService {

	private final UserAccountRepository userAccountRepository;
	private final PasswordEncoder passwordEncoder;

	@Transactional
	public UserResponse signUp(SignUpRequest request) {
		if (userAccountRepository.existsByEmail(request.email())) {
			throw new ResponseStatusException(HttpStatus.CONFLICT, "이미 가입한 이메일이에요");
		}
		String encoded = passwordEncoder.encode(request.password());  // 🔐 암호문으로 바꿔서 저장
		UserAccount saved = userAccountRepository.save(
				new UserAccount(request.email(), encoded, request.name(), Role.USER));  // 가입은 항상 USER
		return UserResponse.from(saved);
	}

	/* 6장: 주소 규칙(/security/admin/**) 말고 메서드에도 자물쇠를 한 번 더 — 이중 잠금 */
	@PreAuthorize("hasRole('ADMIN')")
	public List<UserResponse> findAll() {
		return userAccountRepository.findAll().stream().map(UserResponse::from).toList();
	}

	@Transactional
	@PreAuthorize("hasRole('ADMIN')")
	public UserResponse changeRole(Long id, Role role) {
		UserAccount account = userAccountRepository.findById(id)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, id + "번 계정이 없어요"));
		account.changeRole(role);
		return UserResponse.from(account);
	}
}
