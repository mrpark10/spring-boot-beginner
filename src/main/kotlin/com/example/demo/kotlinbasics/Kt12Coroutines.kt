package com.example.demo.kotlinbasics

import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlin.system.measureTimeMillis

/*
 * ===== 코틀린 12장: 코루틴 맛보기 =====
 * ▶ ./gradlew -q runKt -Pdemo=Kt12Coroutines
 *
 * 코루틴 = "기다리는 동안 다른 일을 하는" 가벼운 작업 단위.
 *   스레드: 기다리는 동안에도 일꾼(스레드) 한 명을 붙잡고 있어요. 1만 개면 메모리 폭발 💥
 *   코루틴: 기다리는 동안 일꾼을 놓아줘요(suspend). 10만 개도 거뜬
 *
 * suspend fun = "중간에 멈췄다가(기다렸다가) 이어서 할 수 있는 함수"
 */

// 다른 서버에 물어보는 척 (1초 걸림)
suspend fun fetchPrice(title: String): Int {
    delay(1000)          // Thread.sleep 과 달리 일꾼(스레드)을 놓아줘요
    return title.length * 1000
}

suspend fun fetchStock(title: String): Int {
    delay(1000)
    return 3
}

fun main() = runBlocking {   // runBlocking: 일반 함수(main)와 코루틴 세상을 이어 주는 다리
    // 1) 순서대로: 1초 + 1초 = 약 2초
    val sequential = measureTimeMillis {
        val price = fetchPrice("코틀린")
        val stock = fetchStock("코틀린")
        println("1) 가격 $price, 재고 $stock")
    }
    println("1) 순서대로: 약 ${sequential / 100 * 100}ms")

    // 2) 동시에 (async): 둘 다 시작해 두고 결과를 기다림 → 약 1초
    val concurrent = measureTimeMillis {
        val price = async { fetchPrice("코틀린") }
        val stock = async { fetchStock("코틀린") }
        println("2) 가격 ${price.await()}, 재고 ${stock.await()}")
    }
    println("2) 동시에: 약 ${concurrent / 100 * 100}ms")

    // 3) launch: 결과가 필요 없는 일 (알림 보내기 등)
    coroutineScope {         // 이 안에서 시작한 코루틴이 다 끝나야 다음 줄로 (구조적 동시성)
        launch { delay(300); println("3) 문자 발송 완료") }
        launch { delay(100); println("3) 이메일 발송 완료") }
        println("3) 발송 시작!")
    }

    // 4) 10만 개도 가볍게
    val time = measureTimeMillis {
        coroutineScope {
            repeat(100_000) { launch { delay(500) } }
        }
    }
    println("4) 코루틴 10만 개가 0.5초씩 기다리는 데: 약 ${time / 100 * 100}ms")

    // 💡 스프링 MVC(이 프로젝트)는 스레드 방식이에요. 코루틴은 WebFlux 나 외부 API 여러 개를
    //    동시에 부를 때 진가를 발휘해요. 지금은 "이런 게 있다" 정도만 알면 충분해요.
}
