package com.example.demo.homework.security;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import lombok.RequiredArgsConstructor;

/*
 * ===== 스프링 시큐리티 과제 =====  (스프링시큐리티/ 각 장 연습문제 + 99-종합실습)
 *
 * 주소는 /security/hw/... 로 시작해요. /security/** 라서 SecurityConfig 규칙이 그대로 적용돼요.
 *   → 로그인 안 하면 자동으로 401 (따로 코드 안 써도 돼요!)
 * 연습 계정: user@example.com / user1234 (USER),  admin@example.com / admin1234 (ADMIN)
 * 필요한 것(AccountService, UserAccountRepository, MemoRepository, PasswordEncoder ...)은
 * 생성자로 받아서 쓰세요. (private final + @RequiredArgsConstructor)
 *
 * ▶ 채점: ./gradlew homework -Phw=security
 *
 * ------------------------------------------------------------------
 * 1번. (2·8장) GET /security/hw/greeting → "안녕하세요, user@example.com님"
 *      로그인한 사람의 이메일을 넣어서. (힌트: 매개변수 Authentication authentication → getName())
 * 2번. (6장) GET /security/hw/admin-only → "관리자 확인" — ADMIN 만, USER 는 403
 *      /security/admin/** 규칙에 안 걸리는 주소라서 @PreAuthorize 로 막아야 해요!
 * 3번. (4장) PATCH /security/hw/password  {"currentPassword": "...", "newPassword": "..."} → 204
 *      - 현재 비밀번호가 틀리면 400  (힌트: passwordEncoder.matches(입력, 저장된암호문))
 *      - 새 비밀번호가 8자 미만이면 400
 *      - 성공하면 새 비밀번호를 "암호화해서" 저장 (UserAccount.changePassword 가 준비돼 있어요)
 *        → 그 뒤로는 새 비밀번호로만 로그인돼야 해요
 * 4번. (8장) PATCH /security/hw/memos/{id}  {"content": "..."} → 200 {"id", "content", ...}
 *      - 내 메모만 고칠 수 있어요. 남의 메모면 403, 없는 메모면 404
 *      (Memo.changeContent, Memo.isOwnedBy 가 준비돼 있어요)
 * 5번. (7장) GET /security/hw/token-info → {"subject": 이메일, "roles": ["USER"]}
 *      JWT 로 로그인했을 때만. Basic(비밀번호)으로 로그인했으면 400
 *      (힌트: authentication instanceof JwtAuthenticationToken jwtAuth → jwtAuth.getToken().getClaimAsStringList("roles"))
 * 6번. (글로 답하기) 다음은 401? 403?
 *      ① 토큰 없이 /security/me ② USER 가 /security/admin/users ③ 만료된 토큰
 *      ④ 남의 메모 삭제 ⑤ 비밀번호 틀림
 *      답: ①      ②      ③      ④      ⑤
 * ------------------------------------------------------------------
 */
@RestController
@RequestMapping("/security/hw")
@RequiredArgsConstructor
public class SecurityHomeworkController {

	// TODO 필요한 것들을 private final 로

	// TODO 1번: greeting

	// TODO 2번: adminOnly  (@PreAuthorize)

	// TODO 3번: changePassword

	// TODO 4번: editMemo

	// TODO 5번: tokenInfo

}
