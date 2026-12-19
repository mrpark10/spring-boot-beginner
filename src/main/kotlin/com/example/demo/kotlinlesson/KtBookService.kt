package com.example.demo.kotlinlesson

import org.springframework.data.repository.findByIdOrNull
import org.springframework.http.HttpStatus
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import org.springframework.web.server.ResponseStatusException

/*
 * ===== 코틀린 10·11장: Service =====
 *
 * 생성자 주입이 클래스 선언 한 줄로 끝나요. (@RequiredArgsConstructor + private final 이 필요 없음)
 *   class KtBookService(private val repository: KtBookRepository)
 *
 * findByIdOrNull : 스프링이 코틀린용으로 만들어 둔 확장 함수. Optional 대신 null 을 돌려줘요
 *   → ?: throw 로 404 를 깔끔하게
 */
@Service
@Transactional(readOnly = true)
class KtBookService(private val repository: KtBookRepository) {

    fun findAll(keyword: String?): List<KtBookResponse> {
        val books = if (keyword.isNullOrBlank()) repository.findAll(org.springframework.data.domain.Sort.by("id"))
        else repository.findByTitleContainingOrderById(keyword)
        return books.map(KtBookResponse::from)
    }

    fun get(id: Long): KtBookResponse = KtBookResponse.from(getBook(id))

    @Transactional
    fun create(request: KtBookRequest): KtBookResponse {
        val book = KtBook(request.title, request.author, request.price, request.stock)
        return KtBookResponse.from(repository.save(book))
    }

    @Transactional
    fun changePrice(id: Long, price: Int): KtBookResponse {
        val book = getBook(id)
        book.changePrice(price)       // 변경 감지 → UPDATE (8강과 같아요)
        return KtBookResponse.from(book)
    }

    @Transactional
    fun delete(id: Long) = repository.delete(getBook(id))

    private fun getBook(id: Long): KtBook =
        repository.findByIdOrNull(id) ?: throw ResponseStatusException(HttpStatus.NOT_FOUND, "${id}번 책이 없어요")
}
