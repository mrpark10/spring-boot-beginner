package com.example.demo.homework.kafka;

/** 메시지 큐와 Kafka 과제에서 주고받는 주문 (그대로 쓰세요) */
public record HwOrder(String orderId, long memberId, int amount) {
}
