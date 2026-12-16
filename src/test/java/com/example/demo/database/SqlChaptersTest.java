package com.example.demo.database;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

/**
 * 데이터베이스 과정의 SQL 파일이 전부 잘 실행되는지 검사해요.
 *   - 설명에 ❌ 가 붙은 문장은 "일부러 에러를 보여주는 예제" → 에러가 나야 통과
 *   - 나머지는 에러 없이 실행돼야 통과
 */
class SqlChaptersTest {

	@ParameterizedTest
	@ValueSource(strings = {"ch01", "ch02", "ch03", "ch04", "ch05", "ch06", "ch07", "ch08", "ch09", "ch10", "ch11",
			"ch99"})
	void chapterRuns(String chapter) throws Exception {
		try (Connection conn = SqlPlayground.newLibraryDb()) {
			List<SqlPlayground.Step> steps = SqlPlayground.parse(SqlPlayground.read(SqlPlayground.findFile(chapter)));
			assertThat(steps).isNotEmpty();
			for (SqlPlayground.Step step : steps) {
				if (step.sql().isEmpty()) {
					continue;
				}
				if (step.comment().contains("❌")) {
					assertThatThrownBy(() -> SqlPlayground.execute(conn, step, false))
							.as("에러가 나야 하는 예제: %s", step.sql())
							.isInstanceOf(SQLException.class);
				} else {
					SqlPlayground.execute(conn, step, false);
				}
			}
		}
	}

	@ParameterizedTest
	@ValueSource(strings = {"DATEDIFF(returned_at, loaned_at)", "DATEDIFF('2026-12-01', l.due_date)"})
	void dateDiffIsTranslatedForH2(String mysql) {
		assertThat(SqlPlayground.toH2(mysql)).startsWith("DATEDIFF('DAY', ");
	}
}
