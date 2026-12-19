package com.example.demo.homework.hw1;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/*
 * ===== 1강 과제 — 주문 받기 =====  (강의/01-주문받기.md 연습 문제)
 *
 * 이 파일에 직접 코드를 써서 푸세요. 예제(Lesson1Controller)는 보기만 하고 고치지 않아도 돼요.
 * 주소는 예제와 겹치지 않게 /lesson1 대신 /hw1 로 시작해요.
 *
 * ▶ 채점: 터미널에서  ./gradlew homework -Phw=1
 *   (IntelliJ 라면 src/test/.../homework/hw1/Hw1Grader 를 열고 ▶)
 *
 * ------------------------------------------------------------------
 * 1번. GET /hw1/bye           → "안녕히 가세요"
 * 2번. GET /hw1/age/17        → "17살이군요!"              (힌트: @PathVariable int age)
 * 3번. GET /hw1/add?a=3&b=5   → "3 + 5 = 8"                (힌트: @RequestParam, 띄어쓰기도 똑같이!)
 * 4번. GET /hw1/greet         → "안녕하세요, 손님!"
 *      GET /hw1/greet?name=영희 → "안녕하세요, 영희님!"     (힌트: defaultValue)
 * 5번. (글로 답하기) 아래 답 칸에 PathVariable / RequestParam 중 무엇이 어울리는지 쓰세요.
 *      ① 7번 책 보기 ② 책을 가격 순으로 정렬 ③ 철수의 프로필 ④ 2페이지 보기
 *      답: ①      ②      ③      ④
 * ------------------------------------------------------------------
 */
@RestController
@RequestMapping("/hw1")
public class Homework1Controller {

	// TODO 1번: bye()

	// TODO 2번: age(...)

	// TODO 3번: add(...)

	// TODO 4번: greet(...)

}
