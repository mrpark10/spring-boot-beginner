package com.example.demo.security;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import lombok.RequiredArgsConstructor;

/*
 * ===== 시큐리티 8장: "내 것만" 규칙 =====
 *
 * 로그인만 확인하면 끝일까요? ❌
 *   철수가 DELETE /security/memos/5 를 보냈는데, 5번은 영희 메모라면?
 *   → 로그인은 했으니 401 은 아니고, "남의 것" 이니까 403 이어야 해요.
 * 이걸 빼먹는 실수가 실제 보안 사고 1위권이에요 (IDOR: 남의 번호를 넣어 보기).
 *
 * 그래서 "누가 요청했나(email)" 를 Controller 에서 받아 Service 까지 넘겨서 검사해요.
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class MemoService {

	public record MemoResponse(Long id, String content, String ownerEmail) {
		static MemoResponse from(Memo memo) {
			return new MemoResponse(memo.getId(), memo.getContent(), memo.getOwner().getEmail());
		}
	}

	private final MemoRepository memoRepository;
	private final UserAccountRepository userAccountRepository;

	public List<MemoResponse> findMine(String email) {
		return memoRepository.findByOwnerEmail(email).stream().map(MemoResponse::from).toList();
	}

	@Transactional
	public MemoResponse create(String email, String content) {
		UserAccount owner = userAccountRepository.findByEmail(email)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "계정이 없어요"));
		return MemoResponse.from(memoRepository.save(new Memo(owner, content)));
	}

	@Transactional
	public void delete(String email, boolean isAdmin, Long memoId) {
		Memo memo = memoRepository.findById(memoId)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, memoId + "번 메모가 없어요"));
		if (!memo.isOwnedBy(email) && !isAdmin) {
			throw new AccessDeniedException("남의 메모는 지울 수 없어요");  // → 403
		}
		memoRepository.delete(memo);
	}
}
