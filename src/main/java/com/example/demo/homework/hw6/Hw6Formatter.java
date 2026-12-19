package com.example.demo.homework.hw6;

/*
 * ===== 6강 과제 — DI 와 스프링 컨테이너 =====  (강의/06-DI와스프링컨테이너.md 연습 문제)
 *
 * 이 폴더에는 6강 예제를 줄인 코드가 미리 들어 있어요. (지금도 잘 돌아가요)
 *   Hw6Formatter          — 콘센트(인터페이스)            ← 이 파일
 *   Hw6PoliteFormatter    — "chulsoo님, 안녕하세요"  (지금의 기본 선수 @Primary)
 *   Hw6GreetingService    — Formatter 를 받아 쓰는 쪽  ⚠️ 고치면 안 돼요!
 *   Homework6Controller   — GET /hw6/greet?name=chulsoo
 *
 * ▶ 채점: ./gradlew homework -Phw=6
 *
 * ------------------------------------------------------------------
 * 1번. Hw6ShoutFormatter 를 새로 만들어 기본 선수로 바꾸세요.
 *      이름을 대문자 + "!!!"  → GET /hw6/greet?name=chulsoo → "CHULSOO!!!"
 *      Hw6GreetingService 는 한 글자도 고치지 않고요!
 * 2번. (글로 답하기) 아래 코드의 문제점은? 어떻게 고칠까요?
 *      @RestController
 *      public class CartController {
 *          private final CartService cartService = new CartService();
 *      }
 *      답:
 * 3번. @Configuration + @Bean 으로 java.util.Random 빈을 등록하고 (새 파일 Hw6Config),
 *      Homework6Controller 에 GET /hw6/dice 를 만들어 주입받은 Random 으로 1~6 숫자를 돌려주세요.
 *      (힌트: random.nextInt(6) + 1)
 * 4번. (글로 답하기) 왜 위험할까요?
 *      @Service
 *      public class PointService {
 *          private int lastPoint;
 *          public int add(int point) { lastPoint = point; return lastPoint * 2; }
 *      }
 *      답:
 * ------------------------------------------------------------------
 */
public interface Hw6Formatter {

	String format(String name);
}
