package com.example.demo.lesson8;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import lombok.RequiredArgsConstructor;

/*
 * ===== 8강: DB 를 쓰는 Service =====
 *
 * 5강 BookService 와 거의 같아요! (이름 겹침을 피하려고 Jpa 를 붙였어요) 바뀐 건 Repository 가 List 대신 DB 를 쓴다는 것뿐.
 * → 5강에서 "계층을 나누면 Repository 만 바꾸면 된다" 고 한 게 바로 이거예요.
 *
 * @Transactional : 이 메서드 안의 DB 작업을 "한 묶음" 으로 처리해요.
 *   - 다 성공하면 COMMIT (확정)
 *   - 중간에 예외가 터지면 ROLLBACK (전부 없던 일로)
 *   - 그리고 ⭐ 변경 감지(dirty checking): 엔티티 값을 바꾸기만 하면
 *     메서드가 끝날 때 JPA 가 UPDATE SQL 을 알아서 날려요. save() 를 안 불러도 돼요!
 *
 * @Transactional(readOnly = true) : 읽기만 하는 메서드 → 조금 더 빠르고, 실수로 수정 못 함
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class BookJpaService {

	private final BookJpaRepository bookJpaRepository;

	@Transactional
	public BookResponse create(BookRequest request) {
		Book book = new Book(request.title(), request.author(), request.price(), request.stock());
		Book saved = bookJpaRepository.save(book);  // INSERT → id 가 채워져서 돌아와요
		return BookResponse.from(saved);
	}

	public List<BookResponse> findAll() {
		return bookJpaRepository.findAll().stream()
				.map(BookResponse::from)
				.toList();
	}

	public BookResponse findById(Long id) {
		return BookResponse.from(getBook(id));
	}

	public List<BookResponse> search(String keyword) {
		return bookJpaRepository.findByTitleContaining(keyword).stream()
				.map(BookResponse::from)
				.toList();
	}

	@Transactional
	public BookResponse patch(Long id, BookPatchRequest request) {
		Book book = getBook(id);
		book.changeInfo(request.title(), request.author(), request.price());
		// save() 안 불러도 됨! 메서드가 끝나면 바뀐 칸을 보고 UPDATE 가 나가요 (콘솔 SQL 확인)
		return BookResponse.from(book);
	}

	@Transactional
	public void delete(Long id) {
		Book book = getBook(id);
		bookJpaRepository.delete(book);
	}

	// 다른 Service(9강)에서도 쓰려고 public
	public Book getBook(Long id) {
		return bookJpaRepository.findById(id)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, id + "번 책을 찾을 수 없어요"));
	}
}
