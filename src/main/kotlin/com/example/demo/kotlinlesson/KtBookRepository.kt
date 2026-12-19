package com.example.demo.kotlinlesson

import org.springframework.data.jpa.repository.JpaRepository

/* 코틀린 11장: 인터페이스만 쓰면 끝 — 8강과 똑같아요 */
interface KtBookRepository : JpaRepository<KtBook, Long> {

    fun findByTitleContainingOrderById(keyword: String): List<KtBook>
}
