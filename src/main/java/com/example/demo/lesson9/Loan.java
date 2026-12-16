package com.example.demo.lesson9;

import java.time.LocalDate;

import com.example.demo.lesson8.Book;

import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

/*
 * ===== 9강: 연관관계 — 대출은 "회원" 과 "책" 을 가리켜요 =====
 *
 *   DB (loans 테이블)                       자바 (Loan 객체)
 *   member_id = 1  (숫자만 저장)      →      loan.getMember()  → Member 객체 통째로!
 *   book_id   = 3                    →      loan.getBook()    → Book 객체 통째로!
 *
 * @ManyToOne : 대출 여러 개(Many)가 회원 한 명(One)을 가리킴 = N:1
 *   "철수" 는 대출을 여러 번 할 수 있지만, 대출 한 건의 주인은 한 명이죠.
 *
 * @JoinColumn(name = "member_id") : 어느 칸(외래키)으로 연결되는지
 *
 * fetch = FetchType.LAZY : ⭐ 실무 필수!
 *   Loan 을 꺼낼 때 Member 는 "필요할 때(getMember().getName() 할 때)" 꺼내요.
 *   안 쓰면 SELECT 를 아예 안 해서 빨라요.
 *   (대신 N+1 문제가 생길 수 있어요 → LoanRepository 의 join fetch 참고)
 */
@Entity
@Table(name = "loans")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Loan {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "member_id")
	private Member member;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "book_id")
	private Book book;

	private LocalDate loanedAt;

	private LocalDate dueDate;

	private LocalDate returnedAt;  // 아직 안 돌려줬으면 null

	public Loan(Member member, Book book, LocalDate loanedAt, int loanDays) {
		this.member = member;
		this.book = book;
		this.loanedAt = loanedAt;
		this.dueDate = loanedAt.plusDays(loanDays);
	}

	public boolean isReturned() {
		return returnedAt != null;
	}

	public boolean isOverdue(LocalDate today) {
		return !isReturned() && today.isAfter(dueDate);
	}

	public void giveBack(LocalDate today) {
		if (isReturned()) {
			throw new IllegalStateException("이미 반납한 대출이에요");
		}
		this.returnedAt = today;
		book.increaseStock();
	}
}
