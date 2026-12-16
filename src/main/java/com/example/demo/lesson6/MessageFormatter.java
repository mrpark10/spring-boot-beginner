package com.example.demo.lesson6;

/*
 * ===== 6강: 인터페이스 = "콘센트 모양" =====
 *
 * "인사말을 만들어 줘" 라는 약속(모양)만 정해 둡니다.
 * 실제로 어떻게 만드는지는 구현 클래스(플러그)가 정해요.
 *   - FriendlyFormatter : "철수야 안녕! 👋"
 *   - FormalFormatter   : "철수 님, 안녕하십니까."
 */
public interface MessageFormatter {
	String format(String name);
}
