package com.example.demo.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * ===== 데이터베이스 11장: 트랜잭션과 동시성 실험 =====
 *
 * 실험 1. 롤백: 중간에 실패하면 앞의 작업도 없던 일이 돼요
 * 실험 2. 격리: 다른 사람이 아직 COMMIT 안 한 값은 안 보여요
 * 실험 3. 갱신 분실: 100명이 동시에 "재고 읽고 → 빼고 → 쓰기" 를 하면?
 *         😱 읽고-계산-쓰기 (자바에서 계산)  vs  ✅ UPDATE stock = stock - 1 WHERE stock > 0 (DB 가 한 번에)
 */
public class DbCh11Transaction {

	static final String URL = "jdbc:h2:mem:tx;MODE=MySQL;DATABASE_TO_LOWER=TRUE;DB_CLOSE_DELAY=-1;LOCK_TIMEOUT=10000";

	public static void main(String[] args) throws Exception {
		try (Connection setup = DriverManager.getConnection(URL, "sa", "");
				Statement st = setup.createStatement()) {
			st.execute("CREATE TABLE books (id INT PRIMARY KEY, title VARCHAR(50), stock INT)");
			st.execute("CREATE TABLE loans (id INT AUTO_INCREMENT PRIMARY KEY, book_id INT NOT NULL REFERENCES books(id))");
			st.execute("INSERT INTO books VALUES (1, '코스모스', 1), (2, '인기 신간', 50)");

			experiment1Rollback();
			experiment2Isolation();
			experiment3LostUpdate();
		}
	}

	static void experiment1Rollback() throws SQLException {
		System.out.println("===== 실험 1. 롤백 =====");
		try (Connection conn = DriverManager.getConnection(URL, "sa", "")) {
			conn.setAutoCommit(false);  // 트랜잭션 시작! (자동 확정 끄기)
			try (Statement st = conn.createStatement()) {
				st.executeUpdate("UPDATE books SET stock = stock - 1 WHERE id = 1");
				System.out.println("① 재고 -1 했어요 (아직 확정 아님)");
				st.executeUpdate("INSERT INTO loans (book_id) VALUES (999)");  // 없는 책 → 에러!
				conn.commit();
			} catch (SQLException e) {
				System.out.println("② 대출 기록에서 에러: 없는 책 번호예요");
				conn.rollback();
				System.out.println("③ ROLLBACK! 재고 -1 도 없던 일로");
			}
		}
		System.out.println("   → 지금 재고: " + stock(1) + "권 (그대로 1권이면 성공)\n");
	}

	static void experiment2Isolation() throws SQLException {
		System.out.println("===== 실험 2. 격리 (READ COMMITTED) =====");
		try (Connection a = DriverManager.getConnection(URL, "sa", "");
				Connection b = DriverManager.getConnection(URL, "sa", "")) {
			a.setAutoCommit(false);
			try (Statement st = a.createStatement()) {
				st.executeUpdate("UPDATE books SET title = '코스모스 (개정판)' WHERE id = 1");
			}
			System.out.println("A: 제목을 바꿨어요 (아직 COMMIT 안 함)");
			System.out.println("B: 제목을 읽으면? → " + title(b) + "   ← A 가 확정 전이라 옛날 값이 보여요");
			a.commit();
			System.out.println("A: COMMIT!");
			System.out.println("B: 다시 읽으면?  → " + title(b) + "\n");
		}
	}

	static void experiment3LostUpdate() throws Exception {
		System.out.println("===== 실험 3. 100명이 동시에 50권짜리 신간을 빌리면? =====");
		resetStock(50);
		int unsafe = rush(100, DbCh11Transaction::borrowUnsafe);
		System.out.printf("😱 읽고-계산-쓰기: 성공 %d명, 남은 재고 %d권  (50명만 성공해야 하는데...!)%n", unsafe, stock(2));

		resetStock(50);
		int safe = rush(100, DbCh11Transaction::borrowSafe);
		System.out.printf("✅ 원자적 UPDATE : 성공 %d명, 남은 재고 %d권%n", safe, stock(2));
		System.out.println("""

				💡 왜 이런 일이?  두 사람이 "동시에" 재고 50 을 읽고, 둘 다 49 를 써요 → 한 권이 사라짐(갱신 분실)
				   해결: ① UPDATE ... SET stock = stock - 1 WHERE stock > 0  (DB 가 한 번에 처리)
				         ② SELECT ... FOR UPDATE (비관적 락) / version 칸 (낙관적 락)
				""");
	}

	interface Borrow {
		boolean run(Connection conn) throws SQLException;
	}

	// 😱 위험: 자바에서 읽고 → 계산하고 → 쓰기. 사이에 다른 사람이 끼어들 수 있어요
	static boolean borrowUnsafe(Connection conn) throws SQLException {
		int current;
		try (Statement st = conn.createStatement(); ResultSet rs = st.executeQuery("SELECT stock FROM books WHERE id = 2")) {
			rs.next();
			current = rs.getInt(1);
		}
		if (current <= 0) {
			return false;
		}
		Thread.onSpinWait();  // (일부러 아주 잠깐 틈을 줘요)
		try (PreparedStatement ps = conn.prepareStatement("UPDATE books SET stock = ? WHERE id = 2")) {
			ps.setInt(1, current - 1);
			ps.executeUpdate();
		}
		return true;
	}

	// ✅ 안전: "남아 있으면 1 빼기" 를 DB 가 한 문장으로. 바뀐 줄 수(1 또는 0)로 성공 판단
	static boolean borrowSafe(Connection conn) throws SQLException {
		try (Statement st = conn.createStatement()) {
			return st.executeUpdate("UPDATE books SET stock = stock - 1 WHERE id = 2 AND stock > 0") == 1;
		}
	}

	static int rush(int people, Borrow borrow) throws Exception {
		AtomicInteger success = new AtomicInteger();
		CountDownLatch ready = new CountDownLatch(1);
		ExecutorService pool = Executors.newFixedThreadPool(20);
		CountDownLatch done = new CountDownLatch(people);
		for (int i = 0; i < people; i++) {
			pool.submit(() -> {
				try (Connection conn = DriverManager.getConnection(URL, "sa", "")) {
					ready.await();  // 다 같이 "땅!" 하고 출발
					if (borrow.run(conn)) {
						success.incrementAndGet();
					}
				} catch (Exception e) {
					// 실패한 사람은 그냥 못 빌린 걸로
				} finally {
					done.countDown();
				}
			});
		}
		ready.countDown();
		done.await();
		pool.shutdown();
		return success.get();
	}

	static void resetStock(int stock) throws SQLException {
		try (Connection conn = DriverManager.getConnection(URL, "sa", ""); Statement st = conn.createStatement()) {
			st.executeUpdate("UPDATE books SET stock = " + stock + " WHERE id = 2");
		}
	}

	static int stock(int id) throws SQLException {
		try (Connection conn = DriverManager.getConnection(URL, "sa", "");
				Statement st = conn.createStatement();
				ResultSet rs = st.executeQuery("SELECT stock FROM books WHERE id = " + id)) {
			rs.next();
			return rs.getInt(1);
		}
	}

	static String title(Connection conn) throws SQLException {
		try (Statement st = conn.createStatement(); ResultSet rs = st.executeQuery("SELECT title FROM books WHERE id = 1")) {
			rs.next();
			return rs.getString(1);
		}
	}
}
