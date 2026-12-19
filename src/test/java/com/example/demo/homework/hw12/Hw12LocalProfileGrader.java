package com.example.demo.homework.hw12;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.test.context.ActiveProfiles;

import com.example.demo.homework.HomeworkGrader;

@DisplayName("12강 과제 — local 프로필")
@ActiveProfiles("local")
class Hw12LocalProfileGrader extends HomeworkGrader {

	@Test
	@DisplayName("2번: local 프로필이면 대출 기간 1일")
	void localLoanDays() throws Exception {
		mockMvc.perform(get("/lesson12/info"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.activeProfiles[0]").value("local"))
				.andExpect(jsonPath("$.library.loanDays").value(1));
	}
}
