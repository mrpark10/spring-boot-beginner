package com.example.demo.homework.hw8;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.demo.lesson8.Book;

/*
 * ===== 8강 과제 — 데이터베이스 연결 JPA =====  (강의/08-데이터베이스연결JPA.md 연습 문제)
 *
 * 8강의 Book 엔티티(books 테이블)를 그대로 써요. 처음 데이터 5권:
 *   자바의 정석(남궁성, 30000, 재고3) · 스프링 부트 입문(김스프링, 28000, 2) · 데이터베이스 첫걸음(이디비, 25000, 1)
 *   AWS 시작하기(박클라우드, 32000, 2) · 객체지향의 사실과 오해(조영호, 20000, 1)
 *
 * 과제 파일: Hw8BookRepository(이 파일) → Hw8BookService → Homework8Controller
 * ▶ 채점: ./gradlew homework -Phw=8
 *
 * ------------------------------------------------------------------
 * 1번. 이 Repository 에 쿼리 메서드를 추가하고, Service · Controller 를 거쳐 API 로 열어 주세요.
 *      ① 저자 이름에 키워드가 들어간 책  → GET /hw8/books/author?keyword=스프링
 *      ② 재고가 0 인 책                  → GET /hw8/books/sold-out
 *      ③ 가장 비싼 책 3권 (비싼 순)       → GET /hw8/books/top3
 *      응답은 List<BookResponse> (lesson8 의 BookResponse.from 사용)
 * 2번. (글로 답하기) 책에 isbn (13자리 글자, 겹치면 안 됨, 없어도 됨) 칸을 추가하려면 어떤 파일들을 고쳐야 할까요?
 *      답:
 * 3번. GET /hw8/books/available?min=10000&max=30000
 *      재고가 있고 가격이 min~max 인 책. BookJpaRepository 의 findAvailableInPriceRange 를 써도 되고
 *      여기 새로 만들어도 돼요. 꼭 Service 를 거쳐서!
 * 4번. (글로 답하기) 아래 코드에서 가격이 DB 에 반영될까요? 이유는?
 *      public void discount(Long id) {               // @Transactional 없음
 *          Book book = bookJpaRepository.findById(id).orElseThrow();
 *          book.changeInfo(null, null, 1000);
 *      }
 *      답:
 * ------------------------------------------------------------------
 */
public interface Hw8BookRepository extends JpaRepository<Book, Long> {

	// TODO 1번 ① ② ③ 쿼리 메서드

}
