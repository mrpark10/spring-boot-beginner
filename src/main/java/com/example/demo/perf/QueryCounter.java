package com.example.demo.perf;

import java.util.ArrayList;
import java.util.List;

import org.hibernate.resource.jdbc.spi.StatementInspector;

/*
 * ===== 테스트와 JPA 성능 7장: SQL 이 몇 번 나갔나 세는 도구 =====
 *
 * Hibernate 는 SQL 을 DB 로 보내기 직전에 StatementInspector 에게 "이거 보낼게요" 하고 보여 줘요.
 * 여기서 개수만 세고 SQL 은 그대로 돌려보내요. (application.properties 에 등록)
 *
 *   QueryCounter.start();
 *   ... JPA 코드 ...
 *   long n = QueryCounter.count();   // 그 사이에 나간 SQL 수
 *
 * 스레드마다 따로 세요 (ThreadLocal). 요청 하나 = 스레드 하나라서 요청별 개수가 돼요.
 */
public class QueryCounter implements StatementInspector {

	private static final ThreadLocal<List<String>> QUERIES = ThreadLocal.withInitial(ArrayList::new);

	@Override
	public String inspect(String sql) {
		QUERIES.get().add(sql);
		return sql;
	}

	public static void start() {
		QUERIES.get().clear();
	}

	public static int count() {
		return QUERIES.get().size();
	}

	public static List<String> queries() {
		return List.copyOf(QUERIES.get());
	}
}
