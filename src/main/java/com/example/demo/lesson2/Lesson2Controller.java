package com.example.demo.lesson2;

import java.util.List;
import java.util.Map;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/*
 * ===== 2강: JSON으로 응답하기 =====
 *
 * 1강에서는 문자열(String)만 돌려줬죠.
 * 하지만 앱(Flutter)이나 웹 프론트는 보통 JSON 형식의 데이터를 받습니다.
 *
 *   {"name": "철수", "school": "대마고", "grade": 1}
 *
 * 스프링의 마법: 객체를 return 하면 → 자동으로 JSON으로 바꿔서 보냅니다.
 * (내부에서 Jackson 이라는 라이브러리가 이 변환을 해줘요)
 */
@RestController
@RequestMapping("/lesson2")
public class Lesson2Controller {

	/*
	 * 객체 하나 → JSON 객체 { ... }
	 *
	 * 테스트: http://localhost:8080/lesson2/student
	 * 결과:   {"name":"박준호","school":"대덕소프트웨어마이스터고","grade":1}
	 */
	@GetMapping("/student")
	public Student student() {
		return new Student("박준호", "대덕소프트웨어마이스터고", 1);
	}

	/*
	 * List → JSON 배열 [ ... ]
	 *
	 * 테스트: http://localhost:8080/lesson2/students
	 */
	@GetMapping("/students")
	public List<Student> students() {
		return List.of(
				new Student("김철수", "대마고", 1),
				new Student("이영희", "대마고", 2),
				new Student("박민수", "대마고", 3)
		);
	}

	/*
	 * 클래스를 만들기 귀찮을 때는 Map 으로도 JSON을 만들 수 있어요.
	 * (하지만 실무에선 오타 실수를 막으려고 보통 클래스/record 를 씁니다)
	 *
	 * 테스트: http://localhost:8080/lesson2/status
	 */
	@GetMapping("/status")
	public Map<String, Object> status() {
		return Map.of(
				"server", "running",
				"version", 1
		);
	}
}
