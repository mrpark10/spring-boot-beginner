package com.example.demo.homework.hw8;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;

/* 8강 과제 — 문제는 Hw8BookRepository 맨 위에 있어요. */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class Hw8BookService {

	private final Hw8BookRepository hw8BookRepository;

	// TODO 1번: findByAuthor(keyword) / findSoldOut() / findTop3()

	// TODO 3번: findAvailable(min, max)

}
