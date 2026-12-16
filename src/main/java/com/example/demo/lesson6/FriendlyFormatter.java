package com.example.demo.lesson6;

import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;

/*
 * @Component : "이 클래스로 객체(빈)를 하나 만들어서 보관해 줘" 라고 스프링에 부탁하는 스티커
 *             (@Service, @Repository, @RestController 도 사실 전부 @Component 의 친척이에요)
 *
 * @Primary   : MessageFormatter 구현이 두 개라서 스프링이 "누굴 넣지?" 하고 헷갈려요.
 *             이 스티커가 붙은 쪽이 "기본 선수" 가 됩니다.
 */
@Component
@Primary
public class FriendlyFormatter implements MessageFormatter {

	@Override
	public String format(String name) {
		return name + "야 안녕! 👋";
	}
}
