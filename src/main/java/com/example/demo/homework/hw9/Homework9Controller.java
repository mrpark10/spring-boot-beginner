package com.example.demo.homework.hw9;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import lombok.RequiredArgsConstructor;

/* 9강 과제 — 문제는 Hw9Service 맨 위에 있어요. */
@RestController
@RequestMapping("/hw9")
@RequiredArgsConstructor
public class Homework9Controller {

	private final Hw9Service hw9Service;

	// TODO 1번: GET /hw9/books/{bookId}/loans

	// TODO 2번: POST /hw9/loans/{id}/extend

}
