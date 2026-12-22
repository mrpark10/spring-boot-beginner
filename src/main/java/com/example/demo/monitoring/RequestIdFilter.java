package com.example.demo.monitoring;

import java.io.IOException;
import java.util.UUID;

import org.slf4j.MDC;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * ===== 모니터링과 로그 3장: 요청마다 번호표(requestId) 붙이기 =====
 *
 * MDC = 지금 스레드의 "로그 꼬리표" 보관함. 여기 넣은 값은 이 요청이 끝날 때까지
 * 모든 로그 줄에 자동으로 찍혀요 (로그 패턴의 %X{requestId}).
 *  - 클라이언트가 X-Request-Id 를 보내면 그대로 (앞 서버에서 받은 번호를 이어 쓰기)
 *  - 없으면 새로 만들기
 *  - 응답 헤더에도 돌려줘요 → 사용자가 "에러 났어요, 번호는 a1b2c3d4" 라고 알려 주면 로그에서 바로 찾기
 */
@Component
@Order(Ordered.HIGHEST_PRECEDENCE)       // 시큐리티 필터보다 먼저 — 그래야 인증 실패 로그에도 번호가 찍혀요
public class RequestIdFilter extends OncePerRequestFilter {

	public static final String HEADER = "X-Request-Id";
	public static final String MDC_KEY = "requestId";

	@Override
	protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
			throws ServletException, IOException {
		String requestId = request.getHeader(HEADER);
		if (requestId == null || requestId.isBlank() || requestId.length() > 64) {
			requestId = UUID.randomUUID().toString().substring(0, 8);
		}
		MDC.put(MDC_KEY, requestId);
		response.setHeader(HEADER, requestId);
		try {
			chain.doFilter(request, response);
		} finally {
			MDC.remove(MDC_KEY);         // ⭐ 꼭 지우기 — 스레드는 재사용돼서 다음 요청에 번호가 남아요
		}
	}
}
