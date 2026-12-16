package com.example.demo.lesson6;

import org.springframework.stereotype.Component;

/*
 * 두 번째 구현. 빈 이름은 클래스 이름의 첫 글자를 소문자로 바꾼 "formalFormatter" 가 돼요.
 * @Qualifier("formalFormatter") 로 콕 집어서 받을 수 있어요. (GreetingService 참고)
 */
@Component
public class FormalFormatter implements MessageFormatter {

	@Override
	public String format(String name) {
		return name + " 님, 안녕하십니까.";
	}
}
