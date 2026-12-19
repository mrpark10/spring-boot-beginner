package com.example.demo.homework.hw7;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;

/*
 * ===== 7강 과제 — 검증과 예외 처리 =====  (강의/07-검증과예외처리.md 연습 문제)
 *
 * 이 폴더에는 7강 예제를 줄인 회원 API 가 미리 들어 있어요. (지금도 잘 돌아가요)
 *   POST /hw7/members      {"name": "철수", "email": "a@b.com"}  → 201
 *   GET  /hw7/members/{id} → 회원, 없으면 404
 * 에러 응답은 Hw7ExceptionHandler 가 {"code", "message", "fieldErrors"} 모양으로 통일해요.
 *
 * ▶ 채점: ./gradlew homework -Phw=7
 *
 * ------------------------------------------------------------------
 * 1번. Hw7SignUpRequest 에 phone 칸을 추가하세요. 010-1234-5678 모양만 허용하고,
 *      틀리면 "전화번호는 010-0000-0000 모양이에요" 가 나오게. (Hw7Member 에도 phone 추가)
 *      (힌트: @Pattern(regexp = "...", message = "..."))
 * 2번. 회원 탈퇴 DELETE /hw7/members/{id} → 204. 없는 회원이면 Hw7MemberNotFoundException → 404
 * 3번. GET /hw7/members/abc 처럼 숫자 자리에 글자가 오면 지금은 500 이 나가요.
 *      400 + code: "INVALID_PARAMETER" 로 바꾸세요. (Hw7ExceptionHandler 에 추가)
 *      (힌트: 스프링은 이때 MethodArgumentTypeMismatchException 을 던져요)
 * 4번. (글로 답하기) 요청 record 스티커로 검사할 것 / Service 에서 검사할 것을 나눠 보세요.
 *      ① 비밀번호 8자 이상 ② 이미 있는 닉네임 ③ 생일은 과거 날짜 ④ 탈퇴한 회원은 로그인 불가 ⑤ 이메일 형식
 *      스티커:            Service:
 * ------------------------------------------------------------------
 */
@RestController
@RequestMapping("/hw7/members")
public class Homework7Controller {

	private final Map<Long, Hw7Member> members = new ConcurrentHashMap<>();
	private final AtomicLong nextId = new AtomicLong(1);

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public Hw7Member signUp(@Valid @RequestBody Hw7SignUpRequest request) {
		Hw7Member member = new Hw7Member(nextId.getAndIncrement(), request.name(), request.email());
		members.put(member.id(), member);
		return member;
	}

	@GetMapping("/{id}")
	public Hw7Member findOne(@PathVariable Long id) {
		Hw7Member member = members.get(id);
		if (member == null) {
			throw new Hw7MemberNotFoundException(id);
		}
		return member;
	}

	// TODO 2번: DELETE /hw7/members/{id}

}
