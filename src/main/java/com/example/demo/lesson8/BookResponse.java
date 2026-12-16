package com.example.demo.lesson8;

/*
 * ===== 응답 전용 상자 (DTO) =====
 *
 * 왜 엔티티(Book)를 그대로 돌려주지 않아요?
 *   1) 엔티티에 칸이 추가되면(예: 내부 메모) 손님에게 몰래 새어 나가요
 *   2) 9강의 연관관계(Loan → Member → ...)가 생기면 JSON 이 끝없이 이어질 수 있어요
 *   3) 화면이 원하는 모양과 DB 모양은 다를 때가 많아요
 * → "DB 용 객체" 와 "손님 응답용 객체" 를 나누는 게 실무 습관이에요.
 */
public record BookResponse(Long id, String title, String author, int price, int stock, boolean available) {

	public static BookResponse from(Book book) {
		return new BookResponse(book.getId(), book.getTitle(), book.getAuthor(),
				book.getPrice(), book.getStock(), book.getStock() > 0);
	}
}
