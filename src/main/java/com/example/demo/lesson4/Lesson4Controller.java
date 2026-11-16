package com.example.demo.lesson4;

import java.util.ArrayList;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/*
 * ===== 4강: CRUD — 만들기 / 조회 / 수정 / 삭제 =====
 *
 * 거의 모든 서버 기능은 이 4가지 조합입니다.
 *
 *   C reate  → POST    /todos        새로 만들기
 *   R ead    → GET     /todos        전체 조회
 *              GET     /todos/{id}   하나 조회
 *   U pdate  → PUT     /todos/{id}   전체 수정
 *              PATCH   /todos/{id}   일부 수정
 *   D elete  → DELETE  /todos/{id}   삭제
 *
 * 주소(/todos)는 같고, "HTTP 메서드"(GET/POST/PUT/DELETE)로 동작을 구분하는 게 핵심!
 * 이런 설계 방식을 REST API 라고 부릅니다.
 *
 * ⚠️ 이번 강은 DB 없이 List 에 저장합니다.
 *    → 서버를 끄면 데이터가 다 사라져요. (DB 는 나중에 배웁니다)
 *
 * ⚠️ POST/PUT/DELETE 는 브라우저 주소창으로 테스트 못 합니다.
 *    → 프로젝트 루트의 requests.http 파일을 열고 ▶ 버튼으로 보내보세요.
 */
@RestController
@RequestMapping("/lesson4/todos")
public class Lesson4Controller {

	// 데이터를 저장해둘 곳 (임시 DB 역할)
	private final List<Todo> todos = new ArrayList<>();

	// 다음에 만들 Todo 의 id 번호
	private long nextId = 1;

	/*
	 * [C] 만들기 — POST /lesson4/todos
	 *
	 * @RequestBody : 요청 본문(body)에 담긴 JSON 을 객체로 바꿔서 받기
	 */
	@PostMapping
	public Todo create(@RequestBody TodoRequest request) {
		Todo todo = new Todo(nextId, request.title(), request.done());
		nextId++;
		todos.add(todo);
		return todo;  // 만들어진 결과(id 포함)를 돌려줌
	}

	/*
	 * [R] 전체 조회 — GET /lesson4/todos
	 */
	@GetMapping
	public List<Todo> findAll() {
		return todos;
	}

	/*
	 * [R] 하나 조회 — GET /lesson4/todos/1
	 *
	 * 못 찾으면 404 를 돌려줍니다.
	 */
	@GetMapping("/{id}")
	public ResponseEntity<Todo> findOne(@PathVariable Long id) {
		for (Todo todo : todos) {
			if (todo.getId().equals(id)) {
				return ResponseEntity.ok(todo);           // 200 + 데이터
			}
		}
		return ResponseEntity.notFound().build();         // 404
	}

	/*
	 * [U] 수정 — PUT /lesson4/todos/1
	 */
	@PutMapping("/{id}")
	public ResponseEntity<Todo> update(@PathVariable Long id, @RequestBody TodoRequest request) {
		for (Todo todo : todos) {
			if (todo.getId().equals(id)) {
				todo.setTitle(request.title());
				todo.setDone(request.done());
				return ResponseEntity.ok(todo);
			}
		}
		return ResponseEntity.notFound().build();
	}

	/*
	 * [U] 일부 수정 — PATCH /lesson4/todos/1
	 *
	 * PUT 과 차이:
	 *   PUT   → 전체 교체. 안 보낸 값도 덮어써요. (title 을 안 보내면 null 이 됨)
	 *   PATCH → 보낸 값만 바꿔요. 안 보낸 값(null)은 그대로 둬요.
	 *
	 * 예) PATCH /lesson4/todos/1  {"done": true}
	 *     → 제목은 그대로, 완료 여부만 true 로
	 */
	@PatchMapping("/{id}")
	public ResponseEntity<Todo> patch(@PathVariable Long id, @RequestBody TodoPatchRequest request) {
		for (Todo todo : todos) {
			if (todo.getId().equals(id)) {
				if (request.title() != null) {     // 보냈을 때만 바꾸기
					todo.setTitle(request.title());
				}
				if (request.done() != null) {
					todo.setDone(request.done());
				}
				return ResponseEntity.ok(todo);
			}
		}
		return ResponseEntity.notFound().build();
	}

	/*
	 * [D] 삭제 — DELETE /lesson4/todos/1
	 *
	 * 삭제 성공하면 돌려줄 데이터가 없으니 204 No Content.
	 */
	@DeleteMapping("/{id}")
	public ResponseEntity<Void> delete(@PathVariable Long id) {
		boolean removed = todos.removeIf(todo -> todo.getId().equals(id));
		if (removed) {
			return ResponseEntity.noContent().build();    // 204
		}
		return ResponseEntity.notFound().build();         // 404
	}
}
