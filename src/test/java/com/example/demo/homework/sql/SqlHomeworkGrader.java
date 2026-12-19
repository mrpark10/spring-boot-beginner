package com.example.demo.homework.sql;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.fail;

import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.TestFactory;

import com.example.demo.database.SqlPlayground;

/**
 * ===== SQL 과제 채점기 =====
 *
 * src/main/resources/sql/homework/hwXX.sql 의 [번호] 아래에 쓴 SQL 을
 * 새 도서관 DB 에서 실행하고, 정답 SQL 의 결과와 비교해요.
 *   - 칸 이름(별칭)은 안 봐요. 칸 개수, 값, (정답에 ORDER BY 가 있으면) 순서를 봐요.
 *   - 데이터를 바꾸는 문제(4장)는 실행한 "뒤의 표 상태" 를 비교해요.
 *
 * ▶ ./gradlew homework -Phw=sql
 */
@Tag("homework")
@DisplayName("SQL 과제")
class SqlHomeworkGrader {

	/** 정답. check 가 있으면 내 SQL 을 실행한 뒤 check 결과를 비교해요. */
	record Answer(String sql, String check) {
		static Answer select(String sql) {
			return new Answer(sql, null);
		}
	}

	private static final Map<String, Map<Integer, Answer>> ANSWERS = new LinkedHashMap<>();

	static {
		ANSWERS.put("hw02", Map.of(
				1, Answer.select("SELECT title, price FROM books WHERE category_id = 1 ORDER BY price"),
				2, Answer.select("SELECT name, email FROM members WHERE grade = 'VIP' AND city = '대전'"),
				3, Answer.select("SELECT title, published_year FROM books WHERE published_year < 2000 OR published_year IS NULL ORDER BY published_year"),
				4, Answer.select("SELECT title, stock FROM books ORDER BY stock DESC, title LIMIT 3"),
				5, Answer.select("SELECT name FROM members WHERE email LIKE '%u%'")));
		ANSWERS.put("hw03", Map.of(
				1, Answer.select("SELECT COUNT(*) FROM loans WHERE returned_at IS NULL"),
				2, Answer.select("SELECT category_id, SUM(stock) AS s FROM books GROUP BY category_id ORDER BY s DESC"),
				3, Answer.select("SELECT book_id, COUNT(*) AS c FROM loans GROUP BY book_id HAVING COUNT(*) >= 2 ORDER BY c DESC, book_id"),
				4, Answer.select("SELECT grade, COUNT(*), MIN(birth_year) FROM members GROUP BY grade ORDER BY grade"),
				5, Answer.select("""
						SELECT id, due_date, returned_at,
						       CASE WHEN returned_at IS NULL THEN '대출중'
						            WHEN returned_at > due_date THEN '늦게반납'
						            ELSE '정상반납' END
						FROM loans ORDER BY id"""),
				6, Answer.select("SELECT MONTH(loaned_at) AS m, COUNT(*) FROM loans GROUP BY MONTH(loaned_at) ORDER BY m"),
				7, Answer.select("SELECT member_id, COUNT(*) FROM loans GROUP BY member_id HAVING COUNT(*) >= 3")));
		ANSWERS.put("hw04", Map.of(
				1, new Answer("INSERT INTO members (name, email, birth_year, city, joined_at) VALUES ('한가람', 'garam@example.com', 2010, '대전', '2026-12-01')",
						"SELECT name, email, grade, city, birth_year, joined_at FROM members WHERE email = 'garam@example.com'"),
				2, new Answer("UPDATE books SET price = price * 1.1 WHERE category_id = 5",
						"SELECT id, price FROM books ORDER BY id"),
				3, new Answer("UPDATE loans SET returned_at = '2026-12-01' WHERE returned_at IS NULL AND due_date < '2026-12-01'",
						"SELECT id, returned_at FROM loans ORDER BY id")));
		ANSWERS.put("hw07", Map.of(
				1, Answer.select("SELECT b.title, c.name FROM books b JOIN categories c ON b.category_id = c.id WHERE c.name = 'IT' ORDER BY b.price DESC"),
				2, Answer.select("""
						SELECT m.name, b.title, l.loaned_at FROM loans l
						JOIN members m ON l.member_id = m.id JOIN books b ON l.book_id = b.id
						WHERE m.name = '최지우' ORDER BY l.loaned_at"""),
				3, Answer.select("""
						SELECT b.title, COUNT(l.id) AS c FROM books b LEFT JOIN loans l ON b.id = l.book_id
						GROUP BY b.id, b.title ORDER BY c DESC, b.title LIMIT 3"""),
				4, Answer.select("SELECT c.name FROM categories c LEFT JOIN books b ON b.category_id = c.id AND b.price >= 25000 WHERE b.id IS NULL"),
				5, Answer.select("SELECT m.city, COUNT(l.id) AS c FROM members m JOIN loans l ON l.member_id = m.id GROUP BY m.city ORDER BY c DESC")));
		ANSWERS.put("hw08", Map.of(
				1, Answer.select("SELECT title, price FROM books WHERE price = (SELECT MAX(price) FROM books)"),
				2, Answer.select("SELECT name FROM members WHERE id NOT IN (SELECT member_id FROM loans WHERE returned_at > due_date)"),
				3, Answer.select("""
						SELECT m.name, b.title, l.loaned_at
						FROM (SELECT l.*, ROW_NUMBER() OVER (PARTITION BY member_id ORDER BY loaned_at DESC) AS rn FROM loans l) l
						JOIN members m ON l.member_id = m.id JOIN books b ON l.book_id = b.id
						WHERE l.rn = 1 ORDER BY m.id"""),
				4, Answer.select("""
						SELECT name, cnt, RANK() OVER (ORDER BY cnt DESC) AS r
						FROM (SELECT m.name, COUNT(l.id) AS cnt FROM members m LEFT JOIN loans l ON l.member_id = m.id
						      GROUP BY m.id, m.name) t
						ORDER BY r, name""")));
	}

	@TestFactory
	Stream<DynamicTest> grade() throws IOException {
		List<DynamicTest> tests = new ArrayList<>();
		for (var chapter : ANSWERS.entrySet()) {
			Map<Integer, String> mine = readMyAnswers(chapter.getKey());
			chapter.getValue().entrySet().stream()
					.sorted(Map.Entry.comparingByKey())
					.forEach(problem -> tests.add(DynamicTest.dynamicTest(
							chapter.getKey() + " [" + problem.getKey() + "]",
							() -> check(mine.getOrDefault(problem.getKey(), ""), problem.getValue()))));
		}
		return tests.stream();
	}

	private void check(String mySql, Answer answer) throws Exception {
		List<String> myStatements = split(mySql);
		if (myStatements.isEmpty()) {
			fail("아직 안 풀었어요 (SQL 끝에 ; 를 붙였는지도 확인)");
		}
		List<List<String>> expected = run(split(answer.sql() + ";"), answer.check());
		List<List<String>> actual;
		try {
			actual = run(myStatements, answer.check());
		} catch (SQLException e) {
			fail("SQL 실행 에러: " + e.getMessage().lines().findFirst().orElse(""));
			return;
		}
		assertThat(actual.isEmpty() ? 0 : actual.getFirst().size())
				.as("칸(열) 개수").isEqualTo(expected.isEmpty() ? 0 : expected.getFirst().size());
		boolean ordered = (answer.check() != null || answer.sql().toUpperCase().contains("ORDER BY"));
		if (ordered) {
			assertThat(actual).as("결과 (순서까지 비교)").isEqualTo(expected);
		} else {
			assertThat(actual).as("결과 (순서는 상관없음)").containsExactlyInAnyOrderElementsOf(expected);
		}
	}

	/** 새 DB 에서 문장들을 실행하고, check 가 있으면 check 결과를, 없으면 마지막 문장 결과를 돌려줘요. */
	private List<List<String>> run(List<String> statements, String check) throws Exception {
		try (Connection conn = SqlPlayground.newLibraryDb(); Statement st = conn.createStatement()) {
			List<List<String>> last = List.of();
			for (String sql : statements) {
				if (st.execute(SqlPlayground.toH2(sql))) {
					last = rows(st.getResultSet());
				}
			}
			if (check != null) {
				st.execute(check);
				return rows(st.getResultSet());
			}
			return last;
		}
	}

	private static List<List<String>> rows(ResultSet rs) throws SQLException {
		int columns = rs.getMetaData().getColumnCount();
		List<List<String>> rows = new ArrayList<>();
		while (rs.next()) {
			List<String> row = new ArrayList<>();
			for (int i = 1; i <= columns; i++) {
				Object value = rs.getObject(i);
				row.add(value instanceof Number n ? new BigDecimal(n.toString()).stripTrailingZeros().toPlainString()
						: String.valueOf(value));
			}
			rows.add(row);
		}
		return rows;
	}

	private static final Pattern MARKER = Pattern.compile("^--\\s*\\[(\\d+)\\]", Pattern.MULTILINE);

	/** [번호] 표시 사이에 있는 SQL 을 번호별로 모아요. */
	private static Map<Integer, String> readMyAnswers(String chapter) throws IOException {
		String path = "sql/homework/" + chapter + ".sql";
		String text;
		try (InputStream in = SqlHomeworkGrader.class.getClassLoader().getResourceAsStream(path)) {
			text = in == null ? "" : new String(in.readAllBytes(), StandardCharsets.UTF_8);
		}
		Map<Integer, String> answers = new HashMap<>();
		Matcher m = MARKER.matcher(text);
		List<int[]> marks = new ArrayList<>();
		while (m.find()) {
			marks.add(new int[] {Integer.parseInt(m.group(1)), m.start()});
		}
		for (int i = 0; i < marks.size(); i++) {
			int end = i + 1 < marks.size() ? marks.get(i + 1)[1] : text.length();
			answers.put(marks.get(i)[0], text.substring(marks.get(i)[1], end));
		}
		return answers;
	}

	/** 주석을 빼고 ; 로 문장을 나눠요. */
	private static List<String> split(String block) {
		StringBuilder code = new StringBuilder();
		for (String line : block.split("\n")) {
			if (!line.strip().startsWith("--")) {
				code.append(line.replaceAll("\\s--.*$", "")).append('\n');
			}
		}
		String text = code.toString().strip();
		if (!text.isEmpty() && !text.endsWith(";") && !block.contains(";")) {
			return List.of();  // ; 없이 쓴 건 아직 미완성으로 봐요
		}
		return Arrays.stream(text.split(";")).map(String::strip).filter(s -> !s.isEmpty()).toList();
	}
}
