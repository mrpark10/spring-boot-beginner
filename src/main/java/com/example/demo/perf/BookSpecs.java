package com.example.demo.perf;

import org.springframework.data.jpa.domain.Specification;

import com.example.demo.lesson8.Book;

/*
 * ===== 테스트와 JPA 성능 9장: 동적 검색 — 조건을 레고처럼 조립 =====
 *
 * 검색 조건이 있을 수도, 없을 수도 있을 때 (제목? 가격 범위? 재고 있는 것만?)
 * 쿼리 메서드로 다 만들면 findByTitleContainingAndPriceBetweenAndStockGreaterThan ... 조합이 폭발해요.
 * Specification = WHERE 조건 한 조각. and() 로 이어 붙여요. 값이 없으면 null 을 돌려주면 "조건 없음".
 */
public final class BookSpecs {

	private BookSpecs() {
	}

	public static Specification<Book> titleContains(String keyword) {
		return (root, query, cb) -> keyword == null || keyword.isBlank()
				? null
				: cb.like(root.get("title"), "%" + keyword + "%");
	}

	public static Specification<Book> priceBetween(Integer min, Integer max) {
		return (root, query, cb) -> {
			if (min == null && max == null) {
				return null;
			}
			if (min == null) {
				return cb.lessThanOrEqualTo(root.get("price"), max);
			}
			if (max == null) {
				return cb.greaterThanOrEqualTo(root.get("price"), min);
			}
			return cb.between(root.get("price"), min, max);
		};
	}

	public static Specification<Book> inStock(Boolean onlyInStock) {
		return (root, query, cb) -> Boolean.TRUE.equals(onlyInStock) ? cb.greaterThan(root.get("stock"), 0) : null;
	}
}
