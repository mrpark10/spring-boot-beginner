package com.example.demo.lesson9;

import java.time.LocalDate;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.example.demo.lesson12.LibraryProperties;
import com.example.demo.lesson8.Book;
import com.example.demo.lesson8.BookJpaService;

import lombok.RequiredArgsConstructor;

/*
 * ===== 9강: 여러 테이블을 함께 바꾸는 Service =====
 *
 * 대출 한 건 = ① 대출 기록 INSERT + ② 책 재고 UPDATE
 * 둘 중 하나만 되면 큰일이에요! (기록은 있는데 재고는 그대로 → 유령 책 👻)
 * → @Transactional 로 묶어서 "둘 다 되거나, 둘 다 안 되거나"
 *
 * 대출 규칙:
 *   1. 재고가 0이면 못 빌려요                     → 409
 *   2. 한 사람은 최대 3권까지 (설정값, 12강)        → 409
 *   3. 대출 기간은 14일 (설정값, 12강)
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class LibraryService {

	private final MemberRepository memberRepository;
	private final LoanRepository loanRepository;
	private final BookJpaService bookJpaService;
	private final LibraryProperties properties;

	@Transactional
	public MemberResponse join(MemberRequest request) {
		if (memberRepository.existsByEmail(request.email())) {
			throw new ResponseStatusException(HttpStatus.CONFLICT, "이미 가입한 이메일이에요");
		}
		return MemberResponse.from(memberRepository.save(new Member(request.name(), request.email())));
	}

	@Transactional
	public LoanResponse borrow(LoanRequest request) {
		Member member = getMember(request.memberId());
		Book book = bookJpaService.getBook(request.bookId());

		long borrowing = loanRepository.countByMemberIdAndReturnedAtIsNull(member.getId());
		if (borrowing >= properties.maxLoansPerMember()) {
			throw new ResponseStatusException(HttpStatus.CONFLICT,
					"한 사람은 " + properties.maxLoansPerMember() + "권까지만 빌릴 수 있어요");
		}
		if (book.getStock() <= 0) {
			throw new ResponseStatusException(HttpStatus.CONFLICT, "'" + book.getTitle() + "' 은(는) 모두 대출 중이에요");
		}

		book.decreaseStock();  // UPDATE books SET stock = ... (변경 감지)
		LocalDate today = LocalDate.now();
		Loan loan = loanRepository.save(new Loan(member, book, today, properties.loanDays()));  // INSERT
		return LoanResponse.from(loan, today);
	}

	@Transactional
	public LoanResponse giveBack(Long loanId) {
		Loan loan = loanRepository.findById(loanId)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, loanId + "번 대출이 없어요"));
		if (loan.isReturned()) {
			throw new ResponseStatusException(HttpStatus.CONFLICT, "이미 반납한 대출이에요");
		}
		LocalDate today = LocalDate.now();
		loan.giveBack(today);  // returned_at 채우고 재고 +1 → UPDATE 2개
		return LoanResponse.from(loan, today);
	}

	public List<LoanResponse> findAll(boolean slow) {
		LocalDate today = LocalDate.now();
		List<Loan> loans = slow ? loanRepository.findAll() : loanRepository.findAllWithMemberAndBook();
		return loans.stream().map(loan -> LoanResponse.from(loan, today)).toList();
	}

	public List<LoanResponse> findByMember(Long memberId) {
		getMember(memberId);  // 없는 회원이면 404
		LocalDate today = LocalDate.now();
		return loanRepository.findByMemberIdWithBook(memberId).stream()
				.map(loan -> LoanResponse.from(loan, today))
				.toList();
	}

	public List<LoanResponse> findOverdue() {
		LocalDate today = LocalDate.now();
		return loanRepository.findOverdue(today).stream()
				.map(loan -> LoanResponse.from(loan, today))
				.toList();
	}

	private Member getMember(Long id) {
		return memberRepository.findById(id)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, id + "번 회원을 찾을 수 없어요"));
	}
}
