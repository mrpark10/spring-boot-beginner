package com.example.demo.homework.hw6;

import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;

/* 6강 과제 — 미리 들어 있는 구현. 문제는 Hw6Formatter 맨 위에 있어요. */
@Component
@Primary
public class Hw6PoliteFormatter implements Hw6Formatter {

	@Override
	public String format(String name) {
		return name + "님, 안녕하세요";
	}
}
