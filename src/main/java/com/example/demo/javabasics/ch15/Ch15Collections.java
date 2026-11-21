package com.example.demo.javabasics.ch15;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

/**
 * 15장. 컬렉션 — List, Set, Map
 */
public class Ch15Collections {

    public static void main(String[] args) {

        // 1. List — 순서 O, 중복 O
        List<String> fruits = new ArrayList<>();
        fruits.add("사과");
        fruits.add("바나나");
        fruits.add("사과");
        fruits.add(1, "포도");
        System.out.println("List: " + fruits + ", 크기: " + fruits.size());
        System.out.println("0번: " + fruits.get(0) + ", 포도 있음? " + fruits.contains("포도"));
        fruits.remove("바나나");
        fruits.set(0, "딸기");
        System.out.println("수정 후: " + fruits);

        // 2. remove(int) vs remove(Object)
        List<Integer> nums = new ArrayList<>(List.of(10, 20, 30));
        nums.remove(1);                     // 인덱스 1 삭제
        System.out.println("remove(1) 후: " + nums);
        nums.remove(Integer.valueOf(10));   // 값 10 삭제
        System.out.println("remove(값 10) 후: " + nums);

        // 3. List.of 는 수정 불가
        List<String> colors = List.of("빨강", "초록");
        try {
            colors.add("파랑");
        } catch (UnsupportedOperationException e) {
            System.out.println("List.of 는 수정할 수 없어요");
        }

        // 4. Set — 중복 X
        Set<String> visitors = new HashSet<>();
        visitors.add("철수");
        visitors.add("영희");
        boolean added = visitors.add("철수");
        System.out.println("Set: " + visitors + ", 철수 다시 추가됨? " + added);
        Set<Integer> unique = new LinkedHashSet<>(List.of(3, 8, 1, 9, 4, 8));
        System.out.println("중복 제거(순서 유지): " + unique);

        // 5. Map — 키 → 값
        Map<String, Integer> scores = new HashMap<>();
        scores.put("철수", 90);
        scores.put("영희", 85);
        scores.put("민수", 77);
        scores.put("철수", 95);              // 같은 키 → 덮어쓰기
        System.out.println("철수 점수: " + scores.get("철수"));
        System.out.println("없는 사람: " + scores.get("없음") + " / 기본값: " + scores.getOrDefault("없음", 0));
        for (Map.Entry<String, Integer> entry : new TreeMap<>(scores).entrySet()) {   // TreeMap = 키 정렬
            System.out.println("  " + entry.getKey() + " → " + entry.getValue());
        }

        // 6. 단어 개수 세기
        String sentence = "나는 자바를 좋아하고 너는 자바를 싫어한다 나는";
        Map<String, Integer> count = new HashMap<>();
        for (String word : sentence.split(" ")) {
            count.put(word, count.getOrDefault(word, 0) + 1);
        }
        System.out.println("단어 개수: " + count);

        // 7. Map 으로 만든 저장소 — id 로 바로 찾기
        BookRepository repository = new BookRepository();
        repository.save(new Book(1L, "자바의 정석", "남궁성", 30000));
        repository.save(new Book(2L, "클린 코드", "로버트 마틴", 33000));
        repository.save(new Book(3L, "이펙티브 자바", "조슈아 블로크", 36000));
        repository.save(new Book(4L, "토비의 스프링", "이일민", 36000));
        System.out.println("2번 책: " + repository.findById(2L).getTitle());

        // 8. 정렬 — 가격 내림차순, 같으면 제목순
        List<Book> books = repository.findAll();
        books.sort(Comparator.comparing(Book::getPrice).reversed()
                .thenComparing(Book::getTitle));
        for (Book b : books) {
            System.out.println("  " + b.getPrice() + "원 " + b.getTitle());
        }

        // 9. 기본 정렬 & Collections
        List<Integer> numbers = new ArrayList<>(List.of(5, 2, 9, 1));
        Collections.sort(numbers);
        System.out.println("정렬: " + numbers + ", 최대: " + Collections.max(numbers));

        // 10. 반복 중 삭제는 removeIf 로
        List<String> letters = new ArrayList<>(List.of("a", "b", "c", "b"));
        letters.removeIf(s -> s.equals("b"));
        System.out.println("removeIf 후: " + letters);
    }
}

class Book {
    private final Long id;
    private final String title;
    private final String author;
    private final int price;

    Book(Long id, String title, String author, int price) {
        this.id = id;
        this.title = title;
        this.author = author;
        this.price = price;
    }

    Long getId() {
        return id;
    }

    String getTitle() {
        return title;
    }

    String getAuthor() {
        return author;
    }

    int getPrice() {
        return price;
    }
}

class BookRepository {
    private final Map<Long, Book> store = new HashMap<>();

    void save(Book book) {
        store.put(book.getId(), book);
    }

    Book findById(Long id) {
        return store.get(id);
    }

    List<Book> findAll() {
        return new ArrayList<>(store.values());   // 내부 Map 을 그대로 내주지 않고 새 리스트로
    }
}
