package com.example.demo.homework.javabasics;

/*
 * 8번 (18장 enum) 학점 — A(90), B(80), C(70), F(0) 처럼 **최저 점수** 를 가진 enum
 *      - getMinScore()
 *      - static of(score): 점수에 맞는 학점.  of(85) → B,  of(30) → F
 *        0 ~ 100 밖이면 IllegalArgumentException
 *      💡 values() 는 선언한 순서(A, B, C, F)로 돌려줘요
 */
public enum HwGrade {
	A, B, C, F; // TODO 8번: A(90), B(80) ... 처럼 최저 점수를 붙이고, 필드와 생성자를 만드세요

	public int getMinScore() {
		throw new UnsupportedOperationException("TODO 8번");
	}

	public static HwGrade of(int score) {
		throw new UnsupportedOperationException("TODO 8번");
	}
}
