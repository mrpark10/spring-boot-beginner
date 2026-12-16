package com.example.demo.lesson6;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

/*
 * ===== 6강: 의존성 주입(DI) =====
 *
 * 이 클래스는 new FriendlyFormatter() 를 한 번도 안 해요!
 * 생성자에 "MessageFormatter 두 개 주세요" 라고 적어 두기만 하면
 * 스프링이 보관 중인 객체(빈)를 찾아서 넣어 줍니다. = 생성자 주입
 *
 *   friendly → @Primary 가 붙은 FriendlyFormatter
 *   formal   → @Qualifier 로 이름을 콕 집은 FormalFormatter
 *
 * Lombok 의 @RequiredArgsConstructor 를 안 쓰고 생성자를 직접 쓴 이유:
 *   @Qualifier 를 매개변수에 붙여야 해서예요. (생성자가 하나면 @Autowired 도 생략 가능)
 */
@Service
public class GreetingService {

	private final MessageFormatter friendly;
	private final MessageFormatter formal;
	private int count = 0;  // 빈은 "딱 하나" 라서 이 숫자를 모든 요청이 같이 씁니다 (싱글톤)

	public GreetingService(MessageFormatter friendly,
			@Qualifier("formalFormatter") MessageFormatter formal) {
		this.friendly = friendly;
		this.formal = formal;
	}

	public String greet(String name, boolean polite) {
		count++;
		return polite ? formal.format(name) : friendly.format(name);
	}

	public int getCount() {
		return count;
	}
}
