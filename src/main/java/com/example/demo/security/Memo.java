package com.example.demo.security;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

/* ===== 시큐리티 8장: 메모 — 주인(user)이 있는 데이터 ===== */
@Entity
@Table(name = "memos")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Memo {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "user_id")
	private UserAccount owner;

	@Column(nullable = false, length = 500)
	private String content;

	@Column(nullable = false, updatable = false)
	private LocalDateTime createdAt;

	public Memo(UserAccount owner, String content) {
		this.owner = owner;
		this.content = content;
		this.createdAt = LocalDateTime.now();
	}

	/* 과제용: 내용 고치기 */
	public void changeContent(String content) {
		this.content = content;
	}

	public boolean isOwnedBy(String email) {
		return owner.getEmail().equals(email);
	}
}
