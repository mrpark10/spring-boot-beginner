package com.example.demo.homework.hw8;

import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import com.example.demo.homework.HomeworkGrader;
import com.example.demo.lesson8.Book;
import com.example.demo.lesson8.BookJpaRepository;

@DisplayName("8강 과제")
class Hw8Grader extends HomeworkGrader {

	@Autowired
	BookJpaRepository bookJpaRepository;

	@Test
	@DisplayName("1번 ①: 저자 이름 검색 — 스프링 → 스프링 부트 입문")
	void byAuthor() throws Exception {
		mockMvc.perform(get("/hw8/books/author").param("keyword", "스프링"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$[*].title", contains("스프링 부트 입문")));
		mockMvc.perform(get("/hw8/books/author").param("keyword", "조영"))
				.andExpect(jsonPath("$[*].title", contains("객체지향의 사실과 오해")));
	}

	@Test
	@DisplayName("1번 ②: 재고가 0 인 책")
	void soldOut() throws Exception {
		bookJpaRepository.saveAndFlush(new Book("과제용 품절 책", "테스트", 10000, 0));
		mockMvc.perform(get("/hw8/books/sold-out"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$[*].title", contains("과제용 품절 책")));
	}

	@Test
	@DisplayName("1번 ③: 가장 비싼 책 3권")
	void top3() throws Exception {
		mockMvc.perform(get("/hw8/books/top3"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$[*].title", contains("AWS 시작하기", "자바의 정석", "스프링 부트 입문")));
	}

	@Test
	@DisplayName("3번: 재고 있고 10000~30000 원인 책")
	void available() throws Exception {
		bookJpaRepository.saveAndFlush(new Book("과제용 품절 책", "테스트", 15000, 0));
		mockMvc.perform(get("/hw8/books/available").param("min", "10000").param("max", "30000"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$[*].title", containsInAnyOrder(
						"자바의 정석", "스프링 부트 입문", "데이터베이스 첫걸음", "객체지향의 사실과 오해")));
		mockMvc.perform(get("/hw8/books/available").param("min", "26000").param("max", "29000"))
				.andExpect(jsonPath("$[*].title", contains("스프링 부트 입문")));
	}
}
