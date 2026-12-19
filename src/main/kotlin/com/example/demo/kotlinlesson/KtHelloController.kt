package com.example.demo.kotlinlesson

import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController

/*
 * ===== 코틀린 10장: 코틀린으로 쓴 첫 Controller =====
 *
 * 1강 Lesson1Controller 를 코틀린으로 옮겼어요. 비교해 보세요!
 *
 *   GET /kotlin/hello                → "안녕하세요, 손님!"
 *   GET /kotlin/hello?name=영희      → "안녕하세요, 영희님!"
 *   GET /kotlin/users/철수           → {"name": "철수", "length": 2}
 */
@RestController
@RequestMapping("/kotlin")
class KtHelloController {

    // name: String? = null → 안 보내도 되는 값 (자바의 required = false)
    @GetMapping("/hello")
    fun hello(@RequestParam name: String?): String =
        if (name == null) "안녕하세요, 손님!" else "안녕하세요, ${name}님!"

    // data class 를 돌려주면 JSON 이 돼요 (2강의 record 와 같아요)
    data class UserInfo(val name: String, val length: Int)

    @GetMapping("/users/{name}")
    fun user(@PathVariable name: String) = UserInfo(name, name.length)
}
