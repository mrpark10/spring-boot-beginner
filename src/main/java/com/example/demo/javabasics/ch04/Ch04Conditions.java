package com.example.demo.javabasics.ch04;

/**
 * 04장. 조건문
 */
public class Ch04Conditions {

    public static void main(String[] args) {

        // 1. if - else
        int age = 17;
        if (age >= 19) {
            System.out.println("성인입니다");
        } else {
            System.out.println("미성년자입니다");
        }

        // 2. if - else if - else : 좁은 조건(높은 점수)부터!
        int score = 85;
        String grade;
        if (score >= 90) {
            grade = "A";
        } else if (score >= 80) {
            grade = "B";
        } else if (score >= 70) {
            grade = "C";
        } else {
            grade = "F";
        }
        System.out.println(score + "점 → " + grade);

        // 3. boolean 은 그대로 조건에 넣어요
        boolean isLoggedIn = false;
        if (!isLoggedIn) {
            System.out.println("로그인이 필요합니다");
        }

        // 4. Guard Clause (안 되는 경우를 먼저 내보내기)
        System.out.println(delete(true, true, false));
        System.out.println(delete(true, true, true));

        // 5. 새로운 switch (화살표) — 값을 돌려줘요
        int day = 6;
        String dayName = switch (day) {
            case 1 -> "월요일";
            case 2 -> "화요일";
            case 3 -> "수요일";
            case 4 -> "목요일";
            case 5 -> "금요일";
            case 6, 7 -> "주말";
            default -> "잘못된 값";
        };
        System.out.println(day + " → " + dayName);

        // 6. 문자열 switch + 여러 줄 블록 + yield
        String membership = "vip";
        int price = switch (membership) {
            case "vip" -> {
                int base = 10000;
                yield base / 2;
            }
            case "student" -> 7000;
            default -> 10000;
        };
        System.out.println(membership + " 요금: " + price);

        // 7. 옛날 switch — break 를 빼먹으면 아래로 흘러내려가요 (폴스루)
        int oldDay = 1;
        switch (oldDay) {
            case 1:
                System.out.println("[옛 switch] 월요일");
                // break; ← 일부러 뺐어요. 실행해보면 화요일도 출력돼요!
            case 2:
                System.out.println("[옛 switch] 화요일");
                break;
            default:
                System.out.println("[옛 switch] 기타");
        }

        // 8. 윤년 판별
        int year = 2024;
        boolean isLeap = (year % 4 == 0 && year % 100 != 0) || year % 400 == 0;
        System.out.println(year + "년은 " + (isLeap ? "윤년" : "평년"));
    }

    // Guard Clause 예시 — 메서드는 07장에서 자세히 배워요
    static String delete(boolean isLoggedIn, boolean isAdmin, boolean hasPermission) {
        if (!isLoggedIn) {
            return "로그인 필요";
        }
        if (!isAdmin) {
            return "관리자만 가능";
        }
        if (!hasPermission) {
            return "권한 없음";
        }
        return "삭제 완료";
    }
}
