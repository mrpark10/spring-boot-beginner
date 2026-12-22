package com.example.demo.homework.monitoring;

import java.io.IOException;

import org.springframework.web.filter.OncePerRequestFilter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/*
 * ===== 모니터링과 로그 과제 =====  (모니터링과로그/ 각 장 연습문제)
 *
 * ▶ 채점: ./gradlew homework -Phw=monitoring
 *
 * 1번 (3장) 요청 헤더 X-Client-Id 의 값을 MDC 의 "clientId" 에 넣고 다음으로 넘기세요.
 *   - 헤더가 없거나 빈칸이면 "anonymous"
 *   - 요청이 끝나면 (예외가 나도!) MDC 에서 꼭 지우기
 *   (참고: com.example.demo.monitoring.RequestIdFilter)
 *   ※ 채점기가 직접 new 해서 쓰므로 @Component 는 안 붙여도 돼요
 */
public class HwClientIdFilter extends OncePerRequestFilter {

	public static final String MDC_KEY = "clientId";

	@Override
	protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
			throws ServletException, IOException {
		// TODO 1번
		chain.doFilter(request, response);
	}
}
