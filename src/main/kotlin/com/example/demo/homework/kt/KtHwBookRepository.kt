package com.example.demo.homework.kt

import com.example.demo.kotlinlesson.KtBook
import org.springframework.data.jpa.repository.JpaRepository

/* 코틀린 과제 8번 — 쿼리 메서드를 여기에 추가하세요 */
interface KtHwBookRepository : JpaRepository<KtBook, Long> {

    // TODO 8-1
}
