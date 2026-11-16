package com.example.demo.lesson4;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

/*
 * 할 일 하나를 나타내는 클래스
 *
 * record 와 달리 수정(PUT)할 때 값을 바꿔야 해서 일반 클래스로 만들었어요.
 *
 * Lombok 어노테이션 — 반복 코드를 자동으로 만들어줌
 *   @Getter              → getId(), getTitle(), isDone() 자동 생성
 *   @Setter              → setTitle(...), setDone(...) 자동 생성
 *   @AllArgsConstructor  → new Todo(id, title, done) 생성자 자동 생성
 *
 * JSON 으로 바꿀 때 getter 를 보고 필드를 찾기 때문에 @Getter 는 꼭 필요합니다.
 */
@Getter
@Setter
@AllArgsConstructor
public class Todo {
	private Long id;
	private String title;
	private boolean done;
}
