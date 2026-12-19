package com.example.demo.homework.hw10;

import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.hasItem;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.Comparator;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import com.example.demo.homework.HomeworkGrader;
import com.example.demo.lesson8.Book;
import com.example.demo.lesson8.BookJpaRepository;

@DisplayName("10강 과제")
class Hw10Grader extends HomeworkGrader {

	@Autowired
	BookJpaRepository bookJpaRepository;

	@Test
	@DisplayName("1번: 가격 내림차순 + 같으면 id 오름차순")
	void sortedByPriceThenId() throws Exception {
		// '자바의 정석' 과 같은 30000원짜리 책을 하나 더 넣어요 → id 가 더 크니 뒤에 와야 해요
		bookJpaRepository.saveAndFlush(new Book("같은 가격 책", "테스트", 30000, 1));
		mockMvc.perform(get("/hw10/books").param("page", "0").param("size", "5"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.content[*].title",
						contains("AWS 시작하기", "자바의 정석", "같은 가격 책", "스프링 부트 입문", "데이터베이스 첫걸음")))
				.andExpect(jsonPath("$.totalElements").value(6))
				.andExpect(jsonPath("$.totalPages").value(2))
				.andExpect(jsonPath("$.hasNext").value(true));
		mockMvc.perform(get("/hw10/books").param("page", "1").param("size", "5"))
				.andExpect(jsonPath("$.content[*].title", contains("객체지향의 사실과 오해")));
	}

	@Test
	@DisplayName("2번: 재고 있는 책만 페이징")
	void available() throws Exception {
		bookJpaRepository.saveAndFlush(new Book("품절된 책", "테스트", 9000, 0));
		mockMvc.perform(get("/hw10/books/available").param("page", "0").param("size", "5"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.totalElements").value(5))
				.andExpect(jsonPath("$.content[*].title", not(hasItem("품절된 책"))));
		mockMvc.perform(get("/hw10/books/available").param("page", "0").param("size", "2"))
				.andExpect(jsonPath("$.content.length()").value(2))
				.andExpect(jsonPath("$.totalPages").value(3));
	}

	@Test
	@DisplayName("4번: 커서 방식 — lastId 다음 책 size 권")
	void after() throws Exception {
		List<Long> ids = bookJpaRepository.findAll().stream().map(Book::getId).sorted(Comparator.naturalOrder()).toList();
		mockMvc.perform(get("/hw10/books/after").param("lastId", String.valueOf(ids.get(1))).param("size", "2"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$[*].id", contains(ids.get(2).intValue(), ids.get(3).intValue())));
		mockMvc.perform(get("/hw10/books/after").param("lastId", String.valueOf(ids.get(3))).param("size", "10"))
				.andExpect(jsonPath("$.length()").value(ids.size() - 4));
	}
}
