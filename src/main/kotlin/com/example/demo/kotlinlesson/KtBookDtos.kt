package com.example.demo.kotlinlesson

import jakarta.validation.constraints.Min
import jakarta.validation.constraints.NotBlank

/*
 * ===== 코틀린 10장: 요청 · 응답 DTO =====
 *
 * data class 한 줄 = 자바 record 한 줄.
 * 코틀린에서 Int 는 null 이 될 수 없어서, JSON 에 price 가 빠지면 400 이에요. (자바처럼 Integer 고민 X)
 *
 * 검증 스티커(@NotBlank)는 build.gradle 의 -Xannotation-default-target=param-property 설정 덕분에
 * 생성자 매개변수와 필드 양쪽에 붙어서 잘 동작해요. (옛날 코드에서는 @field:NotBlank 처럼 썼어요)
 */
data class KtBookRequest(
    @NotBlank val title: String,
    val author: String? = null,     // 안 보내면 null
    @Min(0) val price: Int,
    @Min(0) val stock: Int = 1,     // 안 보내면 1
)

data class KtPriceRequest(@Min(0) val price: Int)

data class KtBookResponse(
    val id: Long,
    val title: String,
    val author: String?,
    val price: Int,
    val stock: Int,
) {
    companion object {
        fun from(book: KtBook) = KtBookResponse(
            id = requireNotNull(book.id),     // 저장된 책이면 id 가 반드시 있어요
            title = book.title,
            author = book.author,
            price = book.price,
            stock = book.stock,
        )
    }
}
