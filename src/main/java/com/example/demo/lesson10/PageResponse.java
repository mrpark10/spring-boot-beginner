package com.example.demo.lesson10;

import java.util.List;
import java.util.function.Function;

import org.springframework.data.domain.Page;

/*
 * ===== 10강: 페이지 응답 상자 =====
 *
 * Page 객체를 그대로 JSON 으로 보내면 내부 정보가 잔뜩 나오고 모양도 버전마다 달라질 수 있어요.
 * 그래서 화면에 필요한 것만 골라 담아요.
 *
 * {
 *   "content": [ ...책 3권... ],
 *   "page": 0, "size": 3,
 *   "totalElements": 5, "totalPages": 2,
 *   "hasNext": true
 * }
 */
public record PageResponse<T>(List<T> content, int page, int size, long totalElements, int totalPages,
		boolean hasNext) {

	public static <E, T> PageResponse<T> of(Page<E> page, Function<E, T> mapper) {
		return new PageResponse<>(page.getContent().stream().map(mapper).toList(),
				page.getNumber(), page.getSize(), page.getTotalElements(), page.getTotalPages(),
				page.hasNext());
	}
}
