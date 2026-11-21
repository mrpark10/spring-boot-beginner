package com.example.demo.javabasics.ch10;

import java.util.ArrayList;
import java.util.List;

/**
 * 10장. static 과 final
 */
public class Ch10StaticFinal {

    public static void main(String[] args) {

        // 1. static 필드 — 모든 객체가 공유하는 칠판
        Product keyboard = new Product("키보드");
        Product mouse = new Product("마우스");
        Product monitor = new Product("모니터");
        System.out.println("만들어진 상품 수: " + Product.getCount());
        System.out.println(keyboard.getId() + ". " + keyboard.getName());
        System.out.println(mouse.getId() + ". " + mouse.getName());
        System.out.println(monitor.getId() + ". " + monitor.getName());

        // 2. static 메서드 — 객체 없이 클래스 이름으로 불러요
        System.out.println("반지름 2 인 원의 넓이: " + CircleUtil.area(2));
        System.out.println("이미 써본 static 메서드: " + Math.max(3, 7) + ", " + Integer.parseInt("42"));

        // 3. 상수 — static final
        int attempts = 5;
        if (attempts >= Policy.MAX_LOGIN_ATTEMPTS) {
            System.out.println("로그인 " + attempts + "회 실패 → 잠금");
        }
        System.out.println("부가세: " + (int) (10000 * Policy.VAT_RATE) + "원");

        // 4. final 참조 — 가리키는 대상은 고정, 내용은 바꿀 수 있어요
        final List<String> names = new ArrayList<>();
        names.add("철수");
        names.add("영희");
        // names = new ArrayList<>();   // ← 주석을 풀면 에러
        System.out.println("final 리스트에 추가 OK: " + names);

        // 5. 불변 객체 — 바꾸는 대신 새 객체를 돌려줘요
        Money a = new Money(1000);
        Money b = a.plus(new Money(500));
        System.out.println("a = " + a.getAmount() + ", b = " + b.getAmount() + " (a 는 그대로)");

        // 6. String 도 불변 객체
        String original = "hello";
        String upper = original.toUpperCase();
        System.out.println("original = " + original + ", upper = " + upper);

        // 7. static 메서드에서 인스턴스 메서드를 부르려면 객체가 필요해요
        Ch10StaticFinal self = new Ch10StaticFinal();
        self.hello();
    }

    void hello() {
        System.out.println("인스턴스 메서드는 객체를 만들어서 불러요");
    }
}

class Product {
    private static long count = 0;   // 모두가 공유 (번호표 기계)
    private final long id;           // 각자 받은 번호 (안 바뀜)
    private final String name;

    Product(String name) {
        count++;
        this.id = count;
        this.name = name;
    }

    static long getCount() {
        return count;               // static 메서드는 static 필드만 쓸 수 있어요
    }

    long getId() {
        return id;
    }

    String getName() {
        return name;
    }
}

class CircleUtil {
    static final double PI = 3.14159;

    static double area(double radius) {
        return PI * radius * radius;
    }
}

class Policy {
    static final int MAX_LOGIN_ATTEMPTS = 5;
    static final double VAT_RATE = 0.1;
}

final class Money {                  // 상속 금지
    private final int amount;        // private final

    Money(int amount) {
        this.amount = amount;
    }

    int getAmount() {                // setter 없음
        return amount;
    }

    Money plus(Money other) {        // 새 객체를 돌려줌
        return new Money(this.amount + other.amount);
    }
}
