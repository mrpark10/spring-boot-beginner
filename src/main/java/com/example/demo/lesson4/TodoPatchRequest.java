package com.example.demo.lesson4;

/*
 * PATCH(일부 수정)용 주문서
 *
 * TodoRequest 와 다른 점: boolean → Boolean (대문자)
 *
 *   boolean (소문자, 기본 타입) → null 을 담을 수 없어요.
 *                               그래서 JSON 에 done 을 안 보내면
 *                               스프링 부트 4 는 "값이 없어요" 하고 400 에러를 냅니다.
 *                               → "안 보냈으니 그대로 둬" 를 표현할 방법이 없음!
 *   Boolean (대문자, 객체 타입)  → 안 보내면 null 이 들어가요.
 *                               null 이면 "안 보냈으니 그대로 둬" 라고 판단할 수 있어요.
 *
 * 예) {"done": true}         → title = null, done = true   → done 만 바꿈
 *     {"title": "새 제목"}    → title = "새 제목", done = null → title 만 바꿈
 */
public record TodoPatchRequest(String title, Boolean done) {
}
