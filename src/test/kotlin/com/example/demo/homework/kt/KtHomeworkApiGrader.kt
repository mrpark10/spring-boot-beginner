package com.example.demo.homework.kt

import org.hamcrest.Matchers.contains
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Tag
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.get
import org.springframework.transaction.annotation.Transactional

@Tag("homework")
@DisplayName("코틀린 과제 — API")
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class KtHomeworkApiGrader(@Autowired val mockMvc: MockMvc) {

    @Test
    @DisplayName("8-1번: GET /kotlin/hw/books/cheap?max=26000")
    fun cheap() {
        mockMvc.get("/kotlin/hw/books/cheap") { param("max", "26000") }.andExpect {
            status { isOk() }
            jsonPath("$") { value(contains("객체지향의 사실과 오해", "데이터베이스 첫걸음")) }
        }
    }

    @Test
    @DisplayName("8-2번: GET /kotlin/hw/books/stats")
    fun stats() {
        mockMvc.get("/kotlin/hw/books/stats").andExpect {
            status { isOk() }
            jsonPath("$.count") { value(5) }
            jsonPath("$.totalStock") { value(9) }
            jsonPath("$.averagePrice") { value(27000) }
        }
    }

    @Test
    @DisplayName("8-3번: GET /kotlin/hw/books/{id}/title, 없으면 404")
    fun title() {
        mockMvc.get("/kotlin/hw/books/1/title").andExpect {
            status { isOk() }
            content { string("자바의 정석") }
        }
        mockMvc.get("/kotlin/hw/books/999/title").andExpect { status { isNotFound() } }
    }
}
