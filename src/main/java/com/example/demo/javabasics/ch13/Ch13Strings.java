package com.example.demo.javabasics.ch13;

import java.util.Arrays;
import java.util.Objects;

/**
 * 13장. String 과 래퍼 클래스
 */
public class Ch13Strings {

    public static void main(String[] args) {

        // 1. 자주 쓰는 String 메서드
        String email = "chulsu@gmail.com";
        System.out.println("길이: " + email.length());
        System.out.println("@ 포함? " + email.contains("@"));
        System.out.println("@ 위치: " + email.indexOf("@"));
        String id = email.substring(0, email.indexOf("@"));
        String domain = email.substring(email.indexOf("@") + 1);
        System.out.println("아이디: " + id + ", 도메인: " + domain);

        System.out.println("공백뿐? " + "   ".isBlank());
        System.out.println("대문자: " + "Hello".toUpperCase());
        System.out.println("공백 제거: [" + "  hi  ".strip() + "]");
        System.out.println("하이픈 제거: " + "010-1234-5678".replace("-", ""));

        String[] fruits = "사과,바나나,포도".split(",");
        System.out.println("split: " + Arrays.toString(fruits));
        System.out.println("join: " + String.join(" / ", fruits));
        System.out.println("formatted: " + "%s님 %d점".formatted("철수", 90));

        // 2. == vs equals
        String a = "hello";
        String b = "hello";
        String c = new String("hello");
        System.out.println("a == b ? " + (a == b) + " (문자열 상수 풀 재사용)");
        System.out.println("a == c ? " + (a == c) + " (서로 다른 객체)");
        System.out.println("a.equals(c) ? " + a.equals(c) + " (내용 비교) ✅");

        // 3. null 안전한 비교
        String input = null;
        System.out.println("\"yes\".equals(null) = " + "yes".equals(input));
        System.out.println("Objects.equals(null, \"yes\") = " + Objects.equals(input, "yes"));

        // 4. String 은 불변
        String s = "hello";
        s.toUpperCase();                   // 결과를 안 받으면 아무 일도 없어요
        System.out.println("안 받으면: " + s);
        s = s.toUpperCase();
        System.out.println("다시 받으면: " + s);

        // 5. StringBuilder
        StringBuilder sb = new StringBuilder();
        for (int i = 1; i <= 5; i++) {
            sb.append(i).append(" ");
        }
        System.out.println("StringBuilder: " + sb.toString().strip());
        System.out.println("뒤집기: " + new StringBuilder("hello").reverse());

        // 6. 회문, 비밀번호 검사
        System.out.println("level 회문? " + isPalindrome("level"));
        System.out.println("토마토 회문? " + isPalindrome("토마토"));
        System.out.println("Abcdefg1 유효? " + isValidPassword("Abcdefg1"));
        System.out.println("abcdefg1 유효? " + isValidPassword("abcdefg1"));

        // 7. 래퍼 클래스 & 오토박싱
        Integer boxed = 10;        // 오토박싱
        int unboxed = boxed;       // 언박싱
        Long nullableId = null;    // 래퍼는 null 가능
        System.out.println("boxed=" + boxed + ", unboxed=" + unboxed + ", nullableId=" + nullableId);

        // 8. ⚠️ 래퍼를 == 로 비교하면 -128~127 밖에서 false
        Integer x1 = 127, x2 = 127;
        Integer y1 = 128, y2 = 128;
        System.out.println("127 == 127 ? " + (x1 == x2));
        System.out.println("128 == 128 ? " + (y1 == y2) + " 😱");
        System.out.println("128 equals 128 ? " + y1.equals(y2) + " ✅");

        Long bookId = 1000L;
        Long requestId = 1000L;
        System.out.println("Long id == : " + (bookId == requestId) + ", equals: " + bookId.equals(requestId));

        // 9. 래퍼 클래스 도구
        System.out.println(Integer.parseInt("123") + 1);
        System.out.println("int 최댓값: " + Integer.MAX_VALUE);

        // 10. null 을 언박싱하면 NPE — 아래 // 를 지우면 볼 수 있어요
        // int boom = nullableId.intValue();
    }

    static boolean isPalindrome(String s) {
        String reversed = new StringBuilder(s).reverse().toString();
        return s.equals(reversed);
    }

    static boolean isValidPassword(String pw) {
        if (pw == null || pw.length() < 8) {
            return false;
        }
        boolean hasDigit = false;
        boolean hasUpper = false;
        for (char ch : pw.toCharArray()) {
            if (Character.isDigit(ch)) {
                hasDigit = true;
            }
            if (Character.isUpperCase(ch)) {
                hasUpper = true;
            }
        }
        return hasDigit && hasUpper;
    }
}
