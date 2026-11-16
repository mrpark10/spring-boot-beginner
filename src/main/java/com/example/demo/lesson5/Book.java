package com.example.demo.lesson5;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

/*
 * 책 데이터 (4강의 Todo 와 같은 역할)
 */
@Getter
@Setter
@AllArgsConstructor
public class Book {
	private Long id;
	private String title;
	private String author;
}
