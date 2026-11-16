package com.example.demo.lesson5;

/*
 * 책 일부 수정(PATCH)용 주문서
 *
 * 보낸 칸만 바꾸고, 안 보낸 칸(null)은 그대로 둡니다.
 *   {"author": "새 저자"}  → 저자만 바뀜
 */
public record BookPatchRequest(String title, String author) {
}
