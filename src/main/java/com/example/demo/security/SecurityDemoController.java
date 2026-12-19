package com.example.demo.security;

import java.util.List;
import java.util.Map;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/*
 * ===== 시큐리티 2·5·8장: 로그인 확인용 API =====
 *
 *   GET /security/public/hello → 누구나 200
 *   GET /security/me           → 로그인했으면 200 (내가 누구인지), 아니면 401
 *
 * Authentication = "지금 요청한 사람의 신분증". 경비원(필터)이 확인을 마치고
 * SecurityContext 라는 주머니에 넣어 둔 걸 스프링이 메서드 매개변수로 꺼내 줘요.
 */
@RestController
@RequestMapping("/security")
public class SecurityDemoController {

	public record MeResponse(String email, List<String> authorities, String loginType) {
	}

	@GetMapping("/public/hello")
	public Map<String, String> hello() {
		return Map.of("message", "누구나 볼 수 있는 페이지예요");
	}

	@GetMapping("/me")
	public MeResponse me(Authentication authentication) {
		List<String> authorities = authentication.getAuthorities().stream()
				.map(GrantedAuthority::getAuthority)
				.toList();
		// 어떤 방법으로 로그인했는지에 따라 신분증 종류가 달라요 (5장)
		String loginType = authentication instanceof JwtAuthenticationToken ? "JWT" : "PASSWORD";
		return new MeResponse(authentication.getName(), authorities, loginType);
	}
}
