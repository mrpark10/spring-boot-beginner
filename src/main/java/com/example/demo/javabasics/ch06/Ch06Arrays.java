package com.example.demo.javabasics.ch06;

import java.util.Arrays;

/**
 * 06장. 배열
 */
public class Ch06Arrays {

    public static void main(String[] args) {

        // 1. 만들기 — 크기만 정하면 기본값(0)으로 채워져요
        int[] empty = new int[5];
        empty[0] = 90;
        System.out.println("크기만 정한 배열: " + Arrays.toString(empty));

        // 2. 값을 바로 넣어 만들기
        int[] scores = {90, 85, 77, 100, 64};
        String[] names = {"철수", "영희", "민수"};
        System.out.println("첫 번째: " + scores[0] + ", 마지막: " + scores[scores.length - 1]);
        System.out.println("길이: " + scores.length + ", 이름들: " + Arrays.toString(names));

        // 3. 일반 for — 인덱스가 필요할 때
        for (int i = 0; i < scores.length; i++) {
            System.out.println(i + "번: " + scores[i]);
        }

        // 4. 자주 쓰는 패턴 — 합계 / 평균 / 최댓값 / 찾기 / 개수
        int sum = 0;
        int max = scores[0];
        int count = 0;
        for (int s : scores) {
            sum += s;
            if (s > max) {
                max = s;
            }
            if (s >= 80) {
                count++;
            }
        }
        double avg = (double) sum / scores.length;
        System.out.println("합: " + sum + ", 평균: " + avg + ", 최고: " + max + ", 80점 이상: " + count + "명");

        int target = 77;
        int foundIndex = -1;
        for (int i = 0; i < scores.length; i++) {
            if (scores[i] == target) {
                foundIndex = i;
                break;
            }
        }
        System.out.println(target + " 의 위치: " + foundIndex);

        // 5. Arrays 도구
        int[] arr = {5, 2, 9, 1, 7};
        System.out.println("그냥 출력하면 주소가 나와요: " + arr);
        Arrays.sort(arr);
        System.out.println("정렬 후: " + Arrays.toString(arr));

        // 6. 배열은 참조! b = a 는 복사가 아니에요
        int[] a = {1, 2, 3};
        int[] b = a;           // 같은 배열을 가리킴
        int[] c = a.clone();   // 진짜 복사
        b[1] = 20;
        c[2] = 30;
        System.out.println("a = " + Arrays.toString(a) + " (b 를 바꿨더니 a 도 바뀜)");
        System.out.println("c = " + Arrays.toString(c) + " (clone 은 따로)");
        System.out.println("a == c ? " + (a == c) + ", 내용 같음? " + Arrays.equals(a, c));

        // 7. 2차원 배열 — 학생별 평균
        int[][] table = {
                {90, 80, 70},
                {100, 90, 95},
                {60, 75, 80},
        };
        for (int i = 0; i < table.length; i++) {
            int rowSum = 0;
            for (int s : table[i]) {
                rowSum += s;
            }
            System.out.printf("%d번 학생 평균: %.1f%n", i, (double) rowSum / table[i].length);
        }
        System.out.println(Arrays.deepToString(table));

        // 8. 에러를 보고 싶다면 아래 // 를 지워보세요 → ArrayIndexOutOfBoundsException
        // System.out.println(scores[5]);
    }
}
