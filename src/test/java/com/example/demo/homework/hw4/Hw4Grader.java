package com.example.demo.homework.hw4;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.everyItem;
import static org.hamcrest.Matchers.hasItem;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

import com.example.demo.homework.HomeworkGrader;
import com.jayway.jsonpath.JsonPath;

@DisplayName("4강 과제")
class Hw4Grader extends HomeworkGrader {

	private int createGuestbook(String name, String message) throws Exception {
		String json = body(mockMvc.perform(post("/hw4/guestbook")
						.contentType(MediaType.APPLICATION_JSON)
						.content("{\"name\": \"" + name + "\", \"message\": \"" + message + "\"}"))
				.andExpect(status().is2xxSuccessful())
				.andExpect(jsonPath("$.id").isNumber())
				.andExpect(jsonPath("$.name").value(name))
				.andExpect(jsonPath("$.message").value(message)));
		return JsonPath.read(json, "$.id");
	}

	@Test
	@DisplayName("1번-C: POST /hw4/guestbook → 글 만들기")
	void create() throws Exception {
		createGuestbook("철수", "안녕");
	}

	@Test
	@DisplayName("1번-R: 전체 목록 · 하나 보기 · 없으면 404")
	void read() throws Exception {
		int id = createGuestbook("영희", "반가워");
		mockMvc.perform(get("/hw4/guestbook"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$[*].message", hasItem("반가워")));
		mockMvc.perform(get("/hw4/guestbook/" + id))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.name").value("영희"));
		mockMvc.perform(get("/hw4/guestbook/99999")).andExpect(status().isNotFound());
	}

	@Test
	@DisplayName("1번-U: PUT /hw4/guestbook/{id} → 수정, 없으면 404")
	void update() throws Exception {
		int id = createGuestbook("민수", "처음 글");
		mockMvc.perform(put("/hw4/guestbook/" + id)
						.contentType(MediaType.APPLICATION_JSON)
						.content("{\"name\": \"민수\", \"message\": \"고친 글\"}"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.message").value("고친 글"));
		mockMvc.perform(get("/hw4/guestbook/" + id)).andExpect(jsonPath("$.message").value("고친 글"));
		mockMvc.perform(put("/hw4/guestbook/99999")
						.contentType(MediaType.APPLICATION_JSON)
						.content("{\"name\": \"x\", \"message\": \"x\"}"))
				.andExpect(status().isNotFound());
	}

	@Test
	@DisplayName("1번-D: DELETE /hw4/guestbook/{id} → 삭제, 다시 지우면 404")
	void remove() throws Exception {
		int id = createGuestbook("하늘", "지울 글");
		mockMvc.perform(delete("/hw4/guestbook/" + id)).andExpect(status().is2xxSuccessful());
		mockMvc.perform(get("/hw4/guestbook/" + id)).andExpect(status().isNotFound());
		mockMvc.perform(delete("/hw4/guestbook/" + id)).andExpect(status().isNotFound());
	}

	private void createTodo(String title, boolean done) throws Exception {
		mockMvc.perform(post("/lesson4/todos")
						.contentType(MediaType.APPLICATION_JSON)
						.content("{\"title\": \"" + title + "\", \"done\": " + done + "}"))
				.andExpect(status().is2xxSuccessful());
	}

	@Test
	@DisplayName("2번: GET /lesson4/todos?done=true → 완료된 것만")
	void filterDone() throws Exception {
		createTodo("과제2-끝낸일", true);
		createTodo("과제2-남은일", false);
		mockMvc.perform(get("/lesson4/todos").param("done", "true"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$[*].done", everyItem(org.hamcrest.Matchers.is(true))))
				.andExpect(jsonPath("$[*].title", hasItem("과제2-끝낸일")));
		mockMvc.perform(get("/lesson4/todos"))
				.andExpect(jsonPath("$[*].title", hasItem("과제2-남은일")));
	}

	@Test
	@DisplayName("3번: DELETE /lesson4/todos → 완료된 것만 지우고 개수 알려주기")
	void deleteDone() throws Exception {
		createTodo("과제3-끝낸일A", true);
		createTodo("과제3-끝낸일B", true);
		createTodo("과제3-남은일", false);
		String json = body(mockMvc.perform(delete("/lesson4/todos")).andExpect(status().isOk()));
		int deleted = JsonPath.read(json, "$.deleted");
		assertThat(deleted).as("지운 개수").isGreaterThanOrEqualTo(2);
		mockMvc.perform(get("/lesson4/todos").param("done", "true"))
				.andExpect(jsonPath("$.length()").value(0));
		mockMvc.perform(get("/lesson4/todos"))
				.andExpect(jsonPath("$[*].title", hasItem("과제3-남은일")));
	}
}
