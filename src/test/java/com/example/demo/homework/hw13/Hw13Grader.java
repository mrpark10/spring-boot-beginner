package com.example.demo.homework.hw13;

import static org.hamcrest.Matchers.endsWith;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.nio.file.Path;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.util.FileSystemUtils;

import com.example.demo.homework.HomeworkGrader;
import com.jayway.jsonpath.JsonPath;

@DisplayName("13강 과제")
class Hw13Grader extends HomeworkGrader {

	@AfterAll
	static void cleanUploads() throws Exception {
		FileSystemUtils.deleteRecursively(Path.of("build/homework-uploads"));
	}

	private MockMultipartFile png(String name, int size) {
		return new MockMultipartFile("file", name, "image/png", new byte[size]);
	}

	@Test
	@DisplayName("1번: 업로드 응답에 originalName, size")
	void upload() throws Exception {
		String json = body(mockMvc.perform(multipart("/hw13/files").file(png("표지.png", 1234)))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.key", endsWith(".png")))
				.andExpect(jsonPath("$.originalName").value("표지.png"))
				.andExpect(jsonPath("$.size").value(1234)));
		String url = JsonPath.read(json, "$.url");
		mockMvc.perform(get(url)).andExpect(status().isOk());
	}

	@Test
	@DisplayName("3번: 0바이트 · 1MB 초과는 400, 딱 1MB 는 OK")
	void sizeLimit() throws Exception {
		mockMvc.perform(multipart("/hw13/files").file(png("빈.png", 0))).andExpect(status().isBadRequest());
		mockMvc.perform(multipart("/hw13/files").file(png("큰.png", 1024 * 1024 + 1))).andExpect(status().isBadRequest());
		mockMvc.perform(multipart("/hw13/files").file(png("딱.png", 1024 * 1024))).andExpect(status().isCreated());
	}
}
