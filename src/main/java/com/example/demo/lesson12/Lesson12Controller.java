package com.example.demo.lesson12;

import java.util.Arrays;
import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.env.Environment;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import lombok.extern.slf4j.Slf4j;

/*
 * ===== 12강: 설정 · 프로필 · 로그 =====
 *
 *   GET /lesson12/info  → 지금 켜진 프로필과 설정값 보기
 *
 * 설정값을 읽는 두 가지 방법
 *   ① @Value("${spring.application.name}")  — 하나만 필요할 때
 *   ② LibraryProperties 주입                 — 관련된 값이 여러 개일 때 ⭐ 추천
 *
 * @Slf4j (Lombok) : log 라는 기록 담당 변수를 만들어 줘요.
 *   System.out.println 대신 log.info(...) 를 쓰는 이유 → 시간·레벨·위치가 같이 찍히고,
 *   운영에서는 파일로 남기거나 레벨별로 끌 수 있어서예요.
 */
@Slf4j
@RestController
@RequestMapping("/lesson12")
public class Lesson12Controller {

	private final LibraryProperties properties;
	private final Environment environment;
	private final String appName;

	public Lesson12Controller(LibraryProperties properties, Environment environment,
			@Value("${spring.application.name}") String appName) {
		this.properties = properties;
		this.environment = environment;
		this.appName = appName;
	}

	public record InfoResponse(String appName, List<String> activeProfiles, LibraryProperties library) {
	}

	@GetMapping("/info")
	public InfoResponse info() {
		List<String> profiles = Arrays.asList(environment.getActiveProfiles());
		log.debug("자세한 기록 (기본 설정에선 안 보여요)");
		log.info("설정 조회: 프로필={}, 대출기간={}일", profiles, properties.loanDays());  // {} 자리에 값이 들어가요
		if (properties.maxLoansPerMember() > 10) {
			log.warn("최대 대출 권수가 너무 커요: {}", properties.maxLoansPerMember());
		}
		return new InfoResponse(appName, profiles, properties);
	}
}
