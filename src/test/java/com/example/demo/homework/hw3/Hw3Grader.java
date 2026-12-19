package com.example.demo.homework.hw3;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.example.demo.homework.HomeworkGrader;

@DisplayName("3강 과제")
class Hw3Grader extends HomeworkGrader {

	private void expectResult(String path, String op, int expected) throws Exception {
		mockMvc.perform(get(path).param("a", "10").param("b", "5").param("op", op))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.result").value(expected));
	}

	@Test
	@DisplayName("1번: plus 15 · minus 5 · times 50 · divide 2")
	void calc() throws Exception {
		expectResult("/hw3/calc", "plus", 15);
		expectResult("/hw3/calc", "minus", 5);
		expectResult("/hw3/calc", "times", 50);
		expectResult("/hw3/calc", "divide", 2);
	}

	@Test
	@DisplayName("2번: 0으로 나누면 400 + 안내 문구")
	void divideByZero() throws Exception {
		String text = body(mockMvc.perform(get("/hw3/calc").param("a", "10").param("b", "0").param("op", "divide"))
				.andExpect(status().isBadRequest()));
		assertThat(text).as("응답 내용").contains("0으로 나눌 수 없습니다");
	}

	@Test
	@DisplayName("3번: 이상한 op 면 400")
	void unknownOp() throws Exception {
		mockMvc.perform(get("/hw3/calc").param("a", "10").param("b", "5").param("op", "hello"))
				.andExpect(status().isBadRequest());
	}

	@Test
	@DisplayName("4번: /hw3/calc2 — 예외 던지기 버전")
	void calc2() throws Exception {
		expectResult("/hw3/calc2", "plus", 15);
		expectResult("/hw3/calc2", "divide", 2);
		mockMvc.perform(get("/hw3/calc2").param("a", "10").param("b", "0").param("op", "divide"))
				.andExpect(status().isBadRequest());
		mockMvc.perform(get("/hw3/calc2").param("a", "10").param("b", "5").param("op", "hello"))
				.andExpect(status().isBadRequest());
	}
}
