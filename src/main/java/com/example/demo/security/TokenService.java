package com.example.demo.security;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;

/*
 * ===== 시큐리티 7장: JWT 토큰 만들기 =====
 *
 * JWT = 서버가 도장을 찍어 준 "출입증". 점(.)으로 나뉜 3조각이에요.
 *
 *   eyJhbGciOiJIUzI1NiJ9 . eyJzdWIiOiJ1c2VyQGV4YW1wbGUuY29tIiwicm9sZXMiOlsiVVNFUiJdfQ . 3kS9x...
 *   └ ① 헤더(도장 종류) ┘   └ ② 내용(누구, 역할, 만료 시각) ──────────────────────┘   └ ③ 도장(서명) ┘
 *
 * ①② 는 암호화가 아니라 그냥 Base64 글자예요. 누구나 읽을 수 있어요! → 비밀번호 같은 건 절대 넣지 않기
 * ③ 도장은 비밀 열쇠가 있어야만 찍을 수 있어요. 내용을 한 글자라도 바꾸면 도장이 안 맞아서 401.
 */
@Service
@RequiredArgsConstructor
public class TokenService {

	private final JwtEncoder jwtEncoder;
	private final JwtProperties properties;

	public TokenResponse issue(Authentication authentication) {
		Instant now = Instant.now();
		Instant expiresAt = now.plus(properties.expiresMinutes(), ChronoUnit.MINUTES);
		List<String> roles = authentication.getAuthorities().stream()
				.map(GrantedAuthority::getAuthority)        // "ROLE_USER", "FACTOR_PASSWORD"
				.filter(name -> name.startsWith("ROLE_"))     // 역할만 골라요 (FACTOR_ 는 시큐리티 7 의 "어떤 방법으로 로그인했나" 표시)
				.map(name -> name.substring("ROLE_".length())) // "ROLE_USER" → "USER"
				.toList();

		JwtClaimsSet claims = JwtClaimsSet.builder()
				.issuer("gujeuk-library")              // iss: 누가 발급했나
				.subject(authentication.getName())     // sub: 누구의 출입증인가 (이메일)
				.issuedAt(now)                         // iat: 언제 발급
				.expiresAt(expiresAt)                  // exp: 언제까지 유효
				.claim("roles", roles)                 // 우리가 추가한 칸: 역할
				.build();
		JwsHeader header = JwsHeader.with(MacAlgorithm.HS256).build();
		String token = jwtEncoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();
		return new TokenResponse(token, "Bearer", properties.expiresMinutes() * 60);
	}
}
