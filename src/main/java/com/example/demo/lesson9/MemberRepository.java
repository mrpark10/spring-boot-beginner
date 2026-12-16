package com.example.demo.lesson9;

import org.springframework.data.jpa.repository.JpaRepository;

public interface MemberRepository extends JpaRepository<Member, Long> {

	// SELECT COUNT(*) > 0 FROM members WHERE email = ?
	boolean existsByEmail(String email);
}
