package com.example.demo.security;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface MemoRepository extends JpaRepository<Memo, Long> {

	@Query("SELECT m FROM Memo m WHERE m.owner.email = :email ORDER BY m.id")
	List<Memo> findByOwnerEmail(@Param("email") String email);
}
