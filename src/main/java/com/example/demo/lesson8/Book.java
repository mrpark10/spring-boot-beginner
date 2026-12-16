package com.example.demo.lesson8;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

/*
 * ===== 8강: 엔티티(Entity) = "DB 표의 한 줄" 을 자바 객체로 =====
 *
 *   books 테이블                         Book 객체
 *   ┌────┬──────────┬────────┬──────┐    book.getId()     → 1
 *   │ id │ title    │ author │ ...  │    book.getTitle()  → "자바의 정석"
 *   ├────┼──────────┼────────┼──────┤
 *   │ 1  │ 자바의 정석 │ 남궁성   │ ...  │  ←→ 한 줄 = 객체 하나
 *   └────┴──────────┴────────┴──────┘
 *
 * @Entity          : "이 클래스는 DB 표와 짝이야" (JPA 가 관리)
 * @Table           : 짝꿍 테이블 이름 (V1__create_library_tables.sql 의 books)
 * @Id              : 기본키(PK)
 * @GeneratedValue  : id 는 DB 가 알아서 1, 2, 3... (AUTO_INCREMENT)
 * @Column          : 칸의 규칙 (nullable=false → NOT NULL)
 *
 * 왜 @Setter 가 없어요?
 *   아무 데서나 book.setStock(-5) 를 못 하게 막고,
 *   "의미 있는 메서드" (changeInfo, decreaseStock) 로만 바꾸게 하려고요.
 *
 * 왜 기본 생성자가 protected 예요?
 *   JPA 는 DB 에서 읽은 값을 채우려고 빈 객체를 먼저 만들어야 해요 (기본 생성자 필수).
 *   하지만 우리가 new Book() 으로 빈 책을 만드는 건 막고 싶어서 protected 로 숨겼어요.
 */
@Entity
@Table(name = "books")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Book {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(nullable = false, length = 200)
	private String title;

	@Column(length = 100)
	private String author;

	@Column(nullable = false)
	private int price;

	@Column(nullable = false)
	private int stock;

	public Book(String title, String author, int price, int stock) {
		this.title = title;
		this.author = author;
		this.price = price;
		this.stock = stock;
	}

	// 보낸 칸만 바꾸기 (PATCH). null 이면 그대로 둬요.
	public void changeInfo(String title, String author, Integer price) {
		if (title != null) {
			this.title = title;
		}
		if (author != null) {
			this.author = author;
		}
		if (price != null) {
			this.price = price;
		}
	}

	// 9강: 대출하면 재고 -1 (규칙은 객체 스스로 지켜요)
	public void decreaseStock() {
		if (stock <= 0) {
			throw new IllegalStateException("'" + title + "' 은(는) 남은 책이 없어요");
		}
		stock--;
	}

	// 9강: 반납하면 재고 +1
	public void increaseStock() {
		stock++;
	}
}
