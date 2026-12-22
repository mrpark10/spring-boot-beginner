package com.example.demo.perf;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.jdbc.core.JdbcTemplate;

import com.example.demo.lesson8.Book;
import com.example.demo.lesson8.BookJpaRepository;

/** 5장: 같은 SQL 인데 H2 는 대소문자를 구별해요 → MySQL 과 결과가 달라요 (MySqlContainerTest 와 비교) */
@DataJpaTest
class H2CaseSensitivityTest {

	@Autowired
	JdbcTemplate jdbcTemplate;
	@Autowired
	BookJpaRepository bookJpaRepository;

	@Test
	void H2_는_대소문자를_구별한다() {
		bookJpaRepository.saveAndFlush(new Book("Clean Code", "Robert Martin", 33000, 1));
		Integer count = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM books WHERE title = 'clean code'", Integer.class);
		assertThat(count).as("H2: 'clean code' != 'Clean Code'").isZero();
	}
}
