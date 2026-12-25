package com.example.demo.homework.javabasics;

/*
 * 7번 (17장 equals · hashCode) 학생 — 학번(id)이 같으면 같은 학생이에요 (이름이 달라도!)
 *      - equals 와 hashCode 를 **둘 다** 재정의하세요. 하나만 하면 HashSet 에서 중복이 안 걸러져요
 *      - toString() → "Student(2301, 김민준)"
 */
public class HwStudent {

	private final int id;
	private final String name;

	public HwStudent(int id, String name) {
		this.id = id;
		this.name = name;
	}

	public int getId() {
		return id;
	}

	public String getName() {
		return name;
	}

	// TODO 7번: equals, hashCode, toString
}
