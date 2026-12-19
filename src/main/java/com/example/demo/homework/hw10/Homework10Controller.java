package com.example.demo.homework.hw10;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import lombok.RequiredArgsConstructor;

/* 10강 과제 — 문제는 Hw10BookRepository 맨 위에 있어요. */
@RestController
@RequestMapping("/hw10/books")
@RequiredArgsConstructor
public class Homework10Controller {

	private final Hw10BookRepository hw10BookRepository;

	// TODO 1번: GET /hw10/books?page=&size=

	// TODO 2번: GET /hw10/books/available?page=&size=

	// TODO 4번: GET /hw10/books/after?lastId=&size=

}
