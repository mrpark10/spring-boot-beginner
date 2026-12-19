package com.example.demo.homework.hw10;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.demo.lesson8.Book;

/*
 * ===== 10강 과제 — 페이징 · 정렬 · 검색 =====  (강의/10-페이징정렬검색.md 연습 문제)
 *
 * 과제 파일: Hw10BookRepository(이 파일) + Homework10Controller
 * 응답은 lesson10 의 PageResponse.of(page, BookResponse::from) 를 쓰면 편해요.
 * (10강 예제처럼 Controller 가 Repository 를 바로 불러도 돼요)
 *
 * ▶ 채점: ./gradlew homework -Phw=10
 *
 * ------------------------------------------------------------------
 * 1번. GET /hw10/books?page=0&size=5 → PageResponse
 *      "가격 내림차순, 가격이 같으면 id 오름차순" 으로 정렬해서 같은 가격이어도 순서가 늘 같게!
 *      (힌트: Sort.by(Sort.Order.desc("price"), Sort.Order.asc("id")))
 * 2번. GET /hw10/books/available?page=0&size=5 → 재고가 있는 책만 PageResponse 로
 * 3번. (글로 답하기) 책이 23권, size=5 일 때 totalPages 는? page=4 에는 몇 권? page=5 는?
 *      답:
 * 4번. GET /hw10/books/after?lastId=2&size=2 → id 가 2보다 큰 책 2권 (id 순, List<BookResponse>)
 *      쿼리 메서드 하나로 만들어 보세요. (커서 방식)
 * ------------------------------------------------------------------
 */
public interface Hw10BookRepository extends JpaRepository<Book, Long> {

	// TODO 2번, 4번 쿼리 메서드

}
