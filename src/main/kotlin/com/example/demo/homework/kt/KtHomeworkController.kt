package com.example.demo.homework.kt

import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

/*
 * ===== 코틀린 과제 8번 (10·11장) — 코틀린으로 API 만들기 =====
 *
 * 11장의 KtBook 엔티티(books 테이블)를 써요. 처음 데이터 5권 (자바의 정석 30000 · 스프링 부트 입문 28000 ·
 * 데이터베이스 첫걸음 25000 · AWS 시작하기 32000 · 객체지향의 사실과 오해 20000)
 *
 * 8-1. GET /kotlin/hw/books/cheap?max=26000 → max 원 이하인 책 제목 목록, 싼 순서
 *      → ["객체지향의 사실과 오해", "데이터베이스 첫걸음"]
 *      KtHwBookRepository 에 쿼리 메서드를 추가해서 쓰세요.
 * 8-2. GET /kotlin/hw/books/stats → {"count": 5, "totalStock": 9, "averagePrice": 27000}
 *      (data class 를 만들어서 돌려주세요. averagePrice 는 Int, 소수점 버림)
 * 8-3. GET /kotlin/hw/books/{id}/title → 책 제목 글자 그대로, 없으면 404
 *      (힌트: findByIdOrNull(id) ?: throw ResponseStatusException(HttpStatus.NOT_FOUND))
 */
@RestController
@RequestMapping("/kotlin/hw/books")
class KtHomeworkController(private val repository: KtHwBookRepository) {

    // TODO 8-1

    // TODO 8-2

    // TODO 8-3
}
