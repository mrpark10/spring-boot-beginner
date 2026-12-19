package com.example.demo.homework.hw12;

/*
 * ===== 12강 과제 — 설정 · 프로필 · 로그 =====  (강의/12-설정프로필로그.md 연습 문제)
 *
 * 12강 과제는 새 API 를 만드는 게 아니라 "이미 있는 설정 파일과 코드" 를 고치는 문제예요.
 * 그래서 이 파일은 문제지 역할만 해요. (코드는 안 써도 돼요)
 *
 * ▶ 채점: ./gradlew homework -Phw=12
 *
 * ------------------------------------------------------------------
 * 1번. application.properties 에 library.late-fee-per-day=100 (연체료, 하루 100원)을 추가하고,
 *      lesson12/LibraryProperties 로 읽어서 GET /lesson12/info 의 library 안에
 *      "lateFeePerDay": 100 이 보이게 하세요.
 * 2번. local 프로필을 만들어서 (src/main/resources/application-local.properties)
 *      이 프로필일 때만 대출 기간(library.loan-days)을 1일로 바꾸세요.
 *      확인: --spring.profiles.active=local 로 켜고 GET /lesson12/info → loanDays 1
 * 3번. lesson9/LibraryService 에 로그를 남기세요. (@Slf4j)
 *      대출 성공 → INFO 로그,  재고가 없어서 실패 → WARN 로그.  둘 다 회원 id 와 책 id 를 넣어서!
 *      예) log.info("대출 성공: 회원={}, 책={}", member.getId(), book.getId());
 * 4번. (글로 답하기) 다음 중 Git 에 올려도 되는 것은?
 *      ① application-prod.properties (${DB_PASSWORD} 사용) ② .env ③ .env.example
 *      ④ library-key.pem ⑤ deploy/app.env.example
 *      답:
 * ------------------------------------------------------------------
 */
final class Homework12 {

	private Homework12() {
	}
}
