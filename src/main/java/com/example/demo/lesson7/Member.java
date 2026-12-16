package com.example.demo.lesson7;

/*
 * 가입된 회원 (응답용). record 라서 getter·생성자·toString 이 자동이에요.
 */
public record Member(Long id, String name, String email, int age) {
}
