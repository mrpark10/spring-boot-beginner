package com.example.demo.javabasics.ch16;

import java.util.List;

/**
 * 16장. 제네릭
 */
public class Ch16Generics {

    public static void main(String[] args) {

        // 1. 제네릭 클래스 — 타입을 쓸 때 정해요
        Box<String> stringBox = new Box<>();
        stringBox.put("사과");
        String fruit = stringBox.get();           // 형변환 필요 없음
        // stringBox.put(100);                    // ← 주석을 풀면 컴파일 에러

        Box<Integer> intBox = new Box<>();
        intBox.put(100);
        int number = intBox.get();
        System.out.println("Box<String>: " + fruit + ", Box<Integer>: " + number);

        // 2. 타입 매개변수 여러 개
        Pair<String, Integer> pair = new Pair<>("철수", 90);
        Pair<Integer, String> swapped = pair.swap();
        System.out.println("Pair: " + pair.getFirst() + ", " + pair.getSecond());
        System.out.println("swap: " + swapped.getFirst() + ", " + swapped.getSecond());

        // 3. 제네릭 메서드 — T 를 자바가 추론해요
        String first = getFirst(List.of("a", "b", "c"));
        Integer firstNum = getFirst(List.of(1, 2, 3));
        System.out.println("getFirst: " + first + ", " + firstNum);

        // 4. 제한된 제네릭 <T extends Number>
        System.out.println("sum(정수): " + sum(List.of(1, 2, 3)));
        System.out.println("sum(실수): " + sum(List.of(1.5, 2.5)));
        // sum(List.of("a", "b"));               // ← 컴파일 에러: String 은 Number 가 아님

        // 5. <T extends Comparable<T>>
        System.out.println("max(숫자): " + max(List.of(3, 9, 2)));
        System.out.println("max(문자열): " + max(List.of("사과", "포도", "귤")));

        // 6. 와일드카드 — 아무 타입의 리스트든
        printList(List.of("가", "나"));
        printList(List.of(10, 20));

        // 7. 공통 응답 형식 — 실무에서 자주 쓰는 제네릭 record
        ApiResponse<String> ok = ApiResponse.ok("저장 완료");
        ApiResponse<List<Integer>> listResponse = ApiResponse.ok(List.of(1, 2, 3));
        ApiResponse<Void> fail = ApiResponse.fail("책을 찾을 수 없습니다");
        System.out.println(ok);
        System.out.println(listResponse);
        System.out.println(fail);
    }

    static <T> T getFirst(List<T> list) {
        return list.get(0);
    }

    static <T extends Number> double sum(List<T> list) {
        double total = 0;
        for (T n : list) {
            total += n.doubleValue();    // Number 의 메서드를 쓸 수 있어요
        }
        return total;
    }

    static <T extends Comparable<T>> T max(List<T> list) {
        T result = list.get(0);
        for (T item : list) {
            if (item.compareTo(result) > 0) {
                result = item;
            }
        }
        return result;
    }

    static void printList(List<?> list) {
        System.out.println("printList: " + list);
    }
}

class Box<T> {
    private T item;

    void put(T item) {
        this.item = item;
    }

    T get() {
        return item;
    }
}

class Pair<A, B> {
    private final A first;
    private final B second;

    Pair(A first, B second) {
        this.first = first;
        this.second = second;
    }

    A getFirst() {
        return first;
    }

    B getSecond() {
        return second;
    }

    Pair<B, A> swap() {
        return new Pair<>(second, first);
    }
}

// record 는 18장에서 자세히 — 여기선 "제네릭 데이터 상자" 로 봐주세요
record ApiResponse<T>(boolean success, T data, String message) {

    static <T> ApiResponse<T> ok(T data) {
        return new ApiResponse<>(true, data, null);
    }

    static <T> ApiResponse<T> fail(String message) {
        return new ApiResponse<>(false, null, message);
    }
}
