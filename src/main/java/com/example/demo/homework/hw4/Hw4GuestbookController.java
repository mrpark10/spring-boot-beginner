package com.example.demo.homework.hw4;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/*
 * ===== 4강 과제 — 방명록 CRUD =====  (강의/04-CRUD.md 연습 문제)
 *
 * Lesson4Controller(Todo) 를 보면서 방명록을 만들어 보세요.
 * 이 폴더(hw4)에 Guestbook, GuestbookRequest 파일도 직접 만들어요.
 *   - Guestbook        : id, name, message
 *   - GuestbookRequest : name, message  (record)
 *
 * ▶ 채점: ./gradlew homework -Phw=4
 *
 * ------------------------------------------------------------------
 * 1번. 방명록 CRUD
 *      POST   /hw4/guestbook       {"name": "철수", "message": "안녕"} → 201(또는 200) + 만들어진 글(id 포함)
 *      GET    /hw4/guestbook       → 전체 목록
 *      GET    /hw4/guestbook/{id}  → 글 하나, 없으면 404
 *      PUT    /hw4/guestbook/{id}  → 이름·내용 바꾸기, 없으면 404
 *      DELETE /hw4/guestbook/{id}  → 204(또는 200), 없으면 404
 *
 * 2번·3번은 예제 Lesson4Controller 를 직접 고치는 문제예요. (lesson4 폴더)
 * 2번. GET /lesson4/todos?done=true → 완료된 것만. done 을 안 보내면 전부
 *      (힌트: @RequestParam(required = false) Boolean done)
 * 3번. DELETE /lesson4/todos (id 없음) → 완료된 할 일만 한꺼번에 지우고 {"deleted": 지운개수}
 * 4번. (글로 답하기) todos 에 1번만 있을 때 상태코드는?
 *      ① GET /lesson4/todos/1 ② GET /lesson4/todos/9 ③ DELETE /lesson4/todos/1
 *      ④ 다시 DELETE /lesson4/todos/1 ⑤ POST /lesson4/todos 를 Content-Type 없이
 *      답: ①      ②      ③      ④      ⑤
 * ------------------------------------------------------------------
 */
@RestController
@RequestMapping("/hw4/guestbook")
public class Hw4GuestbookController {

	// TODO 1번: 저장할 곳(List)과 다음 id 번호

	// TODO 1번: create / findAll / findOne / update / delete

}
