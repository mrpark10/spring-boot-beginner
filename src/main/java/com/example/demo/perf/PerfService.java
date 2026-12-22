package com.example.demo.perf;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Slice;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.demo.lesson8.Book;
import com.example.demo.lesson8.BookJpaRepository;
import com.example.demo.lesson8.BookResponse;
import com.example.demo.lesson9.Loan;
import com.example.demo.lesson9.Member;
import com.example.demo.lesson9.MemberRepository;

import lombok.RequiredArgsConstructor;

/*
 * ===== 테스트와 JPA 성능 7~9장 실험실 =====
 * 각 메서드는 "결과 + SQL 개수 + 걸린 시간" 을 같이 돌려줘서 방법끼리 비교할 수 있게 했어요.
 */
@Service
@RequiredArgsConstructor
public class PerfService {

	private final PerfLoanRepository loanRepository;
	private final PerfBookRepository perfBookRepository;
	private final BookJpaRepository bookJpaRepository;
	private final MemberRepository memberRepository;
	private final JdbcTemplate jdbcTemplate;

	public record Measured<T>(String mode, int queries, long millis, T result) {
	}

	/** 결과와 함께 SQL 개수·시간을 재요 */
	static <T> Measured<T> measure(String mode, Supplier<T> action) {
		QueryCounter.start();
		long start = System.nanoTime();
		T result = action.get();
		return new Measured<>(mode, QueryCounter.count(), (System.nanoTime() - start) / 1_000_000, result);
	}

	/* 실험용 데이터: 회원 members 명이 각각 책 loansPerMember 권씩 빌림 */
	@Transactional
	public int seed(int members, int loansPerMember) {
		List<Book> books = bookJpaRepository.findAll();
		int created = 0;
		for (int i = 0; i < members; i++) {
			Member member = memberRepository.save(new Member("실험회원" + i, "perf" + System.nanoTime() + "_" + i + "@example.com"));
			for (int j = 0; j < loansPerMember; j++) {
				loanRepository.save(new Loan(member, books.get((i + j) % books.size()), LocalDate.of(2026, 12, 1), 14));
				created++;
			}
		}
		return created;
	}

	/* ===== 7장: N+1 ===== */
	@Transactional(readOnly = true)
	public Measured<List<LoanRow>> loans(String mode) {
		return measure(mode, () -> switch (mode) {
			case "naive" -> toRows(loanRepository.findAll(Sort.by("id")));   // 😱 N+1
			case "fetch" -> toRows(loanRepository.findAllFetchJoin());
			case "graph" -> toRows(loanRepository.findAllWithGraph());
			case "dto" -> loanRepository.findRows();
			default -> throw new IllegalArgumentException("mode: naive, fetch, graph, dto");
		});
	}

	private static List<LoanRow> toRows(List<Loan> loans) {
		List<LoanRow> rows = new ArrayList<>();
		for (Loan loan : loans) {
			// getMember().getName() 을 처음 부르는 순간 (LAZY 라서) SELECT 가 나가요
			rows.add(new LoanRow(loan.getId(), loan.getMember().getName(), loan.getBook().getTitle(), loan.getDueDate()));
		}
		return rows;
	}

	/* ===== 8장: Page vs Slice ===== */
	@Transactional(readOnly = true)
	public Measured<Page<BookResponse>> page(int page, int size) {
		return measure("page", () -> perfBookRepository.findAll(PageRequest.of(page, size, Sort.by("id"))).map(BookResponse::from));
	}

	@Transactional(readOnly = true)
	public Measured<Slice<BookResponse>> slice(int page, int size) {
		return measure("slice", () -> perfBookRepository.findSliceBy(PageRequest.of(page, size, Sort.by("id"))).map(BookResponse::from));
	}

	/* ===== 8장: 하나씩 수정 vs 벌크 UPDATE ===== */
	@Transactional
	public Measured<Integer> raisePrices(String mode, int percent) {
		return measure(mode, () -> {
			if (mode.equals("bulk")) {
				return perfBookRepository.raisePrices(percent);            // UPDATE 1번
			}
			List<Book> books = bookJpaRepository.findAll();               // SELECT 1번
			books.forEach(b -> b.changeInfo(null, null, b.getPrice() + b.getPrice() * percent / 100));
			bookJpaRepository.flush();                                    // UPDATE N번 (변경 감지)
			return books.size();
		});
	}

	/* ===== 8장: 대량 INSERT — JPA saveAll vs JDBC batch ===== */
	@Transactional
	public Measured<Integer> insertMembers(String mode, int count) {
		String prefix = "bulk" + System.nanoTime() + "_";
		return measure(mode, () -> {
			if (mode.equals("jdbc")) {
				List<Object[]> args = new ArrayList<>();
				for (int i = 0; i < count; i++) {
					args.add(new Object[] {"대량회원" + i, prefix + i + "@example.com"});
				}
				jdbcTemplate.batchUpdate("INSERT INTO members (name, email) VALUES (?, ?)", args);
				return count;
			}
			List<Member> members = new ArrayList<>();
			for (int i = 0; i < count; i++) {
				members.add(new Member("대량회원" + i, prefix + i + "@example.com"));
			}
			memberRepository.saveAll(members);        // IDENTITY 라서 한 줄씩 INSERT
			memberRepository.flush();
			return count;
		});
	}

	/* ===== 9장: 동적 검색 ===== */
	@Transactional(readOnly = true)
	public Measured<List<BookResponse>> search(String keyword, Integer min, Integer max, Boolean inStock) {
		Specification<Book> spec = Specification.allOf(
				BookSpecs.titleContains(keyword),
				BookSpecs.priceBetween(min, max),
				BookSpecs.inStock(inStock));
		return measure("spec", () -> perfBookRepository.findAll(spec, Sort.by("id")).stream().map(BookResponse::from).toList());
	}
}
