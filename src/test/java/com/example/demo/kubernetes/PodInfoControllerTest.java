package com.example.demo.kubernetes;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

/** 도커·쿠버네티스 과정: /k8s/info 가 Pod 이름과 버전을 알려 주는지 */
@SpringBootTest(properties = "APP_VERSION=2.0")
@AutoConfigureMockMvc
class PodInfoControllerTest {

	@Autowired
	MockMvc mockMvc;

	@Test
	void 이름과_버전을_알려_준다() throws Exception {
		mockMvc.perform(get("/k8s/info"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.pod").isNotEmpty())
				.andExpect(jsonPath("$.version").value("2.0"))
				.andExpect(jsonPath("$.startedAt").isNotEmpty());
	}
}
