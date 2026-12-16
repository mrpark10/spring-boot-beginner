package com.example.demo.database;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;

/**
 * ===== 데이터베이스 10장: 인덱스가 있으면 얼마나 빨라질까? =====
 *
 * 회원을 10만 명 넣고, 이메일로 한 사람을 찾는 걸 1,000번 해 봐요.
 *   ① 인덱스 없이  → 매번 10만 줄을 처음부터 끝까지 훑어요 (🐢)
 *   ② 인덱스 만들고 → 정렬된 목차로 바로 찾아가요       (🚀)
 *
 * ▶ main 옆 실행 버튼, 또는 터미널에서
 *   ./gradlew -q runDb -Pdemo=DbCh10Index   (컴퓨터마다 숫자는 달라요)
 */
public class DbCh10Index {

	static final int MEMBERS = 100_000;
	static final int SEARCHES = 1_000;

	public static void main(String[] args) throws Exception {
		try (Connection conn = SqlPlayground.newLibraryDb()) {
			try (Statement st = conn.createStatement()) {
				st.execute("CREATE TABLE big_members (id INT PRIMARY KEY, email VARCHAR(100), city VARCHAR(20))");
			}

			// 10만 명 넣기: addBatch 로 모아서 한 번에 보내면 빨라요
			long start = System.currentTimeMillis();
			conn.setAutoCommit(false);
			try (PreparedStatement ps = conn.prepareStatement("INSERT INTO big_members VALUES (?, ?, ?)")) {
				String[] cities = {"대전", "세종", "서울", "부산", "광주"};
				for (int i = 1; i <= MEMBERS; i++) {
					ps.setInt(1, i);
					ps.setString(2, "user" + i + "@example.com");
					ps.setString(3, cities[i % cities.length]);
					ps.addBatch();
					if (i % 10_000 == 0) {
						ps.executeBatch();
					}
				}
			}
			conn.commit();
			conn.setAutoCommit(true);
			System.out.printf("📥 회원 %,d명 넣기: %,dms%n%n", MEMBERS, System.currentTimeMillis() - start);

			long noIndex = searchMany(conn);
			System.out.printf("🐢 인덱스 없이 %,d번 검색: %,dms%n", SEARCHES, noIndex);

			try (Statement st = conn.createStatement()) {
				st.execute("CREATE INDEX idx_big_email ON big_members (email)");
			}
			long withIndex = searchMany(conn);
			System.out.printf("🚀 인덱스 만들고 %,d번 검색: %,dms%n", SEARCHES, withIndex);
			System.out.printf("%n➡️  약 %,d배 빨라졌어요!%n", noIndex / Math.max(withIndex, 1));

			// 인덱스의 대가: 쓰기가 조금 느려져요 (목차도 같이 고쳐야 하니까)
			System.out.println("""

					💡 그럼 모든 칸에 인덱스를 만들면 되지 않나요?
					   - INSERT/UPDATE/DELETE 할 때마다 목차(인덱스)도 같이 고쳐야 해서 쓰기가 느려져요
					   - 디스크 공간도 더 써요
					   → WHERE, JOIN, ORDER BY 에 "자주" 나오는 칸에만 만들어요
					""");
		}
	}

	static long searchMany(Connection conn) throws Exception {
		long start = System.currentTimeMillis();
		try (PreparedStatement ps = conn.prepareStatement("SELECT id FROM big_members WHERE email = ?")) {
			for (int i = 0; i < SEARCHES; i++) {
				ps.setString(1, "user" + (i * 97 % MEMBERS + 1) + "@example.com");
				try (ResultSet rs = ps.executeQuery()) {
					rs.next();
				}
			}
		}
		return System.currentTimeMillis() - start;
	}
}
