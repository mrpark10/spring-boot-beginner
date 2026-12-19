package com.example.demo.homework.hw7;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

import com.example.demo.homework.HomeworkGrader;
import com.jayway.jsonpath.JsonPath;

@DisplayName("7강 과제")
class Hw7Grader extends HomeworkGrader {

	private String signUpJson(String phone) {
		return "{\"name\": \"철수\", \"email\": \"chulsoo@example.com\", \"phone\": \"" + phone + "\"}";
	}

	@Test
	@DisplayName("1번: 전화번호 모양 검사")
	void phone() throws Exception {
		mockMvc.perform(post("/hw7/members").contentType(MediaType.APPLICATION_JSON).content(signUpJson("010-1234-5678")))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.phone").value("010-1234-5678"));

		for (String wrong : new String[] {"01012345678", "02-123-4567", "010-12-5678"}) {
			String text = body(mockMvc.perform(post("/hw7/members")
							.contentType(MediaType.APPLICATION_JSON).content(signUpJson(wrong)))
					.andExpect(status().isBadRequest())
					.andExpect(jsonPath("$.fieldErrors[0].field").value("phone")));
			assertThat(text).as(wrong + " 의 에러 문구").contains("전화번호는 010-0000-0000 모양이에요");
		}
	}

	@Test
	@DisplayName("2번: DELETE /hw7/members/{id} → 204, 없으면 404")
	void remove() throws Exception {
		String created = body(mockMvc.perform(post("/hw7/members")
						.contentType(MediaType.APPLICATION_JSON).content(signUpJson("010-1111-2222")))
				.andExpect(status().isCreated()));
		int id = JsonPath.read(created, "$.id");

		mockMvc.perform(delete("/hw7/members/" + id)).andExpect(status().isNoContent());
		mockMvc.perform(get("/hw7/members/" + id)).andExpect(status().isNotFound());
		mockMvc.perform(delete("/hw7/members/" + id))
				.andExpect(status().isNotFound())
				.andExpect(jsonPath("$.code").value("MEMBER_NOT_FOUND"));
	}

	@Test
	@DisplayName("3번: GET /hw7/members/abc → 400 INVALID_PARAMETER")
	void typeMismatch() throws Exception {
		mockMvc.perform(get("/hw7/members/abc"))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.code").value("INVALID_PARAMETER"));
	}
}
