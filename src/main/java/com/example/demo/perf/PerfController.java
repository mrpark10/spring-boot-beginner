package com.example.demo.perf;

import java.util.List;
import java.util.Map;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Slice;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.demo.lesson8.BookResponse;
import com.example.demo.perf.PerfService.Measured;

import lombok.RequiredArgsConstructor;

/*
 * ===== 테스트와 JPA 성능 실험 API — 결과 + "SQL 몇 번, 몇 ms" =====
 *
 *   POST /perf/seed?members=20&loansPerMember=3     실험 데이터 만들기
 *   GET  /perf/loans?mode=naive|fetch|graph|dto     7장 N+1
 *   GET  /perf/books/page?page=0&size=2 · /slice    8장 COUNT 쿼리 차이
 *   POST /perf/books/raise-prices?mode=loop|bulk&percent=10   8장 벌크 수정
 *   POST /perf/members/insert?mode=jpa|jdbc&count=1000        8장 대량 INSERT
 *   GET  /perf/books/search?keyword=&min=&max=&inStock=       9장 동적 검색
 */
@RestController
@RequestMapping("/perf")
@RequiredArgsConstructor
public class PerfController {

	private final PerfService perfService;

	@PostMapping("/seed")
	public Map<String, Object> seed(@RequestParam(defaultValue = "20") int members,
			@RequestParam(defaultValue = "3") int loansPerMember) {
		return Map.of("createdLoans", perfService.seed(members, loansPerMember));
	}

	/* 목록은 길어서 앞 3줄만 보여 줘요 */
	@GetMapping("/loans")
	public Map<String, Object> loans(@RequestParam String mode) {
		Measured<List<LoanRow>> m = perfService.loans(mode);
		return Map.of("mode", m.mode(), "queries", m.queries(), "millis", m.millis(),
				"rows", m.result().size(), "first", m.result().stream().limit(3).toList());
	}

	@GetMapping("/books/page")
	public Map<String, Object> page(@RequestParam int page, @RequestParam int size) {
		Measured<Page<BookResponse>> m = perfService.page(page, size);
		return Map.of("queries", m.queries(), "content", m.result().getContent().size(),
				"totalElements", m.result().getTotalElements(), "hasNext", m.result().hasNext());
	}

	@GetMapping("/books/slice")
	public Map<String, Object> slice(@RequestParam int page, @RequestParam int size) {
		Measured<Slice<BookResponse>> m = perfService.slice(page, size);
		return Map.of("queries", m.queries(), "content", m.result().getContent().size(), "hasNext", m.result().hasNext());
	}

	@PostMapping("/books/raise-prices")
	public Measured<Integer> raisePrices(@RequestParam String mode, @RequestParam int percent) {
		return perfService.raisePrices(mode, percent);
	}

	@PostMapping("/members/insert")
	public Measured<Integer> insert(@RequestParam String mode, @RequestParam int count) {
		return perfService.insertMembers(mode, count);
	}

	@GetMapping("/books/search")
	public Measured<List<BookResponse>> search(@RequestParam(required = false) String keyword,
			@RequestParam(required = false) Integer min, @RequestParam(required = false) Integer max,
			@RequestParam(required = false) Boolean inStock) {
		return perfService.search(keyword, min, max, inStock);
	}
}
