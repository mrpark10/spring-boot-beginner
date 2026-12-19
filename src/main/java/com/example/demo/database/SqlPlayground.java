package com.example.demo.database;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * ===== 데이터베이스 과정: SQL 놀이터 =====
 *
 * MySQL 을 설치하지 않아도 SQL 을 바로 연습할 수 있게 만든 실행기예요.
 *   1. 메모리에 새 DB(H2, MySQL 흉내 모드)를 만들고
 *   2. sql/library-schema.sql (테이블) → sql/library-data.sql (데이터) 를 넣고
 *   3. sql/chXX-*.sql 의 SQL 을 한 문장씩 실행해서 결과를 표로 보여줘요.
 *
 * ▶ 실행 방법
 *   - IntelliJ: 아래 CHAPTER 값을 "ch02" 처럼 바꾸고 main 옆 ▶ 클릭
 *   - 터미널  : ./gradlew -q runSql --args=ch02
 *
 * 내가 쓴 SQL 을 실행하고 싶으면?
 *   src/main/resources/sql/my.sql 파일을 만들고 CHAPTER = "my" 로 바꾸세요.
 *   과제 파일(sql/homework/hw02.sql 등)은 --args=hw02 로 실행해요.
 */
public class SqlPlayground {

	/** 실행할 장. "ch02" → sql/ch02-*.sql */
	static final String CHAPTER = "ch02";

	private static final int MAX_ROWS = 30;

	public static void main(String[] args) throws Exception {
		run(args.length > 0 ? args[0] : CHAPTER);
	}

	/** 장 하나를 새 DB 에서 처음부터 실행해요. */
	public static void run(String chapter) throws SQLException, IOException {
		try (Connection conn = newLibraryDb()) {
			String file = findFile(chapter);
			System.out.println("📂 " + file + "  (오늘 = 2026-12-01 이라고 생각해요)\n");
			for (Step step : parse(read(file))) {
				execute(conn, step, true);
			}
		}
	}

	/** 도서관 테이블과 데이터가 들어 있는 새 메모리 DB. 다른 예제(DbCh10 등)도 이걸 써요. */
	public static Connection newLibraryDb() throws SQLException, IOException {
		// 이름이 매번 다르면 서로 섞이지 않는 새 DB 가 돼요
		String url = "jdbc:h2:mem:play" + System.nanoTime()
				+ ";MODE=MySQL;DATABASE_TO_LOWER=TRUE";
		Connection conn = DriverManager.getConnection(url, "sa", "");
		for (String setup : List.of("sql/library-schema.sql", "sql/library-data.sql")) {
			for (Step step : parse(read(setup))) {
				execute(conn, step, false);
			}
		}
		return conn;
	}

	/** SQL 한 문장과 그 위에 적힌 설명(-- 주석). display 는 줄 끝 주석까지 포함한 원래 모습 */
	record Step(String comment, String display, String sql) {
	}

	static List<Step> parse(String text) {
		List<Step> steps = new ArrayList<>();
		StringBuilder comment = new StringBuilder();
		StringBuilder sql = new StringBuilder();
		StringBuilder display = new StringBuilder();
		for (String line : text.split("\n")) {
			String trimmed = line.strip();
			if (sql.isEmpty() && trimmed.startsWith("--")) {
				comment.append(trimmed.substring(2).strip()).append('\n');
				continue;
			}
			if (sql.isEmpty() && trimmed.isEmpty()) {
				if (!comment.isEmpty() && !comment.toString().endsWith("\n\n")) {
					comment.append('\n');
				}
				continue;
			}
			String code = line.replaceAll("\\s--.*$", "");  // 줄 끝 주석은 실행할 때 빼요
			sql.append(code).append('\n');
			display.append(line).append('\n');
			if (code.strip().endsWith(";")) {
				steps.add(new Step(comment.toString().strip(), display.toString().strip(), sql.toString().strip()));
				comment.setLength(0);
				sql.setLength(0);
				display.setLength(0);
			}
		}
		if (!comment.toString().isBlank()) {
			steps.add(new Step(comment.toString().strip(), "", ""));  // 맨 끝 설명만 있는 경우
		}
		return steps;
	}

	static void execute(Connection conn, Step step, boolean print) throws SQLException {
		if (print && !step.comment().isEmpty()) {
			System.out.println("💬 " + step.comment().replace("\n", "\n   "));
		}
		if (step.sql().isEmpty()) {
			return;
		}
		String sql = toH2(step.sql().substring(0, step.sql().length() - 1));  // 끝의 ; 빼기
		if (print) {
			System.out.println("🟦 " + step.display().replace("\n", "\n   "));
		}
		try (Statement st = conn.createStatement()) {
			boolean hasRows = st.execute(sql);
			if (!print) {
				return;
			}
			if (hasRows) {
				try (ResultSet rs = st.getResultSet()) {
					if (sql.strip().toUpperCase().startsWith("EXPLAIN")) {
						printPlan(rs);
					} else {
						printTable(rs);
					}
				}
			} else {
				int count = st.getUpdateCount();
				String verb = sql.strip().split("\\s+")[0].toUpperCase();
				if (count > 0) {
					System.out.println("✅ " + count + "줄 바뀌었어요");
				} else if (verb.equals("UPDATE") || verb.equals("DELETE")) {
					System.out.println("⚠️ 0줄 바뀌었어요 (조건에 맞는 줄이 없어요)");
				} else {
					System.out.println("✅ 완료");
				}
			}
		} catch (SQLException e) {
			if (!print) {
				throw e;
			}
			// 일부러 에러를 보여주는 예제도 있어서, 멈추지 않고 이유만 보여줘요
			System.out.println("❌ 에러: " + e.getMessage().split("\n")[0]);
		}
		if (print) {
			System.out.println();
		}
	}

	/**
	 * MySQL 과 H2 가 다르게 쓰는 문법 맞추기.
	 * MySQL: DATEDIFF(끝, 시작)  →  H2: DATEDIFF('DAY', 시작, 끝)
	 * 강의에서는 MySQL 문법으로 배우고, 실행할 때만 여기서 살짝 바꿔요.
	 */
	public static String toH2(String sql) {
		return sql.replaceAll("(?i)DATEDIFF\\(\\s*([^,()']+?)\\s*,\\s*([^,()]+?)\\s*\\)", "DATEDIFF('DAY', $2, $1)")
				.replaceAll("(?i)DATEDIFF\\(\\s*('[0-9-]+')\\s*,\\s*([^,()]+?)\\s*\\)", "DATEDIFF('DAY', $2, $1)");
	}

	/** EXPLAIN 결과에서 "어떻게 찾는지" 부분만 뽑아서 쉽게 보여줘요. */
	static void printPlan(ResultSet rs) throws SQLException {
		while (rs.next()) {
			java.util.regex.Matcher m = java.util.regex.Pattern.compile("/\\*\\s*public\\.([^:*\\s]+)")
					.matcher(rs.getString(1));
			while (m.find()) {
				String how = m.group(1);
				if (how.endsWith("tableScan")) {
					System.out.println("🐢 " + how + " → 인덱스 없이 처음부터 끝까지 전부 훑어요");
				} else {
					System.out.println("🚀 " + how + " → 인덱스로 바로 찾아가요");
				}
			}
		}
	}

	static void printTable(ResultSet rs) throws SQLException {
		ResultSetMetaData meta = rs.getMetaData();
		int cols = meta.getColumnCount();
		List<String[]> rows = new ArrayList<>();
		String[] header = new String[cols];
		for (int i = 0; i < cols; i++) {
			header[i] = meta.getColumnLabel(i + 1);
		}
		int total = 0;
		while (rs.next()) {
			total++;
			if (rows.size() < MAX_ROWS) {
				String[] row = new String[cols];
				for (int i = 0; i < cols; i++) {
					Object value = rs.getObject(i + 1);
					row[i] = value == null ? "NULL" : value.toString();
				}
				rows.add(row);
			}
		}
		int[] widths = new int[cols];
		for (int i = 0; i < cols; i++) {
			widths[i] = width(header[i]);
			for (String[] row : rows) {
				widths[i] = Math.max(widths[i], width(row[i]));
			}
		}
		String line = border(widths);
		System.out.println(line);
		System.out.println(rowText(header, widths));
		System.out.println(line);
		for (String[] row : rows) {
			System.out.println(rowText(row, widths));
		}
		System.out.println(line);
		System.out.println("(" + total + "줄" + (total > MAX_ROWS ? ", 앞의 " + MAX_ROWS + "줄만 표시" : "") + ")");
	}

	private static String border(int[] widths) {
		StringBuilder sb = new StringBuilder("+");
		for (int w : widths) {
			sb.append("-".repeat(w + 2)).append('+');
		}
		return sb.toString();
	}

	private static String rowText(String[] cells, int[] widths) {
		StringBuilder sb = new StringBuilder("|");
		for (int i = 0; i < cells.length; i++) {
			sb.append(' ').append(cells[i]).append(" ".repeat(widths[i] - width(cells[i]))).append(" |");
		}
		return sb.toString();
	}

	/** 한글은 영어보다 두 칸 넓게 보여서, 표가 어긋나지 않게 2칸으로 세요. */
	static int width(String s) {
		int w = 0;
		for (int cp : s.codePoints().toArray()) {
			boolean wide = (cp >= 0x1100 && cp <= 0x115F) || (cp >= 0x2E80 && cp <= 0xA4CF)
					|| (cp >= 0xAC00 && cp <= 0xD7A3) || (cp >= 0xF900 && cp <= 0xFAFF)
					|| (cp >= 0xFF00 && cp <= 0xFF60) || (cp >= 0xFFE0 && cp <= 0xFFE6);
			w += wide ? 2 : 1;
		}
		return w;
	}

	static String findFile(String chapter) throws IOException {
		if (chapter.equals("my")) {
			return "sql/my.sql";
		}
		if (chapter.startsWith("hw")) {  // 과제: hw02 → sql/homework/hw02.sql
			return "sql/homework/" + chapter + ".sql";
		}
		for (String name : List.of("ch01-first", "ch02-select", "ch03-functions", "ch04-modify", "ch05-create",
				"ch06-relations", "ch07-join", "ch08-subquery", "ch09-normalize", "ch10-index",
				"ch11-transaction", "ch99-practice")) {
			if (name.startsWith(chapter)) {
				return "sql/" + name + ".sql";
			}
		}
		throw new IOException("그런 장이 없어요: " + chapter + " (예: ch02)");
	}

	static String read(String path) throws IOException {
		try (InputStream in = SqlPlayground.class.getClassLoader().getResourceAsStream(path)) {
			if (in == null) {
				throw new IOException("파일이 없어요: src/main/resources/" + path);
			}
			return new String(in.readAllBytes(), StandardCharsets.UTF_8);
		}
	}
}
