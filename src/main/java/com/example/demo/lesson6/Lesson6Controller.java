package com.example.demo.lesson6;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

import org.springframework.context.ApplicationContext;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import lombok.RequiredArgsConstructor;

/*
 * ===== 6강: 스프링 컨테이너와 빈 =====
 *
 *   GET /lesson6/greet?name=철수              → 친근한 인사 (기본 선수)
 *   GET /lesson6/greet?name=철수&polite=true  → 공손한 인사
 *   GET /lesson6/count                        → 지금까지 인사한 횟수 (빈이 하나라서 계속 쌓여요)
 *   GET /lesson6/beans                        → 스프링이 보관 중인 lesson 빈 목록 구경하기
 */
@RestController
@RequestMapping("/lesson6")
@RequiredArgsConstructor
public class Lesson6Controller {

	private final GreetingService greetingService;
	private final ApplicationContext context;  // 스프링 컨테이너 자체도 주입받을 수 있어요

	@GetMapping("/greet")
	public Map<String, String> greet(@RequestParam String name,
			@RequestParam(defaultValue = "false") boolean polite) {
		return Map.of("message", greetingService.greet(name, polite));
	}

	@GetMapping("/count")
	public Map<String, Integer> count() {
		return Map.of("count", greetingService.getCount());
	}

	@GetMapping("/beans")
	public List<String> beans() {
		return Arrays.stream(context.getBeanDefinitionNames())
				.filter(name -> context.getType(name) != null
						&& context.getType(name).getPackageName().startsWith("com.example.demo.lesson"))
				.sorted()
				.toList();
	}
}
