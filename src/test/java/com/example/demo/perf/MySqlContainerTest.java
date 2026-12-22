package com.example.demo.perf;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Map;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.jdbc.core.JdbcTemplate;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.mysql.MySQLContainer;

import com.example.demo.lesson8.Book;
import com.example.demo.lesson8.BookJpaRepository;

/**
 * ===== 테스트와 JPA 성능 5장: H2 말고 진짜 MySQL 로 테스트 =====
 *
 * H2 의 "MySQL 흉내 모드" 는 비슷할 뿐 똑같지 않아요. 운영이 MySQL 이면 테스트도 MySQL 로.
 *   - Flyway 마이그레이션(V1~V3)이 MySQL 에서도 되는지
 *   - 대소문자 비교처럼 DB 마다 다른 동작
 *   - EXPLAIN 으로 인덱스를 타는지 (10장)
 */
@Testcontainers(disabledWithoutDocker = true)
@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)   // H2 로 바꾸지 말고 컨테이너 쓰기
class MySqlContainerTest {

	@Container
	@ServiceConnection
	static MySQLContainer mysql = new MySQLContainer("mysql:8.4");

	@Autowired
	JdbcTemplate jdbcTemplate;
	@Autowired
	BookJpaRepository bookJpaRepository;

	@Test
	void Flyway_마이그레이션이_MySQL_에서도_된다() {
		Integer version = jdbcTemplate.queryForObject(
				"SELECT COUNT(*) FROM flyway_schema_history WHERE success = 1", Integer.class);
		assertThat(version).isEqualTo(3);
		assertThat(bookJpaRepository.count()).isEqualTo(5);
	}

	@Test
	void MySQL_은_기본으로_대소문자를_구별하지_않는다() {
		bookJpaRepository.saveAndFlush(new Book("Clean Code", "Robert Martin", 33000, 1));
		Integer count = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM books WHERE title = 'clean code'", Integer.class);
		assertThat(count).as("utf8mb4_0900_ai_ci: 'clean code' = 'Clean Code'").isEqualTo(1);
	}

	@Test
	void EXPLAIN_으로_인덱스_사용_확인() {
		Map<String, Object> withIndex = jdbcTemplate.queryForMap("EXPLAIN SELECT * FROM loans WHERE member_id = 1");
		Map<String, Object> noIndex = jdbcTemplate.queryForMap("EXPLAIN SELECT * FROM books WHERE title = '자바의 정석'");
		System.out.println("EXPLAIN loans: type=" + withIndex.get("type") + ", key=" + withIndex.get("key"));
		System.out.println("EXPLAIN books: type=" + noIndex.get("type") + ", key=" + noIndex.get("key"));
		assertThat(withIndex.get("key")).isEqualTo("idx_loans_member");   // 인덱스 사용
		assertThat(noIndex.get("type")).isEqualTo("ALL");                 // 처음부터 끝까지 다 훑기
	}
}
