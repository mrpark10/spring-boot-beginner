package com.example.demo.security;

import java.io.IOException;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.security.web.csrf.CsrfException;
import org.springframework.stereotype.Component;

import com.example.demo.lesson7.ErrorResponse;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import tools.jackson.databind.ObjectMapper;

/*
 * ===== 시큐리티 9장: 401 · 403 응답을 JSON 으로 =====
 *
 *   401 Unauthorized = "누구세요?"      로그인을 안 했거나, 비밀번호·토큰이 틀림
 *   403 Forbidden    = "당신은 안 돼요"  로그인은 했지만 권한이 없음
 *
 * 이 둘은 Controller 에 오기 "전에" 경비원(필터)이 막아요.
 * 그래서 7강의 @RestControllerAdvice 로는 못 잡고, 여기서 따로 처리해요.
 */
@Component
@RequiredArgsConstructor
public class SecurityErrorHandlers implements AuthenticationEntryPoint, AccessDeniedHandler {

	private final ObjectMapper objectMapper;

	/* 401: 로그인 필요 */
	@Override
	public void commence(HttpServletRequest request, HttpServletResponse response,
			AuthenticationException authException) throws IOException {
		write(response, HttpStatus.UNAUTHORIZED, ErrorResponse.of("UNAUTHORIZED", "로그인이 필요해요"));
	}

	/* 403: 권한 없음 */
	@Override
	public void handle(HttpServletRequest request, HttpServletResponse response,
			AccessDeniedException accessDeniedException) throws IOException {
		if (accessDeniedException instanceof CsrfException) {  // 10장: 세션 로그인인데 CSRF 토큰이 없을 때
			write(response, HttpStatus.FORBIDDEN, ErrorResponse.of("CSRF_TOKEN_MISSING", "CSRF 토큰이 없거나 틀렸어요"));
			return;
		}
		write(response, HttpStatus.FORBIDDEN, ErrorResponse.of("FORBIDDEN", "권한이 없어요"));
	}

	private void write(HttpServletResponse response, HttpStatus status, ErrorResponse body) throws IOException {
		response.setStatus(status.value());
		response.setContentType(MediaType.APPLICATION_JSON_VALUE);
		response.setCharacterEncoding("UTF-8");
		objectMapper.writeValue(response.getWriter(), body);
	}
}
