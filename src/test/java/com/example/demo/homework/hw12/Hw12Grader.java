package com.example.demo.homework.hw12;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.http.MediaType;

import com.example.demo.homework.HomeworkGrader;
import com.example.demo.lesson8.Book;
import com.example.demo.lesson8.BookJpaRepository;
import com.example.demo.lesson9.MemberRepository;

@DisplayName("12강 과제")
@ExtendWith(OutputCaptureExtension.class)
class Hw12Grader extends HomeworkGrader {

	@Autowired
	BookJpaRepository bookJpaRepository;
	@Autowired
	MemberRepository memberRepository;

	@Test
	@DisplayName("1번: /lesson12/info 에 lateFeePerDay = 100")
	void lateFee() throws Exception {
		mockMvc.perform(get("/lesson12/info"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.library.lateFeePerDay").value(100));
	}

	private String borrow(long memberId, long bookId) {
		return "{\"memberId\": " + memberId + ", \"bookId\": " + bookId + "}";
	}

	private boolean hasLogLine(CapturedOutput output, String level, long memberId, long bookId) {
		return output.getAll().lines().anyMatch(line -> line.contains(level) && line.contains("LibraryService")
				&& line.contains(String.valueOf(memberId)) && line.contains(String.valueOf(bookId)));
	}

	@Test
	@DisplayName("3번: 대출 성공 INFO 로그 · 재고 없음 WARN 로그")
	void logs(CapturedOutput output) throws Exception {
		long memberId = memberRepository.findAll().getFirst().getId();
		long bookId = bookJpaRepository.saveAndFlush(new Book("로그 확인용 책", "테스트", 10000, 1)).getId();

		mockMvc.perform(post("/lesson9/loans").contentType(MediaType.APPLICATION_JSON).content(borrow(memberId, bookId)))
				.andExpect(status().is2xxSuccessful());
		assertThat(hasLogLine(output, "INFO", memberId, bookId))
				.as("LibraryService 의 INFO 로그 (회원 id " + memberId + ", 책 id " + bookId + " 포함)").isTrue();

		long otherMember = memberRepository.findAll().getLast().getId();
		mockMvc.perform(post("/lesson9/loans").contentType(MediaType.APPLICATION_JSON).content(borrow(otherMember, bookId)))
				.andExpect(status().isConflict());
		assertThat(hasLogLine(output, "WARN", otherMember, bookId))
				.as("LibraryService 의 WARN 로그 (회원 id " + otherMember + ", 책 id " + bookId + " 포함)").isTrue();
	}
}
