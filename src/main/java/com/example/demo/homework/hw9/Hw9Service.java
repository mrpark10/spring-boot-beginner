package com.example.demo.homework.hw9;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.demo.lesson9.LoanRepository;

import lombok.RequiredArgsConstructor;

/*
 * ===== 9강 과제 — 연관관계와 트랜잭션 =====  (강의/09-연관관계와트랜잭션.md 연습 문제)
 *
 * 9강의 Member · Loan 엔티티와 LoanRepository 를 그대로 써요.
 * 과제 파일: Hw9Service(이 파일) + Homework9Controller
 * 응답은 lesson9 의 LoanResponse.from(loan, 오늘날짜) 를 쓰면 편해요.
 *
 * ▶ 채점: ./gradlew homework -Phw=9
 *
 * ------------------------------------------------------------------
 * 1번. GET /hw9/books/{bookId}/loans — 그 책을 빌렸던 대출 목록 (List<LoanResponse>, id 순)
 *      N+1 이 없게! 채점기는 SQL 이 2번 이하로 나가는지도 세요.
 *      (힌트: LoanRepository 에 JOIN FETCH 쿼리 추가)
 * 2번. POST /hw9/loans/{id}/extend — 반납 기한을 7일 늘리고 LoanResponse 를 돌려줘요.
 *      없는 대출이면 404, 이미 반납했거나 연체 중이면 409.
 *      (힌트: lesson9 의 Loan 에 extend 메서드 추가 + @Transactional + 변경 감지)
 * 3번. (글로 답하기) 왜 Loan 의 member 를 Long memberId 대신 Member member 로 만들었을까요?
 *      반대로 Long memberId 가 더 나은 경우도 있을까요?
 *      답:
 * 4번. (글로 답하기) 아래 Controller 코드는 왜 에러가 날까요? (open-in-view=false)
 *      @GetMapping("/loans/{id}/member-name")
 *      public String memberName(@PathVariable Long id) {
 *          Loan loan = loanRepository.findById(id).orElseThrow();
 *          return loan.getMember().getName();
 *      }
 *      답:
 * ------------------------------------------------------------------
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class Hw9Service {

	private final LoanRepository loanRepository;

	// TODO 1번: findLoansOfBook(bookId)

	// TODO 2번: extend(loanId)  — 바꾸는 메서드엔 @Transactional

}
