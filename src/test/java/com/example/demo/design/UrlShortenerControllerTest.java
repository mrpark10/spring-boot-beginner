package com.example.demo.design;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;

import com.jayway.jsonpath.JsonPath;

@WebMvcTest(UrlShortenerController.class)
@AutoConfigureMockMvc(addFilters = false)
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)   // 토큰 버킷 상태가 테스트마다 새로 (컨트롤러는 하나뿐이라)
class UrlShortenerControllerTest {

	@Autowired
	MockMvc mockMvc;

	private String shorten(String url) throws Exception {
		String body = mockMvc.perform(post("/design/urls").contentType(MediaType.APPLICATION_JSON)
						.content("{\"url\": \"" + url + "\"}"))
				.andExpect(status().isCreated())
				.andReturn().getResponse().getContentAsString();
		return JsonPath.read(body, "$.code");
	}

	@Test
	void 줄이고_302_로_돌려보낸다() throws Exception {
		String code = shorten("https://spring.io/projects/spring-boot");
		assertThat(code).matches("[0-9a-zA-Z]+");
		mockMvc.perform(get("/design/urls/" + code))
				.andExpect(status().isFound())
				.andExpect(header().string("Location", "https://spring.io/projects/spring-boot"));
		mockMvc.perform(get("/design/urls/없는코드")).andExpect(status().isNotFound());
	}

	@Test
	void http_주소가_아니면_400() throws Exception {
		mockMvc.perform(post("/design/urls").contentType(MediaType.APPLICATION_JSON).content("{\"url\": \"javascript:alert(1)\"}"))
				.andExpect(status().isBadRequest());
	}

	@Test
	void 한꺼번에_너무_많이_만들면_429() throws Exception {
		int created = 0;
		int limited = 0;
		for (int i = 0; i < 15; i++) {
			int s = mockMvc.perform(post("/design/urls").contentType(MediaType.APPLICATION_JSON)
					.content("{\"url\": \"https://example.com/" + i + "\"}")).andReturn().getResponse().getStatus();
			if (s == 201) {
				created++;
			} else if (s == 429) {
				limited++;
			}
		}
		assertThat(created).as("버킷 크기 10 (+ 그 사이 충전된 몇 개)").isBetween(10, 11);
		assertThat(limited).isEqualTo(15 - created);
	}
}
