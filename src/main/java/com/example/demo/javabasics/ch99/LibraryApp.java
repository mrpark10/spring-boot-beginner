package com.example.demo.javabasics.ch99;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Scanner;
import java.util.stream.Collectors;

/**
 * 99장. 종합 실습 — 콘솔 도서 관리 프로그램
 *
 * 실행하면 아래 Run 창에 메뉴가 나와요. 숫자를 입력하고 Enter 를 누르세요.
 * 구조는 스프링과 똑같이 나눴어요:  LibraryApp(Controller) → LibraryService(Service) → BookRepository(Repository)
 */
public class LibraryApp {

    public static void main(String[] args) {
        BookRepository repository = new BookRepository();
        LibraryService service = new LibraryService(repository);      // 의존성 주입을 우리가 직접 (스프링이 해주는 일)
        service.addSampleBooks();

        try (Scanner scanner = new Scanner(System.in)) {               // 14장 try-with-resources
            new LibraryConsole(service, scanner).run();
        }
    }
}

// ===== 화면 (Controller 역할): 입력을 받고 결과를 보여주기만 =====
class LibraryConsole {
    private final LibraryService service;
    private final Scanner scanner;

    LibraryConsole(LibraryService service, Scanner scanner) {
        this.service = service;
        this.scanner = scanner;
    }

    void run() {
        System.out.println("📚 도서 관리 프로그램에 오신 걸 환영해요!");
        while (true) {                                                  // 05장 무한 루프 + 탈출 조건
            printMenu();
            String choice = readLine("선택");
            if (choice == null || choice.equals("0")) {                 // 입력이 끝났거나 0 이면 종료
                System.out.println("👋 프로그램을 종료합니다.");
                return;
            }
            try {
                handle(choice);
            } catch (IllegalArgumentException | IllegalStateException e) {   // 14장 예외 처리
                System.out.println("⚠️ " + e.getMessage());
            }
        }
    }

    private void printMenu() {
        System.out.println();
        System.out.println("========== 메뉴 ==========");
        System.out.println("1. 책 등록       2. 전체 목록");
        System.out.println("3. 제목 검색     4. 대출");
        System.out.println("5. 반납          6. 삭제");
        System.out.println("7. 통계          0. 종료");
        System.out.println("==========================");
    }

    private void handle(String choice) {
        switch (choice) {                                               // 04장 switch (화살표)
            case "1" -> register();
            case "2" -> printBooks(service.findAll());
            case "3" -> printBooks(service.search(readLine("검색어")));
            case "4" -> {
                Book book = service.borrow(readId());
                System.out.println("✅ 대출 완료: " + book.getTitle() + " (반납 기한 " + book.getDueDate() + ")");
            }
            case "5" -> {
                int lateDays = service.giveBack(readId());
                System.out.println(lateDays > 0 ? "✅ 반납 완료 (연체 " + lateDays + "일)" : "✅ 반납 완료");
            }
            case "6" -> {
                service.delete(readId());
                System.out.println("🗑️ 삭제 완료");
            }
            case "7" -> printStats();
            default -> System.out.println("메뉴 번호를 다시 확인해주세요.");
        }
    }

    private void register() {
        String title = readLine("제목");
        String author = readLine("저자");
        String category = readLine("분류 (예: 소설, 프로그래밍)");
        Book book = service.register(title, author, category);
        System.out.println("✅ 등록 완료: " + book);
    }

    private void printBooks(List<Book> books) {
        if (books.isEmpty()) {
            System.out.println("(책이 없어요)");
            return;
        }
        books.forEach(System.out::println);                             // 19장 메서드 참조
    }

    private void printStats() {
        Map<String, Long> byCategory = service.countByCategory();
        Map<BookStatus, Long> byStatus = service.countByStatus();
        System.out.println("📊 분류별: " + byCategory);
        System.out.println("📊 상태별: " + byStatus);
        System.out.println("📊 전체: " + service.findAll().size() + "권");
    }

    private Long readId() {
        String input = readLine("책 번호");
        try {
            return Long.parseLong(input);                               // 02장 문자열 → 숫자
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("번호는 숫자로 입력해주세요: " + input);
        }
    }

    private String readLine(String label) {
        System.out.print(label + " > ");
        if (!scanner.hasNextLine()) {
            return null;
        }
        return scanner.nextLine().strip();                              // 13장 strip
    }
}

// ===== 비즈니스 규칙 (Service 역할) =====
class LibraryService {
    static final int LOAN_DAYS = 14;                                    // 10장 상수

    private final BookRepository repository;                            // 12장 의존성 (생성자 주입)

    LibraryService(BookRepository repository) {
        this.repository = repository;
    }

    Book register(String title, String author, String category) {
        if (title == null || title.isBlank()) {                         // 04장 Guard Clause
            throw new IllegalArgumentException("제목은 필수입니다.");
        }
        if (repository.existsByTitle(title)) {
            throw new IllegalStateException("이미 등록된 책입니다: " + title);
        }
        String safeAuthor = (author == null || author.isBlank()) ? "미상" : author;   // 03장 삼항
        String safeCategory = (category == null || category.isBlank()) ? "기타" : category;
        return repository.save(title, safeAuthor, safeCategory);
    }

    List<Book> findAll() {
        return repository.findAll().stream()
                .sorted(Comparator.comparing(Book::getId))              // 20장 스트림 정렬
                .toList();
    }

    List<Book> search(String keyword) {
        if (keyword == null || keyword.isBlank()) {
            return List.of();
        }
        String lower = keyword.toLowerCase();
        return findAll().stream()
                .filter(b -> b.getTitle().toLowerCase().contains(lower))
                .toList();
    }

    Book borrow(Long id) {
        Book book = findById(id);
        book.borrow(LocalDate.now().plusDays(LOAN_DAYS));               // 22장 날짜 계산
        return book;
    }

    int giveBack(Long id) {
        Book book = findById(id);
        LocalDate due = book.getDueDate();
        book.giveBack();
        long late = ChronoUnit.DAYS.between(due, LocalDate.now());
        return (int) Math.max(0, late);
    }

    void delete(Long id) {
        Book book = findById(id);
        if (book.getStatus() == BookStatus.BORROWED) {                  // 18장 enum 은 == 비교 OK
            throw new IllegalStateException("대출 중인 책은 삭제할 수 없습니다.");
        }
        repository.deleteById(id);
    }

    Map<String, Long> countByCategory() {
        return repository.findAll().stream()
                .collect(Collectors.groupingBy(Book::getCategory, LinkedHashMap::new, Collectors.counting()));
    }

    Map<BookStatus, Long> countByStatus() {
        return repository.findAll().stream()
                .collect(Collectors.groupingBy(Book::getStatus, LinkedHashMap::new, Collectors.counting()));
    }

    void addSampleBooks() {
        register("자바의 정석", "남궁성", "프로그래밍");
        register("클린 코드", "로버트 마틴", "프로그래밍");
        register("어린 왕자", "생텍쥐페리", "소설");
    }

    private Book findById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException(id + "번 책을 찾을 수 없습니다."));   // 21장
    }
}

// ===== 데이터 저장 (Repository 역할) =====
class BookRepository {
    private final Map<Long, Book> store = new LinkedHashMap<>();        // 15장 Map
    private long sequence = 0;

    Book save(String title, String author, String category) {
        sequence++;
        Book book = new Book(sequence, title, author, category);
        store.put(book.getId(), book);
        return book;
    }

    Optional<Book> findById(Long id) {
        return Optional.ofNullable(store.get(id));                      // 21장 ofNullable
    }

    List<Book> findAll() {
        return new ArrayList<>(store.values());                         // 내부 Map 을 그대로 내주지 않기
    }

    boolean existsByTitle(String title) {
        return store.values().stream().anyMatch(b -> b.getTitle().equalsIgnoreCase(title));
    }

    void deleteById(Long id) {
        store.remove(id);
    }
}

// ===== 도메인 =====
enum BookStatus {                                                       // 18장 enum
    AVAILABLE("대출 가능"),
    BORROWED("대출 중");

    private final String label;

    BookStatus(String label) {
        this.label = label;
    }

    @Override
    public String toString() {
        return label;
    }
}

class Book {                                                            // 08·09장 캡슐화
    private final Long id;
    private final String title;
    private final String author;
    private final String category;
    private BookStatus status = BookStatus.AVAILABLE;
    private LocalDate dueDate;

    Book(Long id, String title, String author, String category) {
        this.id = id;
        this.title = title;
        this.author = author;
        this.category = category;
    }

    // setter 대신 "의미 있는 행동" 으로만 상태가 바뀌어요
    void borrow(LocalDate dueDate) {
        if (status == BookStatus.BORROWED) {
            throw new IllegalStateException("이미 대출 중인 책입니다: " + title);
        }
        this.status = BookStatus.BORROWED;
        this.dueDate = dueDate;
    }

    void giveBack() {
        if (status == BookStatus.AVAILABLE) {
            throw new IllegalStateException("대출 중인 책이 아닙니다: " + title);
        }
        this.status = BookStatus.AVAILABLE;
        this.dueDate = null;
    }

    Long getId() {
        return id;
    }

    String getTitle() {
        return title;
    }

    String getCategory() {
        return category;
    }

    BookStatus getStatus() {
        return status;
    }

    LocalDate getDueDate() {
        return dueDate;
    }

    @Override
    public String toString() {                                          // 17장 toString
        String due = dueDate == null ? "" : " / 반납 기한 " + dueDate;
        return String.format("[%d] %s - %s (%s) · %s%s", id, title, author, category, status, due);
    }
}
