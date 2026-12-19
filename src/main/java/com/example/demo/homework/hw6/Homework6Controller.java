package com.example.demo.homework.hw6;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import lombok.RequiredArgsConstructor;

/* 6강 과제 — 문제는 Hw6Formatter 맨 위에 있어요. */
@RestController
@RequestMapping("/hw6")
@RequiredArgsConstructor
public class Homework6Controller {

	private final Hw6GreetingService greetingService;

	@GetMapping("/greet")
	public String greet(@RequestParam String name) {
		return greetingService.greet(name);
	}

	// TODO 3번: Random 을 생성자로 받고, GET /hw6/dice 만들기

}
