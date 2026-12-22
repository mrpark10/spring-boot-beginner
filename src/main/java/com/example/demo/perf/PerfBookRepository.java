package com.example.demo.perf;

import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.example.demo.lesson8.Book;

/*
 * ===== 테스트와 JPA 성능 8·9장 =====
 *   findSliceBy          : Page 와 달리 COUNT 쿼리를 안 해요 → "다음 있나?" 만 (8장)
 *   raisePrices          : 한 번의 UPDATE 로 전부 (8장 벌크 연산)
 *   JpaSpecificationExecutor : 조건을 조립하는 동적 검색 (9장)
 */
public interface PerfBookRepository extends JpaRepository<Book, Long>, JpaSpecificationExecutor<Book> {

	Slice<Book> findSliceBy(Pageable pageable);

	/*
	 * clearAutomatically = true : UPDATE 는 DB 에 바로 가고 영속성 컨텍스트(1차 캐시)는 모르니까,
	 *                              끝나고 1차 캐시를 비워서 옛 값이 보이지 않게 해요
	 */
	@Modifying(clearAutomatically = true)
	@Query("UPDATE Book b SET b.price = b.price + b.price * :percent / 100")
	int raisePrices(@Param("percent") int percent);
}
