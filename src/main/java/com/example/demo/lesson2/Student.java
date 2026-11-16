package com.example.demo.lesson2;

/*
 * record — 데이터를 담기만 하는 클래스를 한 줄로 만드는 자바 문법
 *
 * 아래 한 줄은 이런 클래스를 만든 것과 같습니다.
 *   - name, school, grade 필드 (값을 바꿀 수 없음)
 *   - 생성자 new Student("철수", "대마고", 1)
 *   - 꺼내는 메서드 student.name(), student.grade()
 *
 * 응답/요청 데이터를 담는 용도로 딱 좋아서 스프링에서 자주 씁니다.
 */
public record Student(String name, String school, int grade) {
}
