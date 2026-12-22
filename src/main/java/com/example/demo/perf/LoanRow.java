package com.example.demo.perf;

import java.time.LocalDate;

/* 7장: 목록 화면에 필요한 칸만 담은 DTO (JPQL 의 SELECT new 로 바로 만들어요) */
public record LoanRow(Long loanId, String memberName, String bookTitle, LocalDate dueDate) {
}
