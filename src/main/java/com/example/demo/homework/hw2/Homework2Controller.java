package com.example.demo.homework.hw2;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/*
 * ===== 2강 과제 — JSON 으로 응답하기 =====  (강의/02-JSON응답.md 연습 문제)
 *
 * record 는 이 폴더(hw2)에 새 파일로 만들어도 되고, 이 파일 맨 아래에 써도 돼요.
 *   예) public record Food(String name, int price) { }
 *
 * ▶ 채점: ./gradlew homework -Phw=2
 *
 * ------------------------------------------------------------------
 * 1번. GET /hw2/food  → {"name": "떡볶이", "price": 숫자}
 * 2번. GET /hw2/foods → 음식 3개 목록  [{"name": ..., "price": ...}, ...]
 * 3번. GET /hw2/me    → {"name": 이름, "school": 학교, "hobbies": ["취미1", "취미2", ...]}  (취미는 2개 이상)
 * 4번. GET /hw2/book  → 아래 JSON 을 그대로 돌려주세요. record 를 몇 개 만들어야 할까요?
 *      {"title": "자바의 정석", "price": 30000, "tags": ["자바", "입문"], "author": {"name": "남궁성"}}
 * ------------------------------------------------------------------
 */
@RestController
@RequestMapping("/hw2")
public class Homework2Controller {

	// TODO 1번: food()

	// TODO 2번: foods()

	// TODO 3번: me()

	// TODO 4번: book()

}
