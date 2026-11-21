package com.example.demo.javabasics.ch18;

/**
 * 18장. enum 과 record
 */
public class Ch18EnumRecord {

    public static void main(String[] args) {

        // 1. enum 기본
        OrderStatus status = OrderStatus.PAID;
        System.out.println("상태: " + status + ", 이름: " + status.name() + ", 순서: " + status.ordinal());
        System.out.println("valueOf: " + OrderStatus.valueOf("SHIPPING"));
        System.out.println("== 비교: " + (status == OrderStatus.PAID));
        System.out.print("모든 상태: ");
        for (OrderStatus s : OrderStatus.values()) {
            System.out.print(s + " ");
        }
        System.out.println();

        // 2. enum + switch — 모든 경우를 써서 default 가 필요 없어요
        for (OrderStatus s : OrderStatus.values()) {
            String message = switch (s) {
                case PENDING -> "주문이 접수되었어요";
                case PAID -> "결제가 완료되었어요";
                case SHIPPING -> "배송 중이에요";
                case DELIVERED -> "배송이 완료되었어요";
                case CANCELLED -> "취소된 주문이에요";
            };
            System.out.println(s + " → " + message + " (취소 가능? " + s.canCancel() + ")");
        }

        // 3. 필드와 메서드를 가진 enum
        int price = 20000;
        for (Grade g : Grade.values()) {
            System.out.println(g.getLabel() + " 등급: " + price + "원 → " + g.finalPrice(price) + "원");
        }

        // 4. static 팩토리 메서드를 가진 enum
        System.out.println("7월은 " + Season.of(7).getKorean());
        System.out.println("12월은 " + Season.of(12).getKorean());

        // 5. 잘못된 문자열 → valueOf 는 예외
        try {
            OrderStatus.valueOf("바나나");
        } catch (IllegalArgumentException e) {
            System.out.println("없는 enum 이름: " + e.getMessage());
        }

        // 6. record — 생성자, 접근자, toString, equals 가 자동
        BookResponse r1 = new BookResponse(1L, "자바의 정석", 30000);
        BookResponse r2 = new BookResponse(1L, "자바의 정석", 30000);
        System.out.println(r1);
        System.out.println("제목: " + r1.title() + " (getTitle 이 아니라 title())");
        System.out.println("== ? " + (r1 == r2) + ", equals ? " + r1.equals(r2));

        // 7. record 에 메서드 추가 + 컴팩트 생성자로 검사
        Student s = new Student("철수", 85);
        System.out.println(s.name() + " 합격? " + s.isPassed());
        try {
            new Student("영희", 150);
        } catch (IllegalArgumentException e) {
            System.out.println("생성 거부: " + e.getMessage());
        }

        // 8. 엔티티(일반 클래스) → 응답 DTO(record) 변환
        Book entity = new Book(7L, "클린 코드", 33000);
        BookResponse response = BookResponse.from(entity);
        System.out.println("변환 결과: " + response);

        // 9. record 는 불변 — 바꾸려면 새 객체
        Point p = new Point(1, 2);
        Point moved = p.withX(10);
        System.out.println(p + " → " + moved);
    }
}

enum OrderStatus {
    PENDING, PAID, SHIPPING, DELIVERED, CANCELLED;

    boolean canCancel() {
        return this == PENDING || this == PAID;
    }
}

enum Grade {
    BRONZE("브론즈", 0),
    SILVER("실버", 5),
    GOLD("골드", 10);

    private final String label;
    private final int discountPercent;

    Grade(String label, int discountPercent) {
        this.label = label;
        this.discountPercent = discountPercent;
    }

    String getLabel() {
        return label;
    }

    int finalPrice(int price) {
        return price - price * discountPercent / 100;
    }
}

enum Season {
    SPRING("봄"), SUMMER("여름"), FALL("가을"), WINTER("겨울");

    private final String korean;

    Season(String korean) {
        this.korean = korean;
    }

    String getKorean() {
        return korean;
    }

    static Season of(int month) {
        return switch (month) {
            case 3, 4, 5 -> SPRING;
            case 6, 7, 8 -> SUMMER;
            case 9, 10, 11 -> FALL;
            case 12, 1, 2 -> WINTER;
            default -> throw new IllegalArgumentException("잘못된 월: " + month);
        };
    }
}

// 일반 클래스 (JPA 엔티티라고 생각하세요)
class Book {
    private final Long id;
    private final String title;
    private final int price;

    Book(Long id, String title, int price) {
        this.id = id;
        this.title = title;
        this.price = price;
    }

    Long getId() {
        return id;
    }

    String getTitle() {
        return title;
    }

    int getPrice() {
        return price;
    }
}

// record — 응답 DTO
record BookResponse(Long id, String title, int price) {
    static BookResponse from(Book book) {
        return new BookResponse(book.getId(), book.getTitle(), book.getPrice());
    }
}

record Student(String name, int score) {
    Student {                                   // 컴팩트 생성자 — 검사만
        if (score < 0 || score > 100) {
            throw new IllegalArgumentException("점수는 0~100 이어야 합니다: " + score);
        }
    }

    boolean isPassed() {
        return score >= 60;
    }
}

record Point(int x, int y) {
    Point withX(int newX) {
        return new Point(newX, y);
    }
}
