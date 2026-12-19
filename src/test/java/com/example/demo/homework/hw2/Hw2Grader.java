package com.example.demo.homework.hw2;

import static org.hamcrest.Matchers.everyItem;
import static org.hamcrest.Matchers.greaterThan;
import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.emptyOrNullString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

import com.example.demo.homework.HomeworkGrader;

@DisplayName("2강 과제")
class Hw2Grader extends HomeworkGrader {

	@Test
	@DisplayName("1번: GET /hw2/food → 떡볶이 JSON")
	void food() throws Exception {
		mockMvc.perform(get("/hw2/food"))
				.andExpect(status().isOk())
				.andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
				.andExpect(jsonPath("$.name").value("떡볶이"))
				.andExpect(jsonPath("$.price").value(greaterThan(0)));
	}

	@Test
	@DisplayName("2번: GET /hw2/foods → 음식 3개 목록")
	void foods() throws Exception {
		mockMvc.perform(get("/hw2/foods"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$", hasSize(3)))
				.andExpect(jsonPath("$[*].name", everyItem(not(emptyOrNullString()))))
				.andExpect(jsonPath("$[*].price", everyItem(greaterThan(0))));
	}

	@Test
	@DisplayName("3번: GET /hw2/me → 이름, 학교, 취미 목록")
	void me() throws Exception {
		mockMvc.perform(get("/hw2/me"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.name").isString())
				.andExpect(jsonPath("$.school").isString())
				.andExpect(jsonPath("$.hobbies").isArray())
				.andExpect(jsonPath("$.hobbies.length()").value(greaterThanOrEqualTo(2)));
	}

	@Test
	@DisplayName("4번: GET /hw2/book → 중첩 JSON 그대로")
	void book() throws Exception {
		mockMvc.perform(get("/hw2/book"))
				.andExpect(status().isOk())
				.andExpect(content().json("""
						{"title": "자바의 정석", "price": 30000, "tags": ["자바", "입문"], "author": {"name": "남궁성"}}
						""", org.springframework.test.json.JsonCompareMode.STRICT));
	}
}
