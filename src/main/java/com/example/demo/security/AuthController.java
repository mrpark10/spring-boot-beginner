package com.example.demo.security;

import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

/*
 * ===== 시큐리티 4·7장: 회원가입 · 토큰 발급 (로그인 안 해도 부를 수 있는 주소) =====
 *
 *   POST /security/auth/signup  {"email", "password", "name"}  → 201 가입 완료
 *   POST /security/auth/token   {"email", "password"}          → 200 {"accessToken": "eyJ...", ...}
 *
 * 받은 토큰은 이후 요청마다 헤더에 붙여요:  Authorization: Bearer eyJ...
 */
@RestController
@RequestMapping("/security/auth")
@RequiredArgsConstructor
public class AuthController {

	private final AccountService accountService;
	private final AuthenticationManager authenticationManager;
	private final TokenService tokenService;

	@PostMapping("/signup")
	@ResponseStatus(HttpStatus.CREATED)
	public UserResponse signUp(@Valid @RequestBody SignUpRequest request) {
		return accountService.signUp(request);
	}

	@PostMapping("/token")
	public TokenResponse token(@Valid @RequestBody LoginRequest request) {
		// 이메일·비밀번호가 틀리면 여기서 AuthenticationException → 경비원이 401 로 바꿔요
		Authentication authentication = authenticationManager.authenticate(
				UsernamePasswordAuthenticationToken.unauthenticated(request.email(), request.password()));
		return tokenService.issue(authentication);
	}
}
