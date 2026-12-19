package com.example.demo.homework;

import java.nio.charset.StandardCharsets;

import org.junit.jupiter.api.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.annotation.Transactional;

/**
 * ===== 과제 채점기의 공통 부모 =====
 *
 * 이 폴더의 HwNGrader 들은 "내가 만든 API 에 가짜 요청을 보내서 답이 맞는지" 확인해요. (11강 MockMvc)
 *   ./gradlew homework -Phw=1   → 1강 과제만 채점
 *   ./gradlew homework          → 전체 채점
 *
 * @Tag("homework") 가 붙은 테스트는 평소 ./gradlew test 에서는 빠져요.
 * (아직 안 푼 과제 때문에 전체 테스트가 빨개지면 안 되니까요)
 *
 * 채점기는 고치지 마세요! 고칠 곳은 src/main/java/com/example/demo/homework 의 과제 파일이에요.
 */
@Tag("homework")
@SpringBootTest(properties = "library.upload-dir=build/homework-uploads")
@AutoConfigureMockMvc
@Transactional
public abstract class HomeworkGrader {

	@Autowired
	protected MockMvc mockMvc;

	/** 응답 본문을 한글이 깨지지 않게 글자로 꺼내요. */
	protected static String body(ResultActions result) throws Exception {
		return result.andReturn().getResponse().getContentAsString(StandardCharsets.UTF_8);
	}
}
