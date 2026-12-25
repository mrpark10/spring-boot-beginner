package com.example.demo.homework.javabasics;

import java.util.List;

/*
 * 4번 (12장 다형성 · 인터페이스) 도형
 *      - HwShape 인터페이스: double area(), String name()
 *      - HwCircle(radius): 넓이 Math.PI × r × r, 이름 "원"
 *      - HwRectangle(width, height): 넓이 가로 × 세로, 이름 "사각형"
 *      - totalArea(shapes): 모든 도형 넓이의 합 — 어떤 도형인지 몰라도 area() 만 부르면 돼요 (다형성!)
 */
public interface HwShape {

	double area();

	String name();

	static double totalArea(List<HwShape> shapes) {
		throw new UnsupportedOperationException("TODO 4번");
	}
}
