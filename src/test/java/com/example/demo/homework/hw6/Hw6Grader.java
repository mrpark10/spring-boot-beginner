package com.example.demo.homework.hw6;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.HashSet;
import java.util.Random;
import java.util.Set;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;

import com.example.demo.homework.HomeworkGrader;

@DisplayName("6강 과제")
class Hw6Grader extends HomeworkGrader {

	@Autowired
	ApplicationContext context;

	@Test
	@DisplayName("1번: 기본 선수가 ShoutFormatter → CHULSOO!!!")
	void shout() throws Exception {
		mockMvc.perform(get("/hw6/greet").param("name", "chulsoo"))
				.andExpect(status().isOk())
				.andExpect(content().string("CHULSOO!!!"));
	}

	@Test
	@DisplayName("3번: Random 빈 등록 + GET /hw6/dice → 1~6")
	void dice() throws Exception {
		assertThat(context.getBeansOfType(Random.class)).as("@Bean 으로 등록한 Random").isNotEmpty();
		Set<Integer> seen = new HashSet<>();
		for (int i = 0; i < 60; i++) {
			String text = body(mockMvc.perform(get("/hw6/dice")).andExpect(status().isOk()));
			int number = Integer.parseInt(text.strip());
			assertThat(number).as("주사위 숫자").isBetween(1, 6);
			seen.add(number);
		}
		assertThat(seen.size()).as("60번 굴렸을 때 나온 서로 다른 숫자 개수").isGreaterThan(1);
	}
}
