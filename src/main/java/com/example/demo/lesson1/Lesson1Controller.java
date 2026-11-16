package com.example.demo.lesson1;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/*
 * ===== 1강: 요청 받고 응답하기 =====
 *
 * 웹 서버가 하는 일은 딱 하나입니다.
 *   "요청(Request)이 오면 → 응답(Response)을 돌려준다"
 *
 * 브라우저 주소창에 http://localhost:8080/lesson1/hello 를 치면
 *   - localhost:8080  → 내 컴퓨터에서 돌고 있는 스프링 서버
 *   - /lesson1/hello  → 그 서버 안의 "어느 메서드"를 실행할지 정하는 주소
 *
 * @RestController
 *   "이 클래스는 요청을 받는 창구야" 라고 스프링에게 알려주는 표시(어노테이션).
 *   스프링이 서버를 켤 때 이 표시가 붙은 클래스를 자동으로 찾아서 등록합니다.
 *   그래서 우리가 new Lesson1Controller() 를 직접 할 필요가 없어요.
 *
 * @RequestMapping("/lesson1")
 *   이 클래스 안의 모든 주소 앞에 /lesson1 을 붙여줍니다.
 */
@RestController
@RequestMapping("/lesson1")
public class Lesson1Controller {

	/*
	 * @GetMapping("/hello")
	 *   GET 방식으로 /lesson1/hello 가 들어오면 이 메서드를 실행.
	 *   (브라우저 주소창에 치는 건 전부 GET 요청입니다)
	 *
	 * return 한 값이 그대로 브라우저 화면에 나옵니다.
	 *
	 * 테스트: http://localhost:8080/lesson1/hello
	 */
	@GetMapping("/hello")
	public String hello() {
		return "안녕하세요! 첫 스프링 API 입니다.";
	}

	/*
	 * @PathVariable — 주소 "경로" 안에 들어있는 값을 꺼내기
	 *
	 *   /lesson1/users/철수   →  name = "철수"
	 *   /lesson1/users/영희   →  name = "영희"
	 *
	 * {name} 부분이 변수 자리이고, 같은 이름의 파라미터에 값이 들어옵니다.
	 * 주로 "특정 대상 하나"를 가리킬 때 씁니다. (예: 3번 게시글 → /posts/3)
	 *
	 * 테스트: http://localhost:8080/lesson1/users/철수
	 */
	@GetMapping("/users/{name}")
	public String user(@PathVariable String name) {
		return name + "님의 페이지입니다.";
	}

	/*
	 * @RequestParam — 주소 뒤 "?키=값" 부분(쿼리 파라미터)을 꺼내기
	 *
	 *   /lesson1/search?keyword=스프링&page=2
	 *     → keyword = "스프링", page = 2
	 *
	 * 숫자 타입(int)으로 받으면 스프링이 "2" 문자열을 숫자 2로 바꿔줍니다.
	 * defaultValue 를 주면 값이 안 왔을 때 기본값을 씁니다.
	 * 주로 "검색 조건, 옵션"을 넘길 때 씁니다.
	 *
	 * 테스트: http://localhost:8080/lesson1/search?keyword=스프링
	 *        http://localhost:8080/lesson1/search?keyword=스프링&page=3
	 */
	@GetMapping("/search")
	public String search(
			@RequestParam String keyword,
			@RequestParam(defaultValue = "1") int page
	) {
		return "'" + keyword + "' 검색 결과 " + page + "페이지";
	}
}
