package com.example.demo.homework.javabasics;

/*
 * 9번 (18장 record) 책 — record HwBook(String title, String author, String category, int price)
 *      - 간결한 생성자(compact constructor)에서 검사: 제목이 null 이거나 비었으면, 가격이 음수면 IllegalArgumentException
 *      - withPrice(newPrice): 가격만 바꾼 **새** HwBook (record 는 못 바꾸니까요)
 *      이 record 는 과제 4 (19~21장)에서도 써요
 */
public record HwBook(String title, String author, String category, int price) {

	// TODO 9번: 간결한 생성자  public HwBook { ... }

	public HwBook withPrice(int newPrice) {
		throw new UnsupportedOperationException("TODO 9번");
	}
}
