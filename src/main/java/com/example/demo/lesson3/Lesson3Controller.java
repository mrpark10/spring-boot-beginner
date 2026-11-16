package com.example.demo.lesson3;

import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/*
 * ===== 3강: 로직 넣기 + 상태코드 =====
 *
 * HTTP 응답에는 내용(body) 말고도 "상태코드"가 같이 갑니다.
 *   200 OK           → 성공
 *   400 Bad Request  → 요청이 잘못됨 (클라이언트 잘못)
 *   404 Not Found    → 찾는 게 없음
 *   500 Server Error → 서버 코드가 터짐 (서버 잘못)
 *
 * Flutter 앱에서 response.statusCode 로 확인하던 그 숫자예요.
 *
 * 지금까지처럼 그냥 return 하면 항상 200 입니다.
 * 상태코드를 직접 정하고 싶으면 ResponseEntity 로 감싸서 돌려줍니다.
 */
@RestController
@RequestMapping("/lesson3")
public class Lesson3Controller {

	/*
	 * BMI 계산기
	 *
	 * 테스트 (정상): http://localhost:8080/lesson3/bmi?height=175&weight=70
	 * 테스트 (에러): http://localhost:8080/lesson3/bmi?height=0&weight=70
	 */
	@GetMapping("/bmi")
	public ResponseEntity<Map<String, Object>> bmi(
			@RequestParam double height,
			@RequestParam double weight
	) {
		// 1) 입력값 검사: 잘못된 값이면 400 에러로 돌려보내기
		if (height <= 0 || weight <= 0) {
			return ResponseEntity
					.badRequest()  // 400
					.body(Map.of("error", "키와 몸무게는 0보다 커야 합니다."));
		}

		// 2) 계산 (키는 cm → m 로 바꿔서)
		double meter = height / 100;
		double bmi = weight / (meter * meter);

		// 3) 결과에 따라 분류
		String level;
		if (bmi < 18.5) {
			level = "저체중";
		} else if (bmi < 23) {
			level = "정상";
		} else if (bmi < 25) {
			level = "과체중";
		} else {
			level = "비만";
		}

		// 4) 200 OK 로 결과 돌려주기
		return ResponseEntity.ok(Map.of(
				"bmi", Math.round(bmi * 10) / 10.0,  // 소수점 한 자리
				"level", level
		));
	}
}
