package com.example.demo.lesson8;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

/*
 * ===== 8강: Spring Data JPA 저장소 =====
 *
 * 5강의 BookRepository 는 List 로 save, findAll, findById... 를 직접 짰죠.
 * 이제는 "인터페이스만" 만들면 스프링이 구현을 자동으로 만들어 줘요!
 *
 *   JpaRepository<Book, Long>
 *                  │     └ id 의 타입
 *                  └ 다룰 엔티티
 *
 * 공짜로 생기는 메서드:
 *   save(book)      → INSERT (id 가 없으면) / UPDATE (있으면)
 *   findById(id)    → SELECT ... WHERE id = ?   (Optional 로 돌려줌)
 *   findAll()       → SELECT * FROM books
 *   deleteById(id)  → DELETE ... WHERE id = ?
 *   count(), existsById(id) ...
 *
 * 이름이 왜 BookJpaRepository 예요?
 *   5강에 이미 BookRepository 가 있어요. 스프링은 빈 이름을 클래스 이름으로 짓기 때문에
 *   (bookRepository) 둘이 같으면 "이름이 겹쳐요!" 하고 서버가 안 켜져요. (6강 빈 이름 참고)
 *
 * ★ 메서드 이름으로 쿼리 만들기 (쿼리 메서드)
 *   이름 규칙만 지키면 SQL 을 대신 만들어 줘요.
 */
public interface BookJpaRepository extends JpaRepository<Book, Long> {

	// SELECT * FROM books WHERE author = ?
	List<Book> findByAuthor(String author);

	// SELECT * FROM books WHERE title LIKE '%키워드%'
	List<Book> findByTitleContaining(String keyword);

	// SELECT * FROM books WHERE price <= ? ORDER BY price ASC
	List<Book> findByPriceLessThanEqualOrderByPriceAsc(int maxPrice);

	// 10강: 페이지로 나눠서 검색 — Pageable 만 붙이면 LIMIT/OFFSET 과 COUNT 를 알아서!
	Page<Book> findByTitleContainingOrAuthorContaining(String title, String author, Pageable pageable);

	// 이름이 너무 길어지면 JPQL 을 직접 써요. (테이블이 아니라 "엔티티" 이름 Book 을 써요)
	@Query("SELECT b FROM Book b WHERE b.stock > 0 AND b.price BETWEEN :min AND :max")
	List<Book> findAvailableInPriceRange(@Param("min") int min, @Param("max") int max);
}
