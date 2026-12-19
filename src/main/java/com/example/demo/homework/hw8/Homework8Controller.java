package com.example.demo.homework.hw8;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import lombok.RequiredArgsConstructor;

/* 8강 과제 — 문제는 Hw8BookRepository 맨 위에 있어요. Controller 는 Service 만 불러요! */
@RestController
@RequestMapping("/hw8/books")
@RequiredArgsConstructor
public class Homework8Controller {

	private final Hw8BookService hw8BookService;

	// TODO 1번: GET /author?keyword=  ·  GET /sold-out  ·  GET /top3

	// TODO 3번: GET /available?min=&max=

}
