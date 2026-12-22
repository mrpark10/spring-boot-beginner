package com.example.demo.redis;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Duration;
import java.util.Base64;
import java.util.HexFormat;
import java.util.Set;

import org.springframework.context.annotation.Profile;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import lombok.RequiredArgsConstructor;

/*
 * ===== Redis 8장: 리프레시 토큰 저장소 (시큐리티 12장을 직접 만들기) =====
 *
 *   refresh:{토큰의 해시}   → 이메일     (TTL 14일 — 지나면 Redis 가 알아서 지워요)
 *   user-refresh:{이메일}   → {해시들}   (Set — "이 사람의 모든 기기에서 로그아웃" 용)
 *   used-refresh:{해시}     → 이메일     (이미 한 번 쓴 토큰 — 재사용 감지용, TTL 14일)
 *
 * ⭐ 회전(rotation): 쓸 때마다 새 토큰을 주고 옛 토큰은 지워요.
 *    옛 토큰이 다시 들어오면 = 누가 훔쳐서 쓰는 중! → 그 사람의 토큰을 전부 폐기
 * ⭐ 토큰 원문은 저장하지 않고 SHA-256 해시만 (Redis 가 털려도 토큰을 못 씀 — 비밀번호처럼)
 */
@Service
@Profile("redis")
@RequiredArgsConstructor
public class RefreshTokenService {

	static final Duration TTL = Duration.ofDays(14);
	private static final SecureRandom RANDOM = new SecureRandom();

	private final StringRedisTemplate redis;

	public record Tokens(String refreshToken, long expiresInSeconds) {
	}

	public Tokens issue(String email) {
		byte[] bytes = new byte[32];
		RANDOM.nextBytes(bytes);
		String token = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
		String hash = hash(token);
		redis.opsForValue().set("refresh:" + hash, email, TTL);
		redis.opsForSet().add("user-refresh:" + email, hash);
		redis.expire("user-refresh:" + email, TTL);
		return new Tokens(token, TTL.toSeconds());
	}

	public Tokens rotate(String token) {
		String hash = hash(token);
		String email = redis.opsForValue().getAndDelete("refresh:" + hash);   // 꺼내면서 지우기 (한 번만 쓰게)
		if (email == null) {
			String thief = redis.opsForValue().get("used-refresh:" + hash);
			if (thief != null) {
				revokeAll(thief);                                                 // 재사용 감지 → 전부 폐기
				throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "이미 쓴 토큰이에요. 보안을 위해 모든 기기에서 로그아웃했어요");
			}
			throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "없거나 만료된 토큰이에요");
		}
		redis.opsForSet().remove("user-refresh:" + email, hash);
		redis.opsForValue().set("used-refresh:" + hash, email, TTL);
		return issue(email);
	}

	public void revokeAll(String email) {
		Set<String> hashes = redis.opsForSet().members("user-refresh:" + email);
		if (hashes != null) {
			hashes.forEach(h -> redis.delete("refresh:" + h));
		}
		redis.delete("user-refresh:" + email);
	}

	public long activeCount(String email) {
		Long size = redis.opsForSet().size("user-refresh:" + email);
		return size == null ? 0 : size;
	}

	static String hash(String token) {
		try {
			byte[] digest = MessageDigest.getInstance("SHA-256").digest(token.getBytes(StandardCharsets.UTF_8));
			return HexFormat.of().formatHex(digest);
		} catch (NoSuchAlgorithmException e) {
			throw new IllegalStateException(e);
		}
	}
}
