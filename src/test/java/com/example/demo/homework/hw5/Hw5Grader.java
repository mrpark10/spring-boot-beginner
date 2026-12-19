package com.example.demo.homework.hw5;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Repository;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.RestController;

import com.example.demo.homework.HomeworkGrader;
import com.jayway.jsonpath.JsonPath;

@DisplayName("5강 과제")
class Hw5Grader extends HomeworkGrader {

	@Autowired
	ApplicationContext context;

	private String json(String name, String message) {
		return "{\"name\": \"" + name + "\", \"message\": \"" + message + "\"}";
	}

	@Test
	@DisplayName("3번-구조: 세 파일에 스티커가 붙어서 빈으로 등록됐나요?")
	void layers() {
		assertThat(Hw5GuestbookController.class.isAnnotationPresent(RestController.class))
				.as("Hw5GuestbookController 에 @RestController").isTrue();
		assertThat(Hw5GuestbookService.class.isAnnotationPresent(Service.class))
				.as("Hw5GuestbookService 에 @Service").isTrue();
		assertThat(Hw5GuestbookRepository.class.isAnnotationPresent(Repository.class))
				.as("Hw5GuestbookRepository 에 @Repository").isTrue();
		assertThat(context.getBeansOfType(Hw5GuestbookService.class)).hasSize(1);
		assertThat(context.getBeansOfType(Hw5GuestbookRepository.class)).hasSize(1);
	}

	@Test
	@DisplayName("3번-CRUD: /hw5/guestbook 만들기 · 보기 · 고치기 · 지우기")
	void crud() throws Exception {
		String created = body(mockMvc.perform(post("/hw5/guestbook")
						.contentType(MediaType.APPLICATION_JSON).content(json("철수", "안녕")))
				.andExpect(status().is2xxSuccessful())
				.andExpect(jsonPath("$.name").value("철수")));
		int id = JsonPath.read(created, "$.id");

		mockMvc.perform(get("/hw5/guestbook")).andExpect(jsonPath("$[*].message", hasItem("안녕")));
		mockMvc.perform(get("/hw5/guestbook/" + id)).andExpect(status().isOk());
		mockMvc.perform(get("/hw5/guestbook/99999")).andExpect(status().isNotFound());

		mockMvc.perform(put("/hw5/guestbook/" + id)
						.contentType(MediaType.APPLICATION_JSON).content(json("철수", "고친 글")))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.message").value("고친 글"));

		mockMvc.perform(delete("/hw5/guestbook/" + id)).andExpect(status().is2xxSuccessful());
		mockMvc.perform(get("/hw5/guestbook/" + id)).andExpect(status().isNotFound());
		mockMvc.perform(delete("/hw5/guestbook/" + id)).andExpect(status().isNotFound());
	}

	@Test
	@DisplayName("3번-규칙: 이름이나 내용이 비어 있으면 400")
	void blankIsBadRequest() throws Exception {
		mockMvc.perform(post("/hw5/guestbook")
						.contentType(MediaType.APPLICATION_JSON).content(json("", "안녕")))
				.andExpect(status().isBadRequest());
		mockMvc.perform(post("/hw5/guestbook")
						.contentType(MediaType.APPLICATION_JSON).content(json("철수", " ")))
				.andExpect(status().isBadRequest());
	}

	@Test
	@DisplayName("1번: lesson5 책 — 저자가 비어 있으면 400")
	void authorRequired() throws Exception {
		mockMvc.perform(post("/lesson5/books")
						.contentType(MediaType.APPLICATION_JSON)
						.content("{\"title\": \"과제책\", \"author\": \"\"}"))
				.andExpect(status().isBadRequest());
		mockMvc.perform(post("/lesson5/books")
						.contentType(MediaType.APPLICATION_JSON)
						.content("{\"title\": \"과제책\"}"))
				.andExpect(status().isBadRequest());
	}

	@Test
	@DisplayName("2번: lesson5 책 — PUT 전체 수정")
	void putBook() throws Exception {
		String created = body(mockMvc.perform(post("/lesson5/books")
						.contentType(MediaType.APPLICATION_JSON)
						.content("{\"title\": \"옛 제목\", \"author\": \"옛 저자\"}"))
				.andExpect(status().is2xxSuccessful()));
		int id = JsonPath.read(created, "$.id");

		mockMvc.perform(put("/lesson5/books/" + id)
						.contentType(MediaType.APPLICATION_JSON)
						.content("{\"title\": \"새 제목\", \"author\": \"새 저자\"}"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.title").value("새 제목"))
				.andExpect(jsonPath("$.author").value("새 저자"));
		mockMvc.perform(put("/lesson5/books/99999")
						.contentType(MediaType.APPLICATION_JSON)
						.content("{\"title\": \"x\", \"author\": \"y\"}"))
				.andExpect(status().isNotFound());
		mockMvc.perform(put("/lesson5/books/" + id)
						.contentType(MediaType.APPLICATION_JSON)
						.content("{\"title\": \"\", \"author\": \"y\"}"))
				.andExpect(status().isBadRequest());
	}
}
