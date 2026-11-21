package com.example.demo.javabasics.ch20;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

/**
 * 20장. 스트림
 */
public class Ch20Streams {

    public static void main(String[] args) {

        List<Book> books = List.of(
                new Book("자바의 정석", "남궁성", 30000, "프로그래밍"),
                new Book("클린 코드", "로버트 마틴", 33000, "프로그래밍"),
                new Book("어린 왕자", "생텍쥐페리", 9000, "소설"),
                new Book("데미안", "헤세", 11000, "소설"),
                new Book("이펙티브 자바", "조슈아 블로크", 36000, "프로그래밍"));

        // 1. filter → sorted → map → toList
        List<String> expensiveTitles = books.stream()
                .filter(b -> b.price() >= 30000)
                .sorted(Comparator.comparing(Book::price).reversed())
                .map(Book::title)
                .toList();
        System.out.println("3만원 이상, 비싼 순 제목: " + expensiveTitles);

        // 2. 원본은 그대로
        System.out.println("원본 첫 번째 책: " + books.get(0).title());

        // 3. 엔티티 → DTO 변환 (스프링 단골 패턴)
        List<BookResponse> responses = books.stream()
                .map(BookResponse::from)
                .toList();
        System.out.println("DTO 변환: " + responses.get(0));

        // 4. 세기 & 계산
        long count = books.stream().filter(b -> b.price() > 20000).count();
        int total = books.stream().mapToInt(Book::price).sum();
        double avg = books.stream().mapToInt(Book::price).average().orElse(0);
        System.out.println("2만원 초과: " + count + "권, 합계: " + total + ", 평균: " + avg);

        // 5. 확인하기
        System.out.println("35000원 넘는 책 있음? " + books.stream().anyMatch(b -> b.price() > 35000));
        System.out.println("전부 5000원 넘음? " + books.stream().allMatch(b -> b.price() > 5000));

        // 6. 하나 찾기 → Optional
        Optional<Book> firstNovel = books.stream()
                .filter(b -> b.category().equals("소설"))
                .findFirst();
        System.out.println("첫 소설: " + firstNovel.map(Book::title).orElse("없음"));
        Book cheapest = books.stream().min(Comparator.comparing(Book::price)).orElseThrow();
        System.out.println("가장 싼 책: " + cheapest.title());

        // 7. joining
        String joined = books.stream().map(Book::title).collect(Collectors.joining(", "));
        System.out.println("joining: " + joined);

        // 8. groupingBy — TreeMap 으로 감싸서 출력 순서를 고정했어요
        Map<String, List<String>> titlesByCategory = books.stream()
                .collect(Collectors.groupingBy(Book::category,
                        TreeMap::new,
                        Collectors.mapping(Book::title, Collectors.toList())));
        Map<String, Long> countByCategory = books.stream()
                .collect(Collectors.groupingBy(Book::category, TreeMap::new, Collectors.counting()));
        Map<String, Integer> sumByCategory = books.stream()
                .collect(Collectors.groupingBy(Book::category, TreeMap::new, Collectors.summingInt(Book::price)));
        System.out.println("카테고리별 제목: " + titlesByCategory);
        System.out.println("카테고리별 개수: " + countByCategory);
        System.out.println("카테고리별 합계: " + sumByCategory);

        // 9. partitioningBy, toMap
        Map<Boolean, List<String>> split = books.stream()
                .collect(Collectors.partitioningBy(b -> b.price() >= 20000,
                        Collectors.mapping(Book::title, Collectors.toList())));
        System.out.println("2만원 기준 나누기: " + split);
        Map<String, Integer> priceByTitle = books.stream()
                .collect(Collectors.toMap(Book::title, Book::price, (a, b) -> a, TreeMap::new));
        System.out.println("제목 → 가격: " + priceByTitle);

        // 10. flatMap
        List<List<String>> nested = List.of(List.of("사과", "배"), List.of("포도"), List.of("귤", "감"));
        System.out.println("flatMap: " + nested.stream().flatMap(List::stream).toList());

        // 11. 숫자 스트림, skip + limit (페이지네이션)
        System.out.println("1~100 합: " + IntStream.rangeClosed(1, 100).sum());
        List<String> page2 = books.stream().skip(2).limit(2).map(Book::title).toList();
        System.out.println("2페이지(한 페이지 2권): " + page2);

        // 12. 연습문제 — 학생 데이터
        List<Student> students = List.of(
                new Student("철수", 1, 85), new Student("영희", 2, 92),
                new Student("민수", 1, 58), new Student("지영", 3, 77),
                new Student("현우", 2, 64), new Student("수진", 3, 99));

        List<String> top3 = students.stream()
                .sorted(Comparator.comparing(Student::score).reversed())
                .limit(3)
                .map(Student::name)
                .toList();
        Map<Integer, Double> avgByGrade = students.stream()
                .collect(Collectors.groupingBy(Student::grade, TreeMap::new, Collectors.averagingInt(Student::score)));
        System.out.println("상위 3명: " + top3);
        System.out.println("학년별 평균: " + avgByGrade);
    }
}

record Book(String title, String author, int price, String category) {
}

record BookResponse(String title, int price) {
    static BookResponse from(Book book) {
        return new BookResponse(book.title(), book.price());
    }
}

record Student(String name, int grade, int score) {
}
