package com.example.demo.lesson13;

import java.util.Locale;
import java.util.Set;
import java.util.UUID;
import java.util.regex.Pattern;

import org.springframework.http.HttpStatus;
import org.springframework.util.StringUtils;
import org.springframework.web.server.ResponseStatusException;

/*
 * ===== 파일 이름 안전하게 다루기 =====
 *
 * 😱 손님이 보낸 파일 이름을 그대로 쓰면 안 되는 이유
 *   - "../../etc/passwd" 같은 이름으로 서버의 다른 파일을 건드릴 수 있어요 (경로 조작 공격)
 *   - 같은 이름("image.png")이면 남의 파일을 덮어써요
 *   - 한글/공백/특수문자 때문에 주소가 깨져요
 * → 이름은 우리가 새로 만들어요: 랜덤 UUID + 확장자
 */
final class FileKeys {

	static final Set<String> ALLOWED_EXTENSIONS = Set.of("png", "jpg", "jpeg", "gif", "webp");
	private static final Pattern KEY_PATTERN = Pattern.compile("[0-9a-f\\-]{36}\\.[a-z]{3,4}");

	private FileKeys() {
	}

	static String newKey(String originalFilename) {
		String ext = StringUtils.getFilenameExtension(originalFilename);
		if (ext == null || !ALLOWED_EXTENSIONS.contains(ext.toLowerCase(Locale.ROOT))) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "이미지 파일만 올릴 수 있어요: " + ALLOWED_EXTENSIONS);
		}
		return UUID.randomUUID() + "." + ext.toLowerCase(Locale.ROOT);
	}

	static void check(String key) {
		if (!KEY_PATTERN.matcher(key).matches()) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "잘못된 파일 이름이에요");
		}
	}
}
