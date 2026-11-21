package com.example.demo.javabasics.ch11;

/**
 * 11장. 상속
 */
public class Ch11Inheritance {

    public static void main(String[] args) {

        // 1. 물려받은 메서드 + 자기 메서드
        Dog dog = new Dog("바둑이", "진돗개");
        dog.eat();          // 부모(Animal)에게 물려받음
        dog.bark();         // Dog 만의 메서드
        dog.sound();        // 오버라이딩한 메서드

        Cat cat = new Cat("나비");
        cat.eat();
        cat.sound();

        // 2. super.메서드() — 부모 것 실행 + 내 것 추가
        dog.introduce();

        // 3. 생성자 순서 — 부모가 먼저 만들어져요
        System.out.println("--- new B() ---");
        new B().hello();

        // 4. toString 오버라이딩 — println 은 내부에서 toString() 을 불러요
        System.out.println(dog);
        System.out.println(new Plain());   // 오버라이딩 안 하면 클래스이름@해시값

        // 5. 도형 — 같은 area() 지만 각자 다르게 계산
        Rectangle rect = new Rectangle(3, 4);
        Circle circle = new Circle(2);
        System.out.printf("%s 넓이: %.2f%n", rect.name(), rect.area());
        System.out.printf("%s 넓이: %.2f%n", circle.name(), circle.area());

        // 6. 조합 — 자동차는 엔진을 "가지고 있다"
        Car car = new Car(new Engine());
        car.start();
    }
}

class Animal {
    protected String name;

    Animal(String name) {
        this.name = name;
    }

    void eat() {
        System.out.println(name + " 이(가) 밥을 먹어요");
    }

    void sound() {
        System.out.println("...");
    }

    void introduce() {
        System.out.println("저는 동물 " + name + " 이에요.");
    }
}

class Dog extends Animal {
    private final String breed;

    Dog(String name, String breed) {
        super(name);          // 부모 생성자 먼저 (반드시 첫 줄)
        this.breed = breed;
    }

    void bark() {
        System.out.println("멍멍!");
    }

    @Override
    void sound() {
        System.out.println(name + ": 멍멍!");
    }

    @Override
    void introduce() {
        super.introduce();    // 부모의 introduce() 실행
        System.out.println("그중에서도 " + breed + " 강아지예요!");
    }

    @Override
    public String toString() {
        return "Dog{name='" + name + "', breed='" + breed + "'}";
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

class A {
    A() {
        System.out.println("A 생성");
    }

    void hello() {
        System.out.println("A 안녕");
    }
}

class B extends A {
    B() {
        // 여기 첫 줄에 super(); 가 몰래 들어가 있어요
        System.out.println("B 생성");
    }

    @Override
    void hello() {
        super.hello();
        System.out.println("B 안녕");
    }
}

class Plain {
}

class Shape {
    double area() {
        return 0;
    }

    String name() {
        return "도형";
    }
}

class Rectangle extends Shape {
    private final double width;
    private final double height;

    Rectangle(double width, double height) {
        this.width = width;
        this.height = height;
    }

    @Override
    double area() {
        return width * height;
    }

    @Override
    String name() {
        return "사각형";
    }
}

class Circle extends Shape {
    private final double radius;

    Circle(double radius) {
        this.radius = radius;
    }

    @Override
    double area() {
        return Math.PI * radius * radius;
    }

    @Override
    String name() {
        return "원";
    }
}

class Engine {
    void run() {
        System.out.println("부릉부릉 엔진 가동");
    }
}

class Car {
    private final Engine engine;   // 상속 대신 필드로 가지기 (조합)

    Car(Engine engine) {
        this.engine = engine;
    }

    void start() {
        engine.run();
    }
}
