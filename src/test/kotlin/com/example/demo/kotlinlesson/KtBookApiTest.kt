package com.example.demo.kotlinlesson

import org.assertj.core.api.Assertions.assertThat
import org.hamcrest.Matchers.contains
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc
import org.springframework.http.MediaType
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.delete
import org.springframework.test.web.servlet.get
import org.springframework.test.web.servlet.patch
import org.springframework.test.web.servlet.post
import org.springframework.transaction.annotation.Transactional

/*
 * ===== 코틀린 11장: 코틀린으로 쓴 테스트 =====
 *
 * 스프링은 코틀린용 MockMvc DSL 을 줘요:  mockMvc.get("/주소") { ... }.andExpect { status { isOk() } }
 * 테스트 이름은 `백틱` 으로 감싸면 띄어쓰기까지 쓸 수 있어요.
 */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class KtBookApiTest(@Autowired val mockMvc: MockMvc) {

    @Test
    fun `안녕 인사 - 이름이 없으면 손님`() {
        mockMvc.get("/kotlin/hello").andExpect { content { string("안녕하세요, 손님!") } }
        mockMvc.get("/kotlin/hello") { param("name", "영희") }.andExpect { content { string("안녕하세요, 영희님!") } }
        mockMvc.get("/kotlin/users/철수").andExpect { jsonPath("$.length") { value(2) } }
    }

    @Test
    fun `책 목록과 검색`() {
        mockMvc.get("/kotlin/books").andExpect {
            status { isOk() }
            jsonPath("$.length()") { value(5) }
        }
        mockMvc.get("/kotlin/books") { param("keyword", "자바") }.andExpect {
            jsonPath("$[*].title") { value(contains("자바의 정석")) }
        }
    }

    @Test
    fun `책 만들기 - 기본값과 검증`() {
        mockMvc.post("/kotlin/books") {
            contentType = MediaType.APPLICATION_JSON
            content = """{"title": "코틀린 인 액션", "price": 36000}"""
        }.andExpect {
            status { isCreated() }
            jsonPath("$.stock") { value(1) }          // 기본값
            jsonPath("$.author") { doesNotExist() }   // null → 응답에서 null
        }
        mockMvc.post("/kotlin/books") {
            contentType = MediaType.APPLICATION_JSON
            content = """{"title": "", "price": 1000}"""
        }.andExpect { status { isBadRequest() } }
        mockMvc.post("/kotlin/books") {                // price 빠짐 → Int 는 null 불가 → 400
            contentType = MediaType.APPLICATION_JSON
            content = """{"title": "가격 없음"}"""
        }.andExpect { status { isBadRequest() } }
    }

    @Test
    fun `가격 바꾸기 - 없는 책은 404 - 지우기`() {
        mockMvc.patch("/kotlin/books/1/price") {
            contentType = MediaType.APPLICATION_JSON
            content = """{"price": 25000}"""
        }.andExpect { jsonPath("$.price") { value(25000) } }
        mockMvc.get("/kotlin/books/999").andExpect { status { isNotFound() } }

        val created = mockMvc.post("/kotlin/books") {
            contentType = MediaType.APPLICATION_JSON
            content = """{"title": "지울 책", "price": 1000}"""
        }.andReturn().response.getContentAsString(Charsets.UTF_8)
        val id = Regex("\"id\":(\\d+)").find(created)!!.groupValues[1]
        mockMvc.delete("/kotlin/books/$id").andExpect { status { isNoContent() } }
        mockMvc.get("/kotlin/books/$id").andExpect { status { isNotFound() } }
        assertThat(id.toLong()).isGreaterThan(5)
    }
}
