package com.example.demo.homework.hw13;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.demo.lesson13.FileStorage;

import lombok.RequiredArgsConstructor;

/*
 * ===== 13강 과제 — 파일 업로드 =====  (강의/13-파일업로드.md 연습 문제)
 *
 * 13강의 FileStorage(폴더 또는 S3 저장소)를 그대로 받아 써요.
 * Lesson13Controller 의 upload 를 참고해서 새 업로드 API 를 만드세요.
 *
 * ▶ 채점: ./gradlew homework -Phw=13
 *
 * ------------------------------------------------------------------
 * 1번. POST /hw13/files  (form-data, 칸 이름 "file") → 201
 *      {"key": ..., "url": "/lesson13/files/{key}", "originalName": "표지.png", "size": 1234}
 *      (힌트: file.getOriginalFilename(), file.getSize(). 숫자와 글자가 섞이면 Map<String, Object>)
 * 2번. (글로 답하기) 책에 표지를 연결하려면 (PATCH /lesson8/books/{id}/cover 로 파일을 받아
 *      책의 cover_key 칸에 key 를 기록) 어떤 파일들을 고쳐야 할까요?
 *      답:
 * 3번. 같은 API 에서 파일 크기가 0 이거나 1MB 를 넘으면 400.
 *      (스프링 설정 5MB 와 별개로 이 API 만 1MB. 1MB = 1024 * 1024 바이트)
 * ------------------------------------------------------------------
 */
@RestController
@RequestMapping("/hw13/files")
@RequiredArgsConstructor
public class Homework13Controller {

	private final FileStorage fileStorage;

	// TODO 1번 + 3번: upload(...)

}
