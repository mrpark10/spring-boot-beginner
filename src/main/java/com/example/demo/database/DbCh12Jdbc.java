package com.example.demo.database;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.SingleConnectionDataSource;

/**
 * ===== 데이터베이스 12장: 자바에서 SQL 보내기 — JDBC → JdbcTemplate =====
 *
 *   1. 날것의 JDBC   : 연결 → SQL 보내기 → 결과 한 줄씩 꺼내기 → 닫기 (코드가 길어요)
 *   2. 😱 SQL 인젝션  : 문자열을 + 로 이어 붙이면 해커가 SQL 을 끼워 넣어요
 *   3. ✅ PreparedStatement : ? 자리에 값만 따로 보내서 안전
 *   4. JdbcTemplate  : 스프링이 반복 코드(열고 닫기, 예외)를 대신. 한두 줄로 끝!
 *   (5. JPA 는 SQL 도 대신 써 줘요 → 스프링 강의 8강)
 */
public class DbCh12Jdbc {

	record Book(int id, String title, int price) {
	}

	public static void main(String[] args) throws Exception {
		try (Connection conn = SqlPlayground.newLibraryDb()) {
			System.out.println("===== 1. 날것의 JDBC =====");
			List<Book> books = new ArrayList<>();
			try (Statement st = conn.createStatement();
					ResultSet rs = st.executeQuery("SELECT id, title, price FROM books WHERE category_id = 2")) {
				while (rs.next()) {  // 결과를 한 줄씩 내려가며
					books.add(new Book(rs.getInt("id"), rs.getString("title"), rs.getInt("price")));
				}
			}
			books.forEach(b -> System.out.println("  " + b));

			System.out.println("\n===== 2. 😱 SQL 인젝션 =====");
			String hackerInput = "아무개' OR '1'='1";
			String dangerous = "SELECT name, email FROM members WHERE name = '" + hackerInput + "'";
			System.out.println("  만들어진 SQL: " + dangerous);
			System.out.println("  → 이름을 몰라도 '1'='1' 이 항상 참이라 회원 정보가 전부 털려요:");
			try (Statement st = conn.createStatement(); ResultSet rs = st.executeQuery(dangerous)) {
				while (rs.next()) {
					System.out.println("    🔓 " + rs.getString("name") + " " + rs.getString("email"));
				}
			}

			System.out.println("\n===== 3. ✅ PreparedStatement =====");
			try (PreparedStatement ps = conn.prepareStatement("SELECT name, email FROM members WHERE name = ?")) {
				ps.setString(1, hackerInput);  // 통째로 "글자" 로만 취급돼요
				try (ResultSet rs = ps.executeQuery()) {
					int count = 0;
					while (rs.next()) {
						count++;
					}
					System.out.println("  같은 입력으로 찾은 회원: " + count + "명 (안전!)");
				}
			}

			System.out.println("\n===== 4. JdbcTemplate =====");
			JdbcTemplate jdbc = new JdbcTemplate(new SingleConnectionDataSource(conn, true));

			// 한 줄 → 객체 여러 개 (RowMapper 람다)
			List<Book> cheap = jdbc.query("SELECT id, title, price FROM books WHERE price <= ? ORDER BY price",
					(rs, rowNum) -> new Book(rs.getInt("id"), rs.getString("title"), rs.getInt("price")),
					14000);
			cheap.forEach(b -> System.out.println("  " + b));

			// 값 하나
			Integer overdue = jdbc.queryForObject(
					"SELECT COUNT(*) FROM loans WHERE returned_at IS NULL AND due_date < ?", Integer.class, "2026-12-01");
			System.out.println("  연체 건수: " + overdue);

			// INSERT/UPDATE/DELETE → 바뀐 줄 수
			int changed = jdbc.update("UPDATE books SET price = price + ? WHERE category_id = ?", 1000, 5);
			System.out.println("  만화책 가격 1000원 인상: " + changed + "권");
		} catch (SQLException e) {
			System.out.println("DB 에러: " + e.getMessage());
		}
	}
}
