package com.Application.DocumentReader.Repo;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.Application.DocumentReader.Model.User;

public interface UserRepository extends JpaRepository<User, Long> {
	Optional<User> findByUsername(String username);

	boolean existsByUsername(String username);

	boolean existsByEmail(String email);
}
