package com.example.demo.homework.security;

import static org.hamcrest.Matchers.contains;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

import com.example.demo.homework.HomeworkGrader;
import com.jayway.jsonpath.JsonPath;

@DisplayName("시큐리티 과제")
class SecurityHomeworkGrader extends HomeworkGrader {

	private static final String USER = "user@example.com";
	private static final String ADMIN = "admin@example.com";

	@Test
	@DisplayName("1번: GET /security/hw/greeting → 안녕하세요, 이메일님 (로그인 안 하면 401)")
	void greeting() throws Exception {
		mockMvc.perform(get("/security/hw/greeting").with(httpBasic(USER, "user1234")))
				.andExpect(status().isOk())
				.andExpect(content().string("안녕하세요, user@example.com님"));
		mockMvc.perform(get("/security/hw/greeting")).andExpect(status().isUnauthorized());
	}

	@Test
	@DisplayName("2번: GET /security/hw/admin-only → ADMIN 200, USER 403")
	void adminOnly() throws Exception {
		mockMvc.perform(get("/security/hw/admin-only").with(httpBasic(ADMIN, "admin1234")))
				.andExpect(status().isOk())
				.andExpect(content().string("관리자 확인"));
		mockMvc.perform(get("/security/hw/admin-only").with(httpBasic(USER, "user1234")))
				.andExpect(status().isForbidden());
	}

	private String passwordJson(String current, String next) {
		return "{\"currentPassword\": \"" + current + "\", \"newPassword\": \"" + next + "\"}";
	}

	@Test
	@DisplayName("3번: 비밀번호 바꾸기 — 틀리면 400, 짧으면 400, 바꾼 뒤엔 새 비밀번호로만")
	void changePassword() throws Exception {
		mockMvc.perform(patch("/security/hw/password").with(httpBasic(USER, "user1234"))
						.contentType(MediaType.APPLICATION_JSON).content(passwordJson("wrong-pass", "newpass123")))
				.andExpect(status().isBadRequest());
		mockMvc.perform(patch("/security/hw/password").with(httpBasic(USER, "user1234"))
						.contentType(MediaType.APPLICATION_JSON).content(passwordJson("user1234", "short")))
				.andExpect(status().isBadRequest());
		mockMvc.perform(patch("/security/hw/password").with(httpBasic(USER, "user1234"))
						.contentType(MediaType.APPLICATION_JSON).content(passwordJson("user1234", "newpass123")))
				.andExpect(status().isNoContent());
		mockMvc.perform(get("/security/me").with(httpBasic(USER, "newpass123"))).andExpect(status().isOk());
		mockMvc.perform(get("/security/me").with(httpBasic(USER, "user1234"))).andExpect(status().isUnauthorized());
	}

	@Test
	@DisplayName("4번: 내 메모만 고치기 — 남의 것 403, 없는 것 404")
	void editMemo() throws Exception {
		String json = body(mockMvc.perform(post("/security/memos").with(httpBasic(USER, "user1234"))
						.contentType(MediaType.APPLICATION_JSON).content("{\"content\": \"처음 내용\"}"))
				.andExpect(status().isCreated()));
		int id = JsonPath.read(json, "$.id");

		mockMvc.perform(patch("/security/hw/memos/" + id).with(httpBasic(USER, "user1234"))
						.contentType(MediaType.APPLICATION_JSON).content("{\"content\": \"고친 내용\"}"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.content").value("고친 내용"));
		mockMvc.perform(get("/security/memos").with(httpBasic(USER, "user1234")))
				.andExpect(jsonPath("$[*].content", contains("고친 내용")));

		mockMvc.perform(patch("/security/hw/memos/" + id).with(httpBasic(ADMIN, "admin1234"))
						.contentType(MediaType.APPLICATION_JSON).content("{\"content\": \"관리자가 몰래\"}"))
				.andExpect(status().isForbidden());
		mockMvc.perform(patch("/security/hw/memos/99999").with(httpBasic(USER, "user1234"))
						.contentType(MediaType.APPLICATION_JSON).content("{\"content\": \"x\"}"))
				.andExpect(status().isNotFound());
	}

	@Test
	@DisplayName("5번: GET /security/hw/token-info — JWT 면 내용, Basic 이면 400")
	void tokenInfo() throws Exception {
		String json = body(mockMvc.perform(post("/security/auth/token").contentType(MediaType.APPLICATION_JSON)
				.content("{\"email\": \"user@example.com\", \"password\": \"user1234\"}")));
		String token = JsonPath.read(json, "$.accessToken");

		mockMvc.perform(get("/security/hw/token-info").header("Authorization", "Bearer " + token))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.subject").value(USER))
				.andExpect(jsonPath("$.roles", contains("USER")));
		mockMvc.perform(get("/security/hw/token-info").with(httpBasic(USER, "user1234")))
				.andExpect(status().isBadRequest());
	}
}
