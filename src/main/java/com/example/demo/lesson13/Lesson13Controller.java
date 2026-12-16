package com.example.demo.lesson13;

import java.util.Map;

import org.springframework.core.io.Resource;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.MediaTypeFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import lombok.RequiredArgsConstructor;

/*
 * ===== 13강: 파일 업로드 · 다운로드 =====
 *
 * 지금까지는 JSON 만 주고받았죠. 사진은 JSON 에 못 넣어요.
 * 그래서 "multipart/form-data" 라는 다른 포장 방식으로 보내요.
 *
 *   POST /lesson13/files   (form-data, 칸 이름 "file")  → 201 {"key": "...png", "url": "/lesson13/files/...png"}
 *   GET  /lesson13/files/{key}                         → 이미지 그대로
 *
 * 크기 제한: application.properties 의 spring.servlet.multipart.max-file-size=5MB
 */
@RestController
@RequestMapping("/lesson13/files")
@RequiredArgsConstructor
public class Lesson13Controller {

	private final FileStorage fileStorage;  // 프로필에 따라 Local 또는 S3 가 들어와요

	@PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
	@ResponseStatus(HttpStatus.CREATED)
	public Map<String, String> upload(@RequestParam("file") MultipartFile file) {
		if (file.isEmpty()) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "빈 파일이에요");
		}
		String key = fileStorage.save(file);
		return Map.of("key", key, "url", "/lesson13/files/" + key);
	}

	@GetMapping("/{key}")
	public ResponseEntity<Resource> download(@PathVariable String key) {
		Resource resource = fileStorage.load(key);
		MediaType type = MediaTypeFactory.getMediaType(key).orElse(MediaType.APPLICATION_OCTET_STREAM);
		return ResponseEntity.ok().contentType(type).body(resource);
	}
}
