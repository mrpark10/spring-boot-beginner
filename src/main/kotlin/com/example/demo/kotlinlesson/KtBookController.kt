package com.example.demo.kotlinlesson

import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PatchMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestController

/*
 * ===== 코틀린 10·11장: 책 API (8강을 코틀린으로) =====
 *
 *   GET    /kotlin/books?keyword=자바   → 목록 (keyword 는 선택)
 *   GET    /kotlin/books/{id}          → 한 권, 없으면 404
 *   POST   /kotlin/books               → 201
 *   PATCH  /kotlin/books/{id}/price    {"price": 25000}
 *   DELETE /kotlin/books/{id}          → 204
 */
@RestController
@RequestMapping("/kotlin/books")
class KtBookController(private val bookService: KtBookService) {

    @GetMapping
    fun list(@RequestParam keyword: String?) = bookService.findAll(keyword)

    @GetMapping("/{id}")
    fun get(@PathVariable id: Long) = bookService.get(id)

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    fun create(@Valid @RequestBody request: KtBookRequest) = bookService.create(request)

    @PatchMapping("/{id}/price")
    fun changePrice(@PathVariable id: Long, @Valid @RequestBody request: KtPriceRequest) =
        bookService.changePrice(id, request.price)

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    fun delete(@PathVariable id: Long) = bookService.delete(id)
}
