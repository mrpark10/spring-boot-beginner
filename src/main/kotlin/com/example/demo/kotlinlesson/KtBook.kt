package com.example.demo.kotlinlesson

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Table

/*
 * ===== 코틀린 11장: JPA 엔티티를 코틀린으로 =====
 *
 * 8강 Book 과 "같은 books 테이블" 을 코틀린 클래스로 연결했어요.
 * (엔티티 이름이 겹치지 않게 @Entity(name = "KtBook"))
 *
 * 코틀린 엔티티 규칙 3가지
 *   1. data class 로 만들지 않기 → equals/hashCode/toString 이 연관관계·지연 로딩과 부딪혀요
 *   2. 빈 생성자가 필요해요 → build.gradle 의 kotlin("plugin.jpa") 가 몰래 만들어 줘요
 *   3. 클래스가 open 이어야 해요 → plugin.jpa(all-open) 가 @Entity 클래스를 자동으로 open
 *
 * 값은 var + protected set : 밖에서 마음대로 못 바꾸고, 메서드(changePrice)로만 바꾸게
 */
@Entity(name = "KtBook")
@Table(name = "books")
class KtBook(
    title: String,
    author: String?,
    price: Int,
    stock: Int,
) {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null          // 저장하기 전엔 아직 번호가 없으니까 null
        protected set

    @Column(nullable = false, length = 200)
    var title: String = title
        protected set

    var author: String? = author  // 저자는 없을 수도 (DB 칸도 NULL 허용)
        protected set

    var price: Int = price
        protected set

    var stock: Int = stock
        protected set

    fun changePrice(newPrice: Int) {
        require(newPrice >= 0) { "가격은 0원 이상이에요" }
        price = newPrice
    }
}
