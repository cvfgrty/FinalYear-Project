package com.example.demo;

import org.springframework.data.jpa.repository.JpaRepository;

public interface RegisterRepo extends JpaRepository<RegisterEntity, Long> {
	RegisterEntity findByEmailAndPassword(String email, String password);
	 RegisterEntity findByEmail(String email);
}
