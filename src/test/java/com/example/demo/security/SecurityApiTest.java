package com.example.demo.security;

import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.nio.charset.StandardCharsets;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import com.jayway.jsonpath.JsonPath;

/**
 * ===== 시큐리티 11장: 보안 테스트 =====
 *
 *   httpBasic("이메일", "비번") → 진짜로 Basic 로그인해서 요청 (비밀번호 검사까지)
 *   user("이메일").roles("USER") → 로그인 "된 척" (비밀번호 검사 없이)
 *   jwt()                         → JWT 로 로그인 "된 척"
 *   @WithMockUser                 → 테스트 전체를 로그인 된 척 (세션 로그인처럼 → CSRF 필요!)
 *   csrf()                        → CSRF 토큰 붙이기
 */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class SecurityApiTest {

	@Autowired
	MockMvc mockMvc;

	// ----- 2·3장: 누구나 vs 로그인 필요 -----

	@Test
	void 공개_주소는_누구나() throws Exception {
		mockMvc.perform(get("/security/public/hello")).andExpect(status().isOk());
	}

	@Test
	void 로그인_안_하면_401_JSON() throws Exception {
		mockMvc.perform(get("/security/me"))
				.andExpect(status().isUnauthorized())
				.andExpect(jsonPath("$.code").value("UNAUTHORIZED"));
	}

	@Test
	void 기존_강의_주소는_시큐리티와_상관없이_열려_있다() throws Exception {
		mockMvc.perform(get("/lesson8/books")).andExpect(status().isOk());
		mockMvc.perform(post("/lesson4/todos").contentType(MediaType.APPLICATION_JSON)
				.content("{\"title\": \"t\", \"done\": false}")).andExpect(status().isOk());
	}

	// ----- 4·5장: 비밀번호 로그인 -----

	@Test
	void Basic_로그인_성공() throws Exception {
		mockMvc.perform(get("/security/me").with(httpBasic("user@example.com", "user1234")))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.email").value("user@example.com"))
				.andExpect(jsonPath("$.authorities", hasItem("ROLE_USER")))
				.andExpect(jsonPath("$.loginType").value("PASSWORD"));
	}

	@Test
	void 비밀번호가_틀리면_401() throws Exception {
		mockMvc.perform(get("/security/me").with(httpBasic("user@example.com", "wrong-password")))
				.andExpect(status().isUnauthorized());
	}

	@Test
	void 회원가입_후_로그인_그리고_비밀번호는_응답에_없다() throws Exception {
		mockMvc.perform(post("/security/auth/signup").contentType(MediaType.APPLICATION_JSON)
						.content("{\"email\": \"new@example.com\", \"password\": \"newpass123\", \"name\": \"새친구\"}"))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.role").value("USER"))
				.andExpect(jsonPath("$.password").doesNotExist());
		mockMvc.perform(get("/security/me").with(httpBasic("new@example.com", "newpass123")))
				.andExpect(status().isOk());
	}

	@Test
	void 회원가입_중복_409_짧은비번_400() throws Exception {
		mockMvc.perform(post("/security/auth/signup").contentType(MediaType.APPLICATION_JSON)
						.content("{\"email\": \"user@example.com\", \"password\": \"whatever123\", \"name\": \"x\"}"))
				.andExpect(status().isConflict());
		mockMvc.perform(post("/security/auth/signup").contentType(MediaType.APPLICATION_JSON)
						.content("{\"email\": \"short@example.com\", \"password\": \"123\", \"name\": \"x\"}"))
				.andExpect(status().isBadRequest());
	}

	// ----- 6장: 역할 -----

	@Test
	void USER_는_관리자_주소에서_403() throws Exception {
		mockMvc.perform(get("/security/admin/users").with(httpBasic("user@example.com", "user1234")))
				.andExpect(status().isForbidden())
				.andExpect(jsonPath("$.code").value("FORBIDDEN"));
	}

	@Test
	void ADMIN_은_계정_목록을_본다() throws Exception {
		mockMvc.perform(get("/security/admin/users").with(httpBasic("admin@example.com", "admin1234")))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$[*].email", hasItem("user@example.com")))
				.andExpect(jsonPath("$[0].password").doesNotExist());
	}

	@Test
	void PreAuthorize_는_서비스를_직접_불러도_막는다() throws Exception {
		mockMvc.perform(patch("/security/admin/users/1/role").with(user("x").roles("USER"))
						.contentType(MediaType.APPLICATION_JSON).content("{\"role\": \"ADMIN\"}"))
				.andExpect(status().isForbidden());
	}

	// ----- 7장: JWT -----

	@Test
	void 토큰_발급하고_그_토큰으로_요청() throws Exception {
		String json = mockMvc.perform(post("/security/auth/token").contentType(MediaType.APPLICATION_JSON)
						.content("{\"email\": \"admin@example.com\", \"password\": \"admin1234\"}"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.tokenType").value("Bearer"))
				.andExpect(jsonPath("$.expiresIn").value(1800))
				.andReturn().getResponse().getContentAsString(StandardCharsets.UTF_8);
		String token = JsonPath.read(json, "$.accessToken");

		mockMvc.perform(get("/security/me").header("Authorization", "Bearer " + token))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.email").value("admin@example.com"))
				.andExpect(jsonPath("$.authorities", hasItem("ROLE_ADMIN")))
				.andExpect(jsonPath("$.loginType").value("JWT"));
		mockMvc.perform(get("/security/admin/users").header("Authorization", "Bearer " + token))
				.andExpect(status().isOk());
	}

	@Test
	void 비밀번호가_틀리면_토큰을_안_준다() throws Exception {
		mockMvc.perform(post("/security/auth/token").contentType(MediaType.APPLICATION_JSON)
						.content("{\"email\": \"admin@example.com\", \"password\": \"nope\"}"))
				.andExpect(status().isUnauthorized());
	}

	@Test
	void 위조된_토큰은_401() throws Exception {
		String json = mockMvc.perform(post("/security/auth/token").contentType(MediaType.APPLICATION_JSON)
						.content("{\"email\": \"user@example.com\", \"password\": \"user1234\"}"))
				.andReturn().getResponse().getContentAsString(StandardCharsets.UTF_8);
		String token = JsonPath.read(json, "$.accessToken");
		String tampered = token.substring(0, token.length() - 3) + (token.endsWith("AAA") ? "BBB" : "AAA");
		mockMvc.perform(get("/security/me").header("Authorization", "Bearer " + tampered))
				.andExpect(status().isUnauthorized());
		mockMvc.perform(get("/security/me").header("Authorization", "Bearer not-a-token"))
				.andExpect(status().isUnauthorized());
	}

	// ----- 8장: 내 것만 -----

	@Test
	void 남의_메모는_못_지우고_관리자는_지운다() throws Exception {
		String json = mockMvc.perform(post("/security/memos").with(httpBasic("user@example.com", "user1234"))
						.contentType(MediaType.APPLICATION_JSON).content("{\"content\": \"유저 메모\"}"))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.ownerEmail").value("user@example.com"))
				.andReturn().getResponse().getContentAsString(StandardCharsets.UTF_8);
		int id = JsonPath.read(json, "$.id");

		mockMvc.perform(post("/security/auth/signup").contentType(MediaType.APPLICATION_JSON)
				.content("{\"email\": \"other@example.com\", \"password\": \"otherpass1\", \"name\": \"남\"}"));
		mockMvc.perform(get("/security/memos").with(httpBasic("other@example.com", "otherpass1")))
				.andExpect(jsonPath("$[*].content", not(hasItem("유저 메모"))));
		mockMvc.perform(delete("/security/memos/" + id).with(httpBasic("other@example.com", "otherpass1")))
				.andExpect(status().isForbidden());
		mockMvc.perform(delete("/security/memos/" + id).with(httpBasic("admin@example.com", "admin1234")))
				.andExpect(status().isNoContent());
	}

	@Test
	void jwt_로_로그인한_척() throws Exception {
		mockMvc.perform(get("/security/me").with(jwt().jwt(j -> j.subject("fake@example.com"))))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.email").value("fake@example.com"));
	}

	// ----- 10장: CSRF · CORS -----

	@Test
	@WithMockUser(username = "user@example.com")
	void 세션_로그인이면_CSRF_토큰이_필요하다() throws Exception {
		mockMvc.perform(post("/security/memos").contentType(MediaType.APPLICATION_JSON).content("{\"content\": \"x\"}"))
				.andExpect(status().isForbidden())
				.andExpect(jsonPath("$.code").value("CSRF_TOKEN_MISSING"));
		mockMvc.perform(post("/security/memos").with(csrf()).contentType(MediaType.APPLICATION_JSON).content("{\"content\": \"x\"}"))
				.andExpect(status().isCreated());
	}

	@Test
	void CORS_허용된_주소만() throws Exception {
		mockMvc.perform(options("/security/me")
						.header("Origin", "http://localhost:5173")
						.header("Access-Control-Request-Method", "GET")
						.header("Access-Control-Request-Headers", "Authorization"))
				.andExpect(status().isOk())
				.andExpect(header().string("Access-Control-Allow-Origin", "http://localhost:5173"));
		mockMvc.perform(options("/security/me")
						.header("Origin", "http://evil.example.com")
						.header("Access-Control-Request-Method", "GET"))
				.andExpect(status().isForbidden());
	}

	@Test
	void 로그인_화면이_있다() throws Exception {
		mockMvc.perform(get("/login"))
				.andExpect(status().isOk())
				.andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.content()
						.string(containsString("_csrf")));
	}
}
