package com.example.demo.javabasics.ch14;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * 14장. 예외 처리
 */
public class Ch14Exceptions {

    public static void main(String[] args) {

        // 1. try-catch — 예외가 나도 프로그램이 계속돼요
        System.out.println("시작");
        try {
            int result = 10 / 0;
            System.out.println("결과: " + result);   // 실행 안 됨
        } catch (ArithmeticException e) {
            System.out.println("0으로 나눌 수 없어요! 이유: " + e.getMessage());
        }
        System.out.println("끝 (프로그램이 안 죽었어요)");

        // 2. 여러 예외 잡기
        for (String input : new String[]{"5", "abc", "0"}) {
            try {
                int n = Integer.parseInt(input);
                System.out.println("100 / " + n + " = " + (100 / n));
            } catch (NumberFormatException e) {
                System.out.println("'" + input + "' 은(는) 숫자가 아니에요");
            } catch (ArithmeticException e) {
                System.out.println("0 으로는 나눌 수 없어요");
            }
        }

        // 3. finally — return 이 있어도 항상 실행
        System.out.println("test() 결과: " + test());

        // 4. throw — 규칙 위반을 직접 알리기
        Account acc = new Account(10000);
        try {
            acc.withdraw(-100);
        } catch (IllegalArgumentException e) {
            System.out.println("입력 오류: " + e.getMessage());
        }
        try {
            acc.withdraw(50000);
        } catch (IllegalStateException e) {
            System.out.println("상태 오류: " + e.getMessage());
        }

        // 5. 체크 예외 + throws — 부른 쪽에서 처리
        try {
            String content = readFile("없는파일.txt");
            System.out.println(content);
        } catch (IOException e) {
            System.out.println("파일을 읽을 수 없어요: " + e.getClass().getSimpleName());
        }

        // 6. 커스텀 예외
        BookRepository repository = new BookRepository();
        repository.save(new Book(1L, "자바의 정석"));
        System.out.println("찾음: " + repository.findById(1L).getTitle());
        try {
            repository.findById(999L);
        } catch (BookNotFoundException e) {
            System.out.println(e.getMessage());
        }

        // 7. 예외를 잡지 않으면? 아래 // 를 지우면 스택 트레이스를 볼 수 있어요
        // repository.findById(777L);
    }

    static int test() {
        try {
            System.out.println("try");
            return 1;
        } catch (Exception e) {
            System.out.println("catch");
            return 2;
        } finally {
            System.out.println("finally");
        }
    }

    // 체크 예외(IOException)는 처리하거나 throws 로 떠넘겨야 컴파일돼요
    static String readFile(String path) throws IOException {
        return Files.readString(Path.of(path));
    }
}

class Account {
    private int balance;

    Account(int balance) {
        this.balance = balance;
    }

    void withdraw(int amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("출금액은 0보다 커야 합니다.");
        }
        if (amount > balance) {
            throw new IllegalStateException("잔액이 부족합니다. 잔액=" + balance);
        }
        balance -= amount;
    }
}

// 커스텀 예외 — RuntimeException 상속 + super(메시지)
class BookNotFoundException extends RuntimeException {
    BookNotFoundException(Long id) {
        super("책을 찾을 수 없습니다. id=" + id);
    }
}

class Book {
    private final Long id;
    private final String title;

    Book(Long id, String title) {
        this.id = id;
        this.title = title;
    }

    Long getId() {
        return id;
    }

    String getTitle() {
        return title;
    }
}

class BookRepository {
    private final List<Book> books = new ArrayList<>();

    void save(Book book) {
        books.add(book);
    }

    Book findById(Long id) {
        for (Book b : books) {
            if (b.getId().equals(id)) {    // Long 은 equals 로!
                return b;
            }
        }
        throw new BookNotFoundException(id);
    }
}
