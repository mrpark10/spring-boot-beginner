package com.example.demo.javabasics.ch19;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Supplier;

/**
 * 19장. 람다
 */
public class Ch19Lambdas {

    public static void main(String[] args) {

        // 1. 익명 클래스 vs 람다 — 같은 정렬
        List<Book> books = new ArrayList<>(List.of(
                new Book("클린 코드", 33000),
                new Book("자바의 정석", 30000),
                new Book("이펙티브 자바", 36000)));

        books.sort(new Comparator<Book>() {           // 람다 이전 방식
            @Override
            public int compare(Book a, Book b) {
                return Integer.compare(a.getPrice(), b.getPrice());
            }
        });
        System.out.println("익명 클래스 정렬: " + titles(books));

        books.sort((a, b) -> b.getPrice() - a.getPrice());   // 람다 (내림차순)
        System.out.println("람다 정렬(내림차순): " + titles(books));

        books.sort(Comparator.comparing(Book::getTitle));     // 메서드 참조
        System.out.println("메서드 참조 정렬(제목순): " + titles(books));

        // 2. 내가 만든 함수형 인터페이스
        Calculator add = (a, b) -> a + b;
        Calculator multiply = (a, b) -> a * b;
        System.out.println("add: " + add.calculate(3, 5) + ", multiply: " + multiply.calculate(3, 5));
        System.out.println("apply(빼기): " + apply(10, 3, (a, b) -> a - b));

        // 3. 자바가 주는 함수형 인터페이스
        Function<String, Integer> length = s -> s.length();
        Predicate<Integer> isAdult = age -> age >= 19;
        Consumer<String> printer = s -> System.out.println("Consumer 출력: " + s);
        Supplier<String> hello = () -> "Supplier 가 만든 값";
        System.out.println("Function: " + length.apply("hello"));
        System.out.println("Predicate: " + isAdult.test(20));
        printer.accept("안녕");
        System.out.println(hello.get());

        // 4. Predicate 조합, Function 연결
        Predicate<Integer> isPositive = n -> n > 0;
        Predicate<Integer> isEven = n -> n % 2 == 0;
        System.out.println("4 는 양수이면서 짝수? " + isPositive.and(isEven).test(4));
        Function<Integer, Integer> plus1 = x -> x + 1;
        Function<Integer, Integer> times2 = x -> x * 2;
        System.out.println("(3 + 1) * 2 = " + plus1.andThen(times2).apply(3));

        // 5. 람다를 받는 메서드 — 스트림 filter 의 원리
        List<Integer> nums = List.of(3, 12, 7, 20, 8);
        System.out.println("짝수만: " + filter(nums, n -> n % 2 == 0));
        System.out.println("10 초과만: " + filter(nums, n -> n > 10));

        // 6. 메서드 참조
        List<String> names = List.of("철수", "영희");
        names.forEach(System.out::println);
        Function<String, Integer> parser = Integer::parseInt;
        System.out.println("parseInt 참조: " + (parser.apply("41") + 1));

        // 7. orElseThrow 의 Supplier — 값이 없을 때만 예외를 만들어요
        Optional<String> found = Optional.of("자바의 정석");
        System.out.println("있으면: " + found.orElseThrow(() -> new IllegalArgumentException("없음")));
        try {
            Optional.<String>empty().orElseThrow(() -> new IllegalArgumentException("책을 찾을 수 없습니다"));
        } catch (IllegalArgumentException e) {
            System.out.println("없으면: " + e.getMessage());
        }

        // 8. removeIf 의 Predicate
        List<Book> list = new ArrayList<>(books);
        list.removeIf(b -> b.getPrice() > 32000);
        System.out.println("32000원 초과 삭제: " + titles(list));
    }

    static int apply(int a, int b, Calculator calc) {
        return calc.calculate(a, b);
    }

    static List<Integer> filter(List<Integer> list, Predicate<Integer> condition) {
        List<Integer> result = new ArrayList<>();
        for (Integer n : list) {
            if (condition.test(n)) {
                result.add(n);
            }
        }
        return result;
    }

    static List<String> titles(List<Book> books) {
        List<String> result = new ArrayList<>();
        for (Book b : books) {
            result.add(b.getTitle());
        }
        return result;
    }
}

@FunctionalInterface
interface Calculator {
    int calculate(int a, int b);
}

class Book {
    private final String title;
    private final int price;

    Book(String title, int price) {
        this.title = title;
        this.price = price;
    }

    String getTitle() {
        return title;
    }

    int getPrice() {
        return price;
    }
}
