package com.example.demo.homework.perf;

import java.util.ArrayList;
import java.util.List;

import org.springframework.data.domain.Slice;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.demo.lesson8.Book;
import com.example.demo.lesson9.Loan;

import lombok.RequiredArgsConstructor;

/*
 * ===== 테스트와 JPA 성능 과제 1~4번 =====  (문제 설명은 HwLoanRepository · HwBookRepository 맨 위에도 있어요)
 *
 * 채점기가 QueryCounter 로 SQL 개수를 세요!
 */
@Service
@RequiredArgsConstructor
public class HwPerfHomework {

	private final HwLoanRepository hwLoanRepository;
	private final HwBookRepository hwBookRepository;

	/**
	 * 1번 (7장) "회원이름 - 책제목" 목록 (대출 id 순)
	 *   지금은 findAll 후 하나씩 getMember()/getBook() → N+1 😱
	 *   → HwLoanRepository 에 JOIN FETCH 메서드를 만들어서 SQL 1번으로
	 */
	@Transactional(readOnly = true)
	public List<String> loanLines() {
		List<String> lines = new ArrayList<>();
		for (Loan loan : hwLoanRepository.findAll(Sort.by("id"))) {          // TODO 1번: 이 줄을 바꾸기
			lines.add(loan.getMember().getName() + " - " + loan.getBook().getTitle());
		}
		return lines;
	}

	/**
	 * 2번 (9장) 동적 검색 — 조건이 null 이면 그 조건은 무시
	 *   keyword : 제목 "또는" 저자에 들어 있으면
	 *   maxPrice: 그 가격 이하
	 *   결과는 가격 싼 순
	 *   예) search("스프링", null) → [스프링 부트 입문],  search(null, 25000) → [객체지향..., 데이터베이스 첫걸음]
	 *   (힌트: HwBookSpecs 의 두 메서드를 채우고 Specification.allOf(...) + hwBookRepository.findAll(spec, Sort.by("price")))
	 */
	@Transactional(readOnly = true)
	public List<String> search(String keyword, Integer maxPrice) {
		throw new UnsupportedOperationException("TODO 2번");
	}

	/**
	 * 3번 (8장) 모든 책 재고를 amount 만큼 늘리고 바뀐 책 수를 돌려주기 — UPDATE 1번으로!
	 *   (HwBookRepository.addStockToAll 을 만들어서 부르기)
	 */
	@Transactional
	public int restockAll(int amount) {
		throw new UnsupportedOperationException("TODO 3번");
	}

	/**
	 * 4번 (8장) 가격 비싼 순 첫 페이지의 책 제목들 (size 권) + 다음 페이지가 있나
	 *   COUNT 쿼리 없이 SQL 1번! → Page 대신 Slice
	 *   (힌트: hwBookRepository.findSliceBy(PageRequest.of(0, size, Sort.by(Sort.Direction.DESC, "price"))).map(Book::getTitle))
	 */
	@Transactional(readOnly = true)
	public Slice<String> expensiveFirstPage(int size) {
		throw new UnsupportedOperationException("TODO 4번");
	}

	/* 2번에서 쓰는 조건 조각들 — 값이 null(또는 빈칸)이면 null 을 돌려주면 "조건 없음" */
	public static final class HwBookSpecs {

		private HwBookSpecs() {
		}

		/** 제목 또는 저자에 keyword 포함 (힌트: cb.or(cb.like(...), cb.like(...))) */
		public static Specification<Book> titleOrAuthorContains(String keyword) {
			throw new UnsupportedOperationException("TODO 2번");
		}

		/** 가격이 maxPrice 이하 */
		public static Specification<Book> priceAtMost(Integer maxPrice) {
			throw new UnsupportedOperationException("TODO 2번");
		}
	}
}
