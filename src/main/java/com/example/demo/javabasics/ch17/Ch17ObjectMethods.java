package com.example.demo.javabasics.ch17;

import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

/**
 * 17장. equals, hashCode, toString
 */
public class Ch17ObjectMethods {

    public static void main(String[] args) {

        // 1. toString — 오버라이딩 전/후
        System.out.println("오버라이딩 안 함: " + new PlainBook(1L, "자바의 정석"));
        Book book = new Book(1L, "자바의 정석", 30000);
        System.out.println("오버라이딩 함: " + book);
        System.out.println("리스트 출력: " + List.of(book, new Book(2L, "클린 코드", 33000)));

        // 2. equals — 기본은 == 와 같아요
        PlainBook p1 = new PlainBook(1L, "자바의 정석");
        PlainBook p2 = new PlainBook(1L, "자바의 정석");
        System.out.println("PlainBook equals? " + p1.equals(p2) + " (기본 equals = ==)");

        Book a = new Book(1L, "자바의 정석", 30000);
        Book b = new Book(1L, "자바의 정석 (개정판)", 32000);   // id 가 같으면 같은 책
        System.out.println("Book == ? " + (a == b) + ", equals? " + a.equals(b));

        // 3. hashCode 가 없으면 HashSet 에서 중복이 안 걸러져요
        Set<OnlyEqualsBook> broken = new HashSet<>();
        broken.add(new OnlyEqualsBook(1L));
        broken.add(new OnlyEqualsBook(1L));
        System.out.println("equals 만 만든 클래스 Set 크기: " + broken.size() + " 😱");

        Set<Book> correct = new HashSet<>();
        correct.add(a);
        correct.add(b);
        System.out.println("equals + hashCode 만든 클래스 Set 크기: " + correct.size() + " ✅");
        System.out.println("contains? " + correct.contains(new Book(1L, "아무 제목", 0)));

        // 4. Member — 이메일이 같으면 같은 회원
        Set<Member> members = new HashSet<>();
        members.add(new Member("a@a.com", "철수"));
        members.add(new Member("a@a.com", "김철수"));
        members.add(new Member("b@b.com", "영희"));
        System.out.println("회원 수: " + members.size());

        // 5. record — 셋 다 자동
        Point pt1 = new Point(1, 2);
        Point pt2 = new Point(1, 2);
        System.out.println("record toString: " + pt1);
        System.out.println("record equals: " + pt1.equals(pt2) + ", hashCode 같음: " + (pt1.hashCode() == pt2.hashCode()));
    }
}

class PlainBook {               // 아무것도 오버라이딩 안 함
    private final Long id;
    private final String title;

    PlainBook(Long id, String title) {
        this.id = id;
        this.title = title;
    }
}

class OnlyEqualsBook {          // equals 만 만들고 hashCode 는 빼먹음 (나쁜 예)
    private final Long id;

    OnlyEqualsBook(Long id) {
        this.id = id;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        return Objects.equals(id, ((OnlyEqualsBook) o).id);
    }
}

class Book {
    private final Long id;
    private final String title;
    private final int price;

    Book(Long id, String title, int price) {
        this.id = id;
        this.title = title;
        this.price = price;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;                          // 같은 객체
        if (o == null || getClass() != o.getClass()) {       // null 이거나 다른 클래스
            return false;
        }
        Book other = (Book) o;
        return Objects.equals(id, other.id);                 // id 가 같으면 같은 책
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);                             // equals 와 같은 필드로!
    }

    @Override
    public String toString() {
        return "Book{id=" + id + ", title='" + title + "', price=" + price + "}";
    }
}

class Member {
    private final String email;
    private final String name;

    Member(String email, String name) {
        this.email = email;
        this.name = name;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        return Objects.equals(email, ((Member) o).email);
    }

    @Override
    public int hashCode() {
        return Objects.hash(email);
    }

    @Override
    public String toString() {
        return "Member{email='" + email + "', name='" + name + "'}";
    }
}

record Point(int x, int y) {
}
