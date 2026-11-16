package com.example.demo.lesson5;

/*
 * 책을 만들 때 클라이언트가 보내는 데이터
 *   {"title": "자바의 정석", "author": "남궁성"}
 */
public record BookRequest(String title, String author) {
}
