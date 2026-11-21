package com.example.demo.javabasics.ch09;

/**
 * 09장. 생성자와 캡슐화
 */
public class Ch09Encapsulation {

    public static void main(String[] args) {

        // 1. 생성자 — 만들면서 필요한 값을 한 번에
        Student s1 = new Student("철수", 20, 90);
        Student s2 = new Student("영희", 21);   // 점수 없이 → 생성자 오버로딩 + this(...)
        System.out.println(s1.getName() + " " + s1.getScore() + "점");
        System.out.println(s2.getName() + " " + s2.getScore() + "점");
        // Student s3 = new Student();   // ← 주석을 풀면 에러: 기본 생성자가 없어요

        // 2. 캡슐화 — 잔액은 메서드로만 바꿀 수 있어요
        Account acc = new Account("철수", 10000);
        acc.deposit(5000);
        acc.withdraw(3000);
        System.out.println(acc.getOwner() + " 잔액: " + acc.getBalance());
        // acc.balance = -999999;   // ← 주석을 풀면 에러: balance has private access

        // 3. 규칙을 어기면 예외로 거부 (예외는 14장에서 자세히)
        try {
            acc.withdraw(1_000_000);
        } catch (IllegalStateException e) {
            System.out.println("출금 거부: " + e.getMessage());
        }

        // 4. setter 에서 검사하기
        Book book = new Book("자바의 정석", 30000);
        book.setPrice(27000);
        System.out.println(book.getTitle() + " → " + book.getPrice() + "원");
        try {
            book.setPrice(-100);
        } catch (IllegalArgumentException e) {
            System.out.println("가격 변경 거부: " + e.getMessage());
        }

        // 5. 재고 — setter 없이 의미 있는 행동(sell)으로만 바뀌게
        Product product = new Product("키보드", 50000, 3);
        product.sell(2);
        product.sell(5);
        System.out.println(product.getName() + " 남은 재고: " + product.getStock());
    }
}

class Student {
    private String name;
    private int age;
    private int score;

    Student(String name, int age, int score) {
        this.name = name;      // this.name = 필드, name = 매개변수
        this.age = age;
        this.score = score;
    }

    Student(String name, int age) {
        this(name, age, 0);    // 다른 생성자 호출 (반드시 첫 줄)
    }

    public String getName() {
        return name;
    }

    public int getAge() {
        return age;
    }

    public int getScore() {
        return score;
    }
}

class Account {
    private final String owner;
    private int balance;

    Account(String owner, int balance) {
        this.owner = owner;
        this.balance = balance;
    }

    public void deposit(int amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("입금액은 0보다 커야 합니다.");
        }
        balance += amount;
    }

    public void withdraw(int amount) {
        if (amount > balance) {
            throw new IllegalStateException("잔액이 부족합니다.");
        }
        balance -= amount;
    }

    public String getOwner() {
        return owner;
    }

    public int getBalance() {
        return balance;
    }
}

class Book {
    private final String title;   // 제목은 setter 가 없어요 → 만든 뒤 못 바꿈
    private int price;

    Book(String title, int price) {
        this.title = title;
        setPrice(price);          // 생성자에서도 같은 검사를 재사용
    }

    public String getTitle() {
        return title;
    }

    public int getPrice() {
        return price;
    }

    public void setPrice(int price) {
        if (price < 0) {
            throw new IllegalArgumentException("가격은 0 이상이어야 합니다.");
        }
        this.price = price;
    }
}

class Product {
    private final String name;
    private final int price;
    private int stock;

    Product(String name, int price, int stock) {
        this.name = name;
        this.price = price;
        this.stock = stock;
    }

    public void sell(int quantity) {
        if (quantity > stock) {
            System.out.println("재고 부족 (요청 " + quantity + ", 재고 " + stock + ")");
            return;
        }
        stock -= quantity;
    }

    public String getName() {
        return name;
    }

    public int getPrice() {
        return price;
    }

    public int getStock() {
        return stock;
    }
}
