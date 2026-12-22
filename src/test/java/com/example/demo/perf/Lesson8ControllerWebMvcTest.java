package com.example.demo.perf;

import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.server.ResponseStatusException;

import com.example.demo.lesson8.BookJpaService;
import com.example.demo.lesson8.BookResponse;
import com.example.demo.lesson8.Lesson8Controller;

/**
 * ===== 테스트와 JPA 성능 4장: @WebMvcTest — Controller 만 띄우기 =====
 *
 * 스프링 전체(DB, JPA, Redis...)를 띄우지 않고 "웹 계층" 만. Service 는 @MockitoBean 으로 가짜.
 * → 주소, 요청 JSON 변환, 검증(@Valid), 상태코드, 응답 모양만 빠르게 확인해요.
 *
 * addFilters = false : 시큐리티 필터를 빼요. (@WebMvcTest 는 우리 SecurityConfig 를 안 읽어서
 *                       기본 보안이 걸려 모든 요청이 401 이 돼요 — 4장 함정)
 */
@WebMvcTest(Lesson8Controller.class)
@AutoConfigureMockMvc(addFilters = false)
class Lesson8ControllerWebMvcTest {

	@Autowired
	MockMvc mockMvc;

	@MockitoBean
	BookJpaService bookJpaService;

	@Test
	void 책_하나_조회() throws Exception {
		given(bookJpaService.findById(1L)).willReturn(new BookResponse(1L, "자바의 정석", "남궁성", 30000, 3, true));

		mockMvc.perform(get("/lesson8/books/1"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.title").value("자바의 정석"));
	}

	@Test
	void 없는_책은_404() throws Exception {
		given(bookJpaService.findById(999L)).willThrow(new ResponseStatusException(HttpStatus.NOT_FOUND, "없어요"));

		mockMvc.perform(get("/lesson8/books/999")).andExpect(status().isNotFound());
	}

	@Test
	void 검증_실패는_Service_까지_가지_않고_400() throws Exception {
		mockMvc.perform(post("/lesson8/books").contentType(MediaType.APPLICATION_JSON)
						.content("{\"title\": \"\", \"author\": \"x\", \"price\": 1000, \"stock\": 1}"))
				.andExpect(status().isBadRequest());
	}
}
