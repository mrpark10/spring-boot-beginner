package com.example.demo.lesson4;

/*
 * 클라이언트가 "보내는" 데이터를 담는 그릇
 *
 * POST /lesson4/todos 에 아래 JSON 을 보내면
 *   {"title": "스프링 공부하기", "done": false}
 * 스프링이 자동으로 new TodoRequest("스프링 공부하기", false) 로 바꿔줍니다.
 *
 * 왜 Todo 를 그대로 안 받냐면: id 는 서버가 정해야 하니까
 * 클라이언트가 보낼 수 있는 값만 따로 정의한 거예요.
 */
public record TodoRequest(String title, boolean done) {
}
