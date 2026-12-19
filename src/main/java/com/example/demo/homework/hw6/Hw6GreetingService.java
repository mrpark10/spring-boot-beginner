package com.example.demo.homework.hw6;

import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;

/* 6강 과제 — ⚠️ 이 파일은 고치지 마세요. 어떤 Formatter 가 들어올지는 스프링이 정해요. */
@Service
@RequiredArgsConstructor
public class Hw6GreetingService {

	private final Hw6Formatter formatter;

	public String greet(String name) {
		return formatter.format(name);
	}
}
