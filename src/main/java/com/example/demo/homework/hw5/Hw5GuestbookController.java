package com.example.demo.homework.hw5;

/*
 * ===== 5강 과제 — 역할 나누기 =====  (강의/05-역할나누기.md 연습 문제)
 *
 * 4강 방명록을 3개 파일로 나눠요. 이 폴더의 세 파일을 채우세요.
 *   Hw5GuestbookController  — 창구: 주소, 상태코드      (@RestController)
 *   Hw5GuestbookService     — 판단: 규칙, 없으면 404     (@Service)
 *   Hw5GuestbookRepository  — 저장: List 에 넣고 빼기    (@Repository)
 * 스티커(@RestController, @Service, @Repository)도 직접 붙여야 해요!
 * Guestbook, GuestbookRequest 는 이 폴더에 새로 만들어요. (4강 것을 복사해도 OK)
 *
 * ▶ 채점: ./gradlew homework -Phw=5
 *
 * ------------------------------------------------------------------
 * 3번. 방명록 CRUD — 주소는 /hw5/guestbook (4강과 같은 규칙)
 *      + 규칙 하나 추가: name 이나 message 가 비어 있으면 400  (Service 에서 검사!)
 *
 * 1번·2번은 예제 lesson5 폴더(BookController / BookService / BookRepository)를 고치는 문제예요.
 * 1번. 책을 만들 때 저자(author)도 비어 있으면 400
 * 2번. 책 전체 수정 PUT /lesson5/books/{id}  {"title": ..., "author": ...} → 200, 없으면 404
 *      (제목이 비어 있으면 400. PATCH 코드를 참고해서 세 파일 모두에 추가)
 * 4번. (글로 답하기) 어느 계층? Controller / Service / Repository
 *      ① @GetMapping("/books/{id}") ② "한 사람은 3권까지만 빌릴 수 있다" ③ books.add(book)
 *      ④ HttpStatus.CREATED ⑤ "제목은 200자 이하"
 *      답: ①      ②      ③      ④      ⑤
 * ------------------------------------------------------------------
 */
// TODO 스티커 붙이기
public class Hw5GuestbookController {

	// TODO Service 를 생성자로 받기 (private final + @RequiredArgsConstructor)

	// TODO create / findAll / findOne / update / delete

}
