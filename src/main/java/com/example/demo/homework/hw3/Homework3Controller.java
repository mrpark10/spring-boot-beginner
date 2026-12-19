package com.example.demo.homework.hw3;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/*
 * ===== 3강 과제 — 상태코드 =====  (강의/03-상태코드.md 연습 문제)
 *
 * ▶ 채점: ./gradlew homework -Phw=3
 *
 * ------------------------------------------------------------------
 * 1번. GET /hw3/calc?a=10&b=5&op=plus → {"result": 15}
 *      op 는 plus, minus, times, divide 네 가지예요. (10 divide 5 → 2)
 * 2번. b=0 으로 divide 하면 → 400 + "0으로 나눌 수 없습니다" (응답 내용에 이 글자가 들어 있으면 돼요)
 * 3번. op 에 이상한 값(op=hello)이 오면 → 400
 * 4번. 같은 계산기를 GET /hw3/calc2 로 하나 더 만드세요.
 *      이번엔 ResponseEntity 대신 예외 던지기(ResponseStatusException)로! 반환 타입은 Map<String, Object>
 * 5번. (글로 답하기) 상태코드는?
 *      ① 없는 회원 조회 ② 이미 가입된 이메일로 가입 ③ 비밀번호를 빈칸으로 보냄
 *      ④ 코드 실수로 NullPointerException ⑤ 새 글 등록 성공
 *      답: ①      ②      ③      ④      ⑤
 * ------------------------------------------------------------------
 */
@RestController
@RequestMapping("/hw3")
public class Homework3Controller {

	// TODO 1~3번: calc(...)  — ResponseEntity<Map<String, Object>>

	// TODO 4번: calc2(...)   — Map<String, Object> + throw new ResponseStatusException(...)

}
