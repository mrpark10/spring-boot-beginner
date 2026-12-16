package com.example.demo.lesson7;

import java.util.List;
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
 * ===== 7강: 검증과 예외 처리 =====
 *
 *   POST /lesson7/members        → 201 (검사 통과) / 400 (규칙 위반) / 409 (이메일 중복)
 *   GET  /lesson7/members        → 전체 목록
 *   GET  /lesson7/members/{id}   → 200 / 404
 *
 * 이 강의의 주인공은 저장이 아니라 "검사와 에러 응답" 이라서
 * 저장은 간단히 Map 에 해요. (진짜 DB 는 8강부터!)
 */
@RestController
@RequestMapping("/lesson7/members")
public class Lesson7Controller {

	// 여러 요청이 동시에 와도 안전한 Map 과 숫자 (자바기초 24장)
	private final Map<Long, Member> members = new ConcurrentHashMap<>();
	private final AtomicLong nextId = new AtomicLong(1);

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public Member signUp(@Valid @RequestBody SignUpRequest request) {
		// @Valid 덕분에 여기까지 왔다면 name, email, age 는 이미 규칙을 통과했어요!
		boolean duplicated = members.values().stream()
				.anyMatch(m -> m.email().equalsIgnoreCase(request.email()));
		if (duplicated) {
			throw new DuplicateEmailException(request.email());
		}
		Member member = new Member(nextId.getAndIncrement(), request.name(), request.email(), request.age());
		members.put(member.id(), member);
		return member;
	}

	@GetMapping
	public List<Member> findAll() {
		return List.copyOf(members.values());
	}

	@GetMapping("/{id}")
	public Member findById(@PathVariable Long id) {
		Member member = members.get(id);
		if (member == null) {
			throw new MemberNotFoundException(id);
		}
		return member;
	}
}
