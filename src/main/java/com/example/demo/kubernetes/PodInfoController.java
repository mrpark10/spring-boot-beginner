package com.example.demo.kubernetes;

import java.net.InetAddress;
import java.net.UnknownHostException;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/*
 * ===== 도커·쿠버네티스 과정: "지금 누가 대답했나?" =====
 *
 *   GET /k8s/info → {"pod": "library-api-7d9f...-x2k4p", "version": "1.0", "startedAt": "11:52:03"}
 *
 * 컨테이너 안에서 hostname = 컨테이너 ID(도커) 또는 Pod 이름(쿠버네티스)이에요.
 * 여러 번 부르면 서로 다른 Pod 가 대답하는 걸 볼 수 있어요 → Service 의 로드밸런싱 (쿠버네티스 12장)
 * APP_VERSION 환경변수를 바꿔서 배포하면 version 이 바뀌어요 → 롤링 업데이트 (11장)
 */
@RestController
public class PodInfoController {

	private static final String STARTED_AT = DateTimeFormatter.ofPattern("HH:mm:ss")
			.withZone(ZoneId.of("Asia/Seoul")).format(Instant.now());

	private final String version;

	public PodInfoController(@Value("${APP_VERSION:1.0}") String version) {
		this.version = version;
	}

	public record PodInfo(String pod, String version, String startedAt) {
	}

	@GetMapping("/k8s/info")
	public PodInfo info() throws UnknownHostException {
		return new PodInfo(InetAddress.getLocalHost().getHostName(), version, STARTED_AT);
	}
}
