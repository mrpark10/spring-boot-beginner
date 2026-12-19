package com.example.demo.security;

import java.nio.charset.StandardCharsets;
import java.util.List;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import com.nimbusds.jose.jwk.source.ImmutableSecret;

/*
 * ===== 스프링 시큐리티 과정: 보안 설정의 중심 =====
 *
 * 시큐리티는 Controller 앞에 "경비원 줄(필터 체인)" 을 세워요. (3장)
 *
 *   요청 → [경비원1: CORS] → [경비원2: CSRF] → [경비원3: 로그인 확인(Basic/JWT/세션)]
 *        → [경비원4: 권한 확인] → DispatcherServlet → Controller
 *
 * 이 프로젝트에는 경비원 줄이 두 개예요.
 *   ① securityChain : /security/**, /login, /logout  → 시큐리티 과정 실습용 (진짜 검사)
 *   ② openChain     : 나머지 전부(1~13강, 과제, DB 과정...)  → 모두 통과
 * 그래서 시큐리티를 추가해도 기존 강의 예제는 예전처럼 그대로 동작해요.
 */
@Configuration
@EnableMethodSecurity  // 6장: 메서드 위의 @PreAuthorize 를 켜요
@EnableConfigurationProperties(JwtProperties.class)
public class SecurityConfig {

	@Bean
	@Order(1)  // 먼저 검사하는 줄
	public SecurityFilterChain securityChain(HttpSecurity http, SecurityErrorHandlers errors) throws Exception {
		http
				// 이 줄이 맡을 주소
				.securityMatcher("/security/**", "/login", "/logout")

				// 4·6장: 주소별 출입 규칙 — 위에서부터 차례로 검사해요 (구체적인 것을 위에!)
				.authorizeHttpRequests(auth -> auth
						.requestMatchers("/security/public/**").permitAll()          // 누구나
						.requestMatchers("/security/auth/**").permitAll()            // 회원가입·토큰 발급은 로그인 전에 하니까
						.requestMatchers("/security/admin/**").hasRole("ADMIN")      // 관리자만 (ROLE_ADMIN)
						.requestMatchers(HttpMethod.GET, "/security/memos/**").hasAnyRole("USER", "ADMIN")
						.anyRequest().authenticated())                               // 나머지는 로그인만 하면

				// 5장: 로그인 방법 세 가지를 모두 켜 둬요
				.httpBasic(Customizer.withDefaults())                               // ① Authorization: Basic 아이디:비번
				.formLogin(form -> form.defaultSuccessUrl("/security/me", true))    // ② 브라우저 로그인 화면 + 세션 쿠키
				.oauth2ResourceServer(oauth -> oauth                                 // ③ Authorization: Bearer JWT토큰 (7장)
						.jwt(jwt -> jwt.jwtAuthenticationConverter(jwtAuthenticationConverter()))
						.authenticationEntryPoint(errors))
				.logout(logout -> logout.logoutSuccessUrl("/security/public/hello"))

				// 10장: CSRF — 쿠키(세션)로 로그인한 요청만 검사해요.
				//   Authorization 헤더로 로그인하는 요청(Basic/JWT)은 브라우저가 몰래 붙여 보낼 수 없어서 안전해요.
				.csrf(csrf -> csrf
						.ignoringRequestMatchers("/security/auth/**")
						.ignoringRequestMatchers(request -> request.getHeader("Authorization") != null))

				// 10장: CORS — 다른 주소(프론트엔드 개발 서버)에서 오는 요청 허용 목록
				.cors(Customizer.withDefaults())

				// 9장: 401 · 403 도 우리 JSON 모양으로
				//   authenticationEntryPoint(...) 로 "덮어쓰면" 기본 로그인 화면(/login)이 사라져요.
				//   그래서 "기본값으로 추가(defaultAuthenticationEntryPointFor)" 해요.
				.exceptionHandling(ex -> ex
						.defaultAuthenticationEntryPointFor(errors, request -> true)
						.accessDeniedHandler(errors));
		return http.build();
	}

	@Bean
	@Order(2)  // 나머지 모든 주소
	public SecurityFilterChain openChain(HttpSecurity http) throws Exception {
		http
				.authorizeHttpRequests(auth -> auth.anyRequest().permitAll())
				.csrf(csrf -> csrf.disable())  // 1~13강 예제는 로그인 없는 연습용 API 라서 꺼요
				.headers(headers -> headers.frameOptions(frame -> frame.sameOrigin()));  // /h2-console 화면이 보이게
		return http.build();
	}

	/* 4장: 비밀번호 암호화 도구. BCrypt = 일부러 느리게 + 소금(salt)을 쳐서 해커가 못 풀게 */
	@Bean
	public PasswordEncoder passwordEncoder() {
		return new BCryptPasswordEncoder();
	}

	/* 7장: 토큰 발급(/security/auth/token)에서 "이메일·비밀번호가 맞나?" 를 검사하는 담당 */
	@Bean
	public AuthenticationManager authenticationManager(UserDetailsService userDetailsService, PasswordEncoder passwordEncoder) {
		DaoAuthenticationProvider provider = new DaoAuthenticationProvider(userDetailsService);
		provider.setPasswordEncoder(passwordEncoder);
		return new ProviderManager(provider);
	}

	// ===== 7장: JWT 도장 찍기(Encoder) · 도장 확인(Decoder) =====
	// HS256 = 같은 비밀 열쇠 하나로 찍고 확인하는 방식 (서버 혼자 발급·검사할 때 간단)

	@Bean
	public SecretKey jwtSecretKey(JwtProperties properties) {
		byte[] bytes = properties.secret().getBytes(StandardCharsets.UTF_8);
		if (bytes.length < 32) {
			throw new IllegalStateException("security.jwt.secret 은 32글자 이상이어야 해요 (HS256)");
		}
		return new SecretKeySpec(bytes, "HmacSHA256");
	}

	@Bean
	public JwtEncoder jwtEncoder(SecretKey jwtSecretKey) {
		return new NimbusJwtEncoder(new ImmutableSecret<>(jwtSecretKey));
	}

	@Bean
	public JwtDecoder jwtDecoder(SecretKey jwtSecretKey) {
		return NimbusJwtDecoder.withSecretKey(jwtSecretKey).macAlgorithm(MacAlgorithm.HS256).build();
	}

	/* 토큰 안의 "roles": ["ADMIN"] → 스프링 권한 "ROLE_ADMIN" 으로 바꿔 주기 */
	private JwtAuthenticationConverter jwtAuthenticationConverter() {
		JwtGrantedAuthoritiesConverter authorities = new JwtGrantedAuthoritiesConverter();
		authorities.setAuthoritiesClaimName("roles");
		authorities.setAuthorityPrefix("ROLE_");
		JwtAuthenticationConverter converter = new JwtAuthenticationConverter();
		converter.setJwtGrantedAuthoritiesConverter(authorities);
		return converter;
	}

	/* 10장: CORS 허용 목록 — 프론트엔드 개발 서버(Vite 5173)에서 /security/** 를 부를 수 있게 */
	@Bean
	public CorsConfigurationSource corsConfigurationSource() {
		CorsConfiguration config = new CorsConfiguration();
		config.setAllowedOrigins(List.of("http://localhost:5173"));
		config.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE"));
		config.setAllowedHeaders(List.of("Authorization", "Content-Type"));
		config.setMaxAge(3600L);  // 사전 요청(preflight) 결과를 1시간 기억
		UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
		source.registerCorsConfiguration("/security/**", config);
		return source;
	}
}
