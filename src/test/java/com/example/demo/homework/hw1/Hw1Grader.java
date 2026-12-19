package com.example.demo.homework.hw1;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.example.demo.homework.HomeworkGrader;

@DisplayName("1강 과제")
class Hw1Grader extends HomeworkGrader {

	@Test
	@DisplayName("1번: GET /hw1/bye → 안녕히 가세요")
	void bye() throws Exception {
		mockMvc.perform(get("/hw1/bye"))
				.andExpect(status().isOk())
				.andExpect(content().string("안녕히 가세요"));
	}

	@Test
	@DisplayName("2번: GET /hw1/age/17 → 17살이군요!")
	void age() throws Exception {
		mockMvc.perform(get("/hw1/age/17"))
				.andExpect(status().isOk())
				.andExpect(content().string("17살이군요!"));
		mockMvc.perform(get("/hw1/age/abc")).andExpect(status().isBadRequest());
	}

	@Test
	@DisplayName("3번: GET /hw1/add?a=3&b=5 → 3 + 5 = 8")
	void add() throws Exception {
		mockMvc.perform(get("/hw1/add").param("a", "3").param("b", "5"))
				.andExpect(status().isOk())
				.andExpect(content().string("3 + 5 = 8"));
		mockMvc.perform(get("/hw1/add").param("a", "10").param("b", "-4"))
				.andExpect(content().string("10 + -4 = 6"));
	}

	@Test
	@DisplayName("4번: GET /hw1/greet → 손님 / ?name=영희 → 영희님")
	void greet() throws Exception {
		mockMvc.perform(get("/hw1/greet"))
				.andExpect(status().isOk())
				.andExpect(content().string("안녕하세요, 손님!"));
		mockMvc.perform(get("/hw1/greet").param("name", "영희"))
				.andExpect(content().string("안녕하세요, 영희님!"));
	}
}
