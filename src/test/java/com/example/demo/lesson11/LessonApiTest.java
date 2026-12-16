package com.example.demo.lesson11;

import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.startsWith;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.nio.file.Path;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.FileSystemUtils;

/**
 * ===== 11강 ④ API 테스트 — MockMvc =====
 *
 * 진짜 서버(포트)를 열지 않고, "가짜 요청" 을 Controller 에 보내서
 * 상태코드와 JSON 응답을 확인해요. requests.http 를 자동으로 눌러 보는 것과 같아요.
 *
 *   mockMvc.perform(요청)            → 보내기
 *          .andExpect(status()...)  → 상태코드 확인
 *          .andExpect(jsonPath("$.title").value("..."))  → JSON 의 title 칸 확인
 */
@SpringBootTest(properties = "library.upload-dir=build/test-uploads")
@AutoConfigureMockMvc
@Transactional
class LessonApiTest {

	@Autowired
	MockMvc mockMvc;

	@AfterAll
	static void cleanUploads() throws Exception {
		FileSystemUtils.deleteRecursively(Path.of("build/test-uploads"));
	}

	// ----- 6강 -----
	@Test
	void lesson6_di() throws Exception {
		mockMvc.perform(get("/lesson6/greet").param("name", "철수"))
				.andExpect(jsonPath("$.message").value("철수야 안녕! 👋"));
		mockMvc.perform(get("/lesson6/greet").param("name", "철수").param("polite", "true"))
				.andExpect(jsonPath("$.message").value("철수 님, 안녕하십니까."));
		mockMvc.perform(get("/lesson6/beans"))
				.andExpect(jsonPath("$", hasItem("greetingService")));
	}

	// ----- 7강 -----
	@Test
	void lesson7_validation() throws Exception {
		String bad = """
				{"name": "", "email": "not-email", "age": 3}
				""";
		mockMvc.perform(post("/lesson7/members").contentType(MediaType.APPLICATION_JSON).content(bad))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.code").value("VALIDATION_FAILED"))
				.andExpect(jsonPath("$.fieldErrors.length()").value(3));

		String good = """
				{"name": "철수", "email": "lesson7@test.com", "age": 17}
				""";
		mockMvc.perform(post("/lesson7/members").contentType(MediaType.APPLICATION_JSON).content(good))
				.andExpect(status().isCreated());
		mockMvc.perform(post("/lesson7/members").contentType(MediaType.APPLICATION_JSON).content(good))
				.andExpect(status().isConflict())
				.andExpect(jsonPath("$.code").value("DUPLICATE_EMAIL"));
		// 숫자 칸(age)을 빼먹어도 500 이 아니라 400 + 검증 메시지
		mockMvc.perform(post("/lesson7/members").contentType(MediaType.APPLICATION_JSON)
				.content("{\"name\": \"영희\", \"email\": \"yh@test.com\"}"))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.fieldErrors[0].field").value("age"));
		// JSON 이 깨지면 400 INVALID_JSON
		mockMvc.perform(post("/lesson7/members").contentType(MediaType.APPLICATION_JSON).content("{\"name\": "))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.code").value("INVALID_JSON"));
		mockMvc.perform(get("/lesson7/members/999"))
				.andExpect(status().isNotFound())
				.andExpect(jsonPath("$.code").value("MEMBER_NOT_FOUND"));
	}

	// ----- 8강 -----
	@Test
	void lesson8_crud() throws Exception {
		String body = """
				{"title": "새 책", "author": "저자", "price": 15000, "stock": 2}
				""";
		mockMvc.perform(post("/lesson8/books").contentType(MediaType.APPLICATION_JSON).content(body))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.id").isNumber())
				.andExpect(jsonPath("$.available").value(true));

		mockMvc.perform(post("/lesson8/books").contentType(MediaType.APPLICATION_JSON).content("{\"title\": \"\"}"))
				.andExpect(status().isBadRequest());

		mockMvc.perform(get("/lesson8/books").param("keyword", "자바"))
				.andExpect(jsonPath("$[0].title").value("자바의 정석"));

		mockMvc.perform(patch("/lesson8/books/1").contentType(MediaType.APPLICATION_JSON).content("{\"price\": 1}"))
				.andExpect(jsonPath("$.price").value(1))
				.andExpect(jsonPath("$.title").value("자바의 정석"));

		mockMvc.perform(get("/lesson8/books/999")).andExpect(status().isNotFound());
		mockMvc.perform(delete("/lesson8/books/5")).andExpect(status().isNoContent());
		mockMvc.perform(get("/lesson8/books/5")).andExpect(status().isNotFound());
	}

	// ----- 9강 -----
	@Test
	void lesson9_loans() throws Exception {
		mockMvc.perform(post("/lesson9/loans").contentType(MediaType.APPLICATION_JSON)
				.content("{\"memberId\": 1, \"bookId\": 3}"))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.memberName").value("철수"))
				.andExpect(jsonPath("$.bookTitle").value("데이터베이스 첫걸음"));

		// 3번 책은 재고가 1권이라 두 번째는 409
		mockMvc.perform(post("/lesson9/loans").contentType(MediaType.APPLICATION_JSON)
				.content("{\"memberId\": 2, \"bookId\": 3}"))
				.andExpect(status().isConflict());

		mockMvc.perform(get("/lesson9/loans")).andExpect(jsonPath("$.length()").value(1));
		mockMvc.perform(get("/lesson9/loans").param("slow", "true")).andExpect(jsonPath("$.length()").value(1));
		mockMvc.perform(get("/lesson9/members/1/loans")).andExpect(jsonPath("$[0].returnedAt").isEmpty());
		mockMvc.perform(get("/lesson9/loans/overdue")).andExpect(jsonPath("$.length()").value(0));

		mockMvc.perform(post("/lesson9/members").contentType(MediaType.APPLICATION_JSON)
				.content("{\"name\": \"가짜\", \"email\": \"chulsoo@example.com\"}"))
				.andExpect(status().isConflict());
	}

	// ----- 10강 -----
	@Test
	void lesson10_paging() throws Exception {
		mockMvc.perform(get("/lesson10/books").param("size", "2").param("sort", "price").param("dir", "desc"))
				.andExpect(jsonPath("$.content.length()").value(2))
				.andExpect(jsonPath("$.content[0].title").value("AWS 시작하기"))
				.andExpect(jsonPath("$.totalElements").value(5))
				.andExpect(jsonPath("$.totalPages").value(3))
				.andExpect(jsonPath("$.hasNext").value(true));

		mockMvc.perform(get("/lesson10/books").param("sort", "password"))
				.andExpect(status().isBadRequest());
		mockMvc.perform(get("/lesson10/books/cheap").param("max", "25000"))
				.andExpect(jsonPath("$.length()").value(2));
	}

	// ----- 12강 -----
	@Test
	void lesson12_properties() throws Exception {
		mockMvc.perform(get("/lesson12/info"))
				.andExpect(jsonPath("$.appName").value("demo"))
				.andExpect(jsonPath("$.library.loanDays").value(14))
				.andExpect(jsonPath("$.library.maxLoansPerMember").value(3));
	}

	// ----- 13강 -----
	@Test
	void lesson13_upload() throws Exception {
		MockMultipartFile image = new MockMultipartFile("file", "표지.png", "image/png", new byte[] {1, 2, 3});
		String json = mockMvc.perform(multipart("/lesson13/files").file(image))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.url", startsWith("/lesson13/files/")))
				.andReturn().getResponse().getContentAsString();
		String url = json.replaceAll(".*\"url\"\\s*:\\s*\"([^\"]+)\".*", "$1");

		mockMvc.perform(get(url))
				.andExpect(status().isOk())
				.andExpect(content().contentType(MediaType.IMAGE_PNG))
				.andExpect(content().bytes(new byte[] {1, 2, 3}));

		MockMultipartFile script = new MockMultipartFile("file", "hack.sh", "text/plain", "rm -rf /".getBytes());
		mockMvc.perform(multipart("/lesson13/files").file(script)).andExpect(status().isBadRequest());
		mockMvc.perform(get("/lesson13/files/..%2F..%2Fbuild.gradle")).andExpect(status().isBadRequest());
	}

	// ----- AWS 3장: 헬스 체크 -----
	@Test
	void health() throws Exception {
		mockMvc.perform(get("/actuator/health"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.status").value("UP"));
	}
}
