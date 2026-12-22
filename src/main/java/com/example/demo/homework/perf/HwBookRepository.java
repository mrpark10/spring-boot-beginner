package com.example.demo.homework.perf;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import com.example.demo.lesson8.Book;

/*
 * 테스트와 JPA 성능 과제 3·4번에서 쓰는 Repository
 *   3번 (8장) 모든 책의 재고를 amount 만큼 늘리는 벌크 UPDATE 메서드 addStockToAll(int amount) 를 만드세요.
 *       - UPDATE 한 번으로! 바뀐 줄 수(int)를 돌려줘요
 *       - 끝난 뒤 1차 캐시를 비우게 (clearAutomatically) — 안 그러면 바로 다음 조회에서 옛 재고가 보여요
 *   4번 (8장) Slice 로 첫 페이지 가져오는 쿼리 메서드 (COUNT 쿼리 없이)
 *       예) Slice<Book> findSliceBy(Pageable pageable);
 */
public interface HwBookRepository extends JpaRepository<Book, Long>, JpaSpecificationExecutor<Book> {

	// TODO 3번: @Modifying(...) @Query("UPDATE ...") int addStockToAll(@Param("amount") int amount);

	// TODO 4번: Slice 쿼리 메서드

}
