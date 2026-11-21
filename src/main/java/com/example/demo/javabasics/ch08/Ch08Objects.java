package com.example.demo.javabasics.ch08;

/**
 * 08장. 클래스와 객체
 * 실습 편의를 위해 한 파일에 클래스를 여러 개 넣었어요. (실무에선 클래스 하나 = 파일 하나)
 */
public class Ch08Objects {

    public static void main(String[] args) {

        // 1. new 로 객체 만들기, . 으로 사용하기
        Student s1 = new Student();
        s1.name = "철수";
        s1.age = 20;
        s1.score = 90;

        Student s2 = new Student();
        s2.name = "영희";
        s2.age = 21;
        s2.score = 55;

        s1.introduce();
        s2.introduce();
        System.out.println(s1.name + " 합격? " + s1.isPassed());
        System.out.println(s2.name + " 합격? " + s2.isPassed());

        // 2. 필드의 기본값
        Student blank = new Student();
        System.out.println("기본값 — name: " + blank.name + ", age: " + blank.age);

        // 3. 참조 — b = a 는 같은 객체를 가리켜요
        Student a = new Student();
        a.name = "철수";
        Student b = a;
        b.name = "영희";
        System.out.println("a.name = " + a.name + " (b 로 바꿨는데 a 도 바뀜)");

        // 4. == 는 "같은 객체인가?" 를 비교해요
        Student x = new Student();
        x.name = "철수";
        Student y = new Student();
        y.name = "철수";
        System.out.println("a == b ? " + (a == b));   // true
        System.out.println("x == y ? " + (x == y));   // false (내용은 같지만 다른 객체)

        // 5. 객체를 만들어 돌려주는 메서드 / 객체를 받는 메서드
        Student kim = createStudent("김철수", 88);
        printStudent(kim);

        // 6. 객체 배열 — new Student[3] 은 빈 칸만 만들어요 (전부 null)
        Student[] students = new Student[3];
        students[0] = createStudent("철수", 90);
        students[1] = createStudent("영희", 55);
        students[2] = createStudent("민수", 77);
        for (Student s : students) {
            if (s.isPassed()) {
                System.out.println(s.name + " 합격");
            }
        }

        // 7. 은행 계좌
        Account account = new Account();
        account.owner = "철수";
        account.deposit(10000);
        account.withdraw(3000);
        account.withdraw(50000);
        System.out.println(account.owner + " 잔액: " + account.balance);
        account.balance = -1000000;   // 😱 밖에서 마음대로 바꿀 수 있어요 → 09장 캡슐화로 해결
        System.out.println("누가 잔액을 바꿨어요: " + account.balance);

        // 8. null — 아래 // 를 지우면 NullPointerException 을 볼 수 있어요
        Student nobody = null;
        if (nobody != null) {
            nobody.introduce();
        }
        // nobody.introduce();
    }

    static Student createStudent(String name, int score) {
        Student s = new Student();
        s.name = name;
        s.score = score;
        return s;
    }

    static void printStudent(Student s) {
        System.out.println(s.name + " - " + s.score + "점");
    }
}

// 학생 설계도 (클래스)
class Student {
    // 필드 — 데이터
    String name;
    int age;
    int score;

    // 메서드 — 행동 (static 이 없어요: 각 객체가 자기 필드를 써요)
    void introduce() {
        System.out.println("저는 " + name + ", " + age + "살입니다.");
    }

    boolean isPassed() {
        return score >= 60;
    }
}

class Account {
    String owner;
    int balance;

    void deposit(int amount) {
        balance += amount;
    }

    void withdraw(int amount) {
        if (amount > balance) {
            System.out.println("잔액 부족");
            return;
        }
        balance -= amount;
    }
}
