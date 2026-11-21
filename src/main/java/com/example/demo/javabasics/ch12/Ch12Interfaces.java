package com.example.demo.javabasics.ch12;

/**
 * 12장. 다형성과 인터페이스
 */
public class Ch12Interfaces {

    public static void main(String[] args) {

        // 1. 다형성 — 부모 타입 배열에 여러 자식 객체
        Animal[] animals = {new Dog("바둑이"), new Cat("나비"), new Dog("흰둥이")};
        for (Animal a : animals) {
            a.sound();            // 같은 호출, 실제 객체에 따라 다른 동작
        }

        // 2. 매개변수로 부모 타입을 받으면 어떤 자식이든 OK
        makeSound(new Cat("치즈"));

        // 3. instanceof + 패턴 매칭
        Animal unknown = new Dog("뽀삐");
        if (unknown instanceof Dog d) {
            d.fetch();            // Dog 만의 기능
        }

        // 4. 인터페이스 — 결제 수단 바꿔 끼우기 (의존성 주입)
        OrderService kakaoOrder = new OrderService(new KakaoPay());
        OrderService cardOrder = new OrderService(new CardPay());
        OrderService testOrder = new OrderService(new FakePay());
        kakaoOrder.order("치킨", 20000);
        cardOrder.order("피자", 25000);
        testOrder.order("테스트 상품", 1000);

        // 5. default 메서드
        Payment payment = new KakaoPay();
        payment.payWithLog(5000);

        // 6. 알림 — 인터페이스 배열
        Notifier[] notifiers = {new EmailNotifier(), new SmsNotifier()};
        for (Notifier n : notifiers) {
            n.send("주문이 완료되었습니다");
        }
        new SignUpService(new EmailNotifier()).signUp("철수");
        new SignUpService(new SmsNotifier()).signUp("영희");
    }

    static void makeSound(Animal animal) {
        animal.sound();
    }
}

// ===== 추상 클래스 =====
abstract class Animal {
    protected final String name;

    Animal(String name) {
        this.name = name;
    }

    abstract void sound();      // 몸통 없음 → 자식이 반드시 구현

    void eat() {
        System.out.println(name + " 이(가) 먹어요");
    }
}

class Dog extends Animal {
    Dog(String name) {
        super(name);
    }

    @Override
    void sound() {
        System.out.println(name + ": 멍멍!");
    }

    void fetch() {
        System.out.println(name + " 이(가) 공을 물어와요");
    }
}

class Cat extends Animal {
    Cat(String name) {
        super(name);
    }

    @Override
    void sound() {
        System.out.println(name + ": 야옹~");
    }
}

// ===== 인터페이스 =====
interface Payment {
    void pay(int amount);

    String name();

    default void payWithLog(int amount) {
        System.out.println("[결제 시작] " + name() + " " + amount + "원");
        pay(amount);
        System.out.println("[결제 끝]");
    }
}

class KakaoPay implements Payment {
    @Override
    public void pay(int amount) {
        System.out.println("카카오페이로 " + amount + "원 결제");
    }

    @Override
    public String name() {
        return "카카오페이";
    }
}

class CardPay implements Payment {
    @Override
    public void pay(int amount) {
        System.out.println("신용카드로 " + amount + "원 결제");
    }

    @Override
    public String name() {
        return "신용카드";
    }
}

class FakePay implements Payment {     // 테스트용 가짜 — 진짜 돈이 안 나가요
    @Override
    public void pay(int amount) {
        System.out.println("(테스트) " + amount + "원 결제한 척");
    }

    @Override
    public String name() {
        return "가짜결제";
    }
}

// OrderService 는 Payment "인터페이스" 만 알아요. 어떤 결제인지는 밖에서 넣어줘요.
class OrderService {
    private final Payment payment;

    OrderService(Payment payment) {
        this.payment = payment;
    }

    void order(String item, int price) {
        System.out.print(item + " 주문 → ");
        payment.pay(price);
    }
}

interface Notifier {
    void send(String message);
}

class EmailNotifier implements Notifier {
    @Override
    public void send(String message) {
        System.out.println("[이메일] " + message);
    }
}

class SmsNotifier implements Notifier {
    @Override
    public void send(String message) {
        System.out.println("[문자] " + message);
    }
}

class SignUpService {
    private final Notifier notifier;

    SignUpService(Notifier notifier) {
        this.notifier = notifier;
    }

    void signUp(String name) {
        notifier.send(name + " 님 가입을 환영합니다");
    }
}
