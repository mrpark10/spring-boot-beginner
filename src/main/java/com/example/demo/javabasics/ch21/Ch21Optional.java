package com.example.demo.javabasics.ch21;

import java.util.List;
import java.util.Optional;

/**
 * 21장. Optional
 */
public class Ch21Optional {

    public static void main(String[] args) {

        List<Student> students = List.of(
                new Student("철수", 85),
                new Student("영희", 92));

        // 1. 만들기
        Optional<String> full = Optional.of("자바");
        Optional<String> empty = Optional.empty();
        String maybeNull = null;
        Optional<String> nullable = Optional.ofNullable(maybeNull);
        System.out.println(full + " / " + empty + " / " + nullable);

        // 2. orElseThrow — 없으면 예외 (스프링 단골)
        Student chulsu = findByName(students, "철수")
                .orElseThrow(() -> new IllegalArgumentException("학생 없음"));
        System.out.println("찾음: " + chulsu);
        try {
            findByName(students, "없는사람")
                    .orElseThrow(() -> new IllegalArgumentException("학생 없음"));
        } catch (IllegalArgumentException e) {
            System.out.println("orElseThrow: " + e.getMessage());
        }

        // 3. orElse / orElseGet
        int score = findByName(students, "민수").map(Student::score).orElse(0);
        System.out.println("민수 점수(없으면 0): " + score);

        System.out.println("--- orElse 는 값이 있어도 기본값을 만들어요 ---");
        findByName(students, "철수").orElse(makeDefault());
        System.out.println("--- orElseGet 은 없을 때만 만들어요 ---");
        findByName(students, "철수").orElseGet(() -> makeDefault());
        findByName(students, "민수").orElseGet(() -> makeDefault());

        // 4. ifPresent / ifPresentOrElse
        findByName(students, "영희").ifPresent(s -> System.out.println("영희 찾음! " + s.score() + "점"));
        findByName(students, "민수").ifPresentOrElse(
                s -> System.out.println("찾음"),
                () -> System.out.println("민수는 없어요"));

        // 5. map / filter — 빈 상자는 그대로 빈 상자
        Optional<String> name = findByName(students, "영희").map(Student::name);
        Optional<Student> highScore = findByName(students, "철수").filter(s -> s.score() >= 90);
        System.out.println("map: " + name + ", filter(90점 이상): " + highScore);

        // 6. null 체크 지옥 탈출
        Member withAddress = new Member("철수", new Address("서울"));
        Member noAddress = new Member("영희", null);
        System.out.println("철수 도시: " + cityOf(withAddress));
        System.out.println("영희 도시: " + cityOf(noAddress));
        System.out.println("null 회원 도시: " + cityOf(null));

        // 7. get() 은 위험해요 — 아래 // 를 지우면 NoSuchElementException
        // empty.get();
    }

    static Optional<Student> findByName(List<Student> list, String name) {
        return list.stream()
                .filter(s -> s.name().equals(name))
                .findFirst();
    }

    static Student makeDefault() {
        System.out.println("  (기본 학생을 만들었어요)");
        return new Student("기본", 0);
    }

    static String cityOf(Member member) {
        return Optional.ofNullable(member)
                .map(Member::address)
                .map(Address::city)
                .orElse("미입력");
    }
}

record Student(String name, int score) {
}

record Address(String city) {
}

record Member(String name, Address address) {
}
