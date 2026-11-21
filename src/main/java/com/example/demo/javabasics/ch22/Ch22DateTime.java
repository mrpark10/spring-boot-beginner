package com.example.demo.javabasics.ch22;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.Period;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoUnit;

/**
 * 22장. 날짜와 시간
 */
public class Ch22DateTime {

    public static void main(String[] args) {

        // 1. 만들기
        LocalDate today = LocalDate.now();
        LocalDate birthday = LocalDate.of(2008, 3, 15);
        LocalDate christmas = LocalDate.parse("2026-12-25");
        LocalTime open = LocalTime.of(9, 30);
        LocalDateTime now = LocalDateTime.now();
        System.out.println("오늘: " + today + ", 지금: " + now);
        System.out.println("생일: " + birthday + ", 크리스마스: " + christmas + ", 오픈: " + open);

        // 2. 꺼내기 (고정 날짜로 확인)
        LocalDate d = LocalDate.of(2026, 11, 21);
        System.out.println(d.getYear() + "년 " + d.getMonthValue() + "월 " + d.getDayOfMonth() + "일 "
                + d.getDayOfWeek() + ", 이번 달 날 수: " + d.lengthOfMonth());

        // 3. 계산 — 불변이라 결과를 다시 받아야 해요
        LocalDate start = LocalDate.of(2026, 1, 1);
        start.plusDays(7);                         // 결과를 버림 → 그대로
        System.out.println("안 받으면: " + start);
        start = start.plusDays(7);
        System.out.println("받으면: " + start);
        System.out.println("1월 31일 + 1개월 = " + LocalDate.of(2026, 1, 31).plusMonths(1));
        LocalDateTime late = LocalDateTime.of(2026, 11, 21, 23, 0);
        System.out.println("23시 + 2시간 = " + late.plusHours(2));

        // 4. 비교
        LocalDate deadline = LocalDate.of(2026, 12, 31);
        System.out.println(d + " 이 마감 전? " + d.isBefore(deadline));

        // 5. 기간
        Period age = Period.between(birthday, d);
        System.out.println("2026-11-21 기준 만 나이: " + age.getYears() + "세 " + age.getMonths() + "개월");
        System.out.println("마감까지 D-" + ChronoUnit.DAYS.between(d, deadline));
        LocalDateTime workStart = LocalDateTime.of(2026, 11, 21, 9, 0);
        LocalDateTime workEnd = LocalDateTime.of(2026, 11, 21, 18, 30);
        Duration work = Duration.between(workStart, workEnd);
        System.out.println("근무 시간: " + work.toHours() + "시간 (" + work.toMinutes() + "분)");

        // 6. 형식 바꾸기
        DateTimeFormatter korean = DateTimeFormatter.ofPattern("yyyy년 MM월 dd일 HH:mm");
        LocalDateTime ordered = LocalDateTime.of(2026, 11, 21, 23, 40);
        System.out.println("주문 시각: " + ordered.format(korean));
        System.out.println("결제 마감: " + ordered.plusMinutes(30).format(DateTimeFormatter.ofPattern("MM/dd HH:mm")));
        System.out.println("문자열 → 날짜: " + LocalDateTime.parse("2026년 11월 21일 14:05", korean));

        // 7. MM(월) vs mm(분) 실수
        System.out.println("올바른 yyyy-MM-dd: " + ordered.format(DateTimeFormatter.ofPattern("yyyy-MM-dd")));
        System.out.println("잘못된 yyyy-mm-dd: " + ordered.format(DateTimeFormatter.ofPattern("yyyy-mm-dd")) + " 😱 (월 자리에 분)");

        // 8. 잘못된 형식
        try {
            LocalDate.parse("2026/11/21");
        } catch (DateTimeParseException e) {
            System.out.println("형식 오류: " + e.getParsedString());
        }

        // 9. 시간대
        System.out.println("서울 지금: " + LocalDateTime.now(ZoneId.of("Asia/Seoul")));
        System.out.println("UTC 지금:  " + LocalDateTime.now(ZoneId.of("UTC")));
    }
}
