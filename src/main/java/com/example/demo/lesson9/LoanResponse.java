package com.example.demo.lesson9;

import java.time.LocalDate;

/*
 * 응답용 상자. 엔티티 대신 필요한 값만 평평하게(flat) 담아요.
 *   Loan → Member → ... 처럼 줄줄이 JSON 이 되는 걸 막아요.
 */
public record LoanResponse(Long id, Long memberId, String memberName, Long bookId, String bookTitle,
		LocalDate loanedAt, LocalDate dueDate, LocalDate returnedAt, boolean overdue) {

	public static LoanResponse from(Loan loan, LocalDate today) {
		return new LoanResponse(loan.getId(),
				loan.getMember().getId(), loan.getMember().getName(),
				loan.getBook().getId(), loan.getBook().getTitle(),
				loan.getLoanedAt(), loan.getDueDate(), loan.getReturnedAt(),
				loan.isOverdue(today));
	}
}
