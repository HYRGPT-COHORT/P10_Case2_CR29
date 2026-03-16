package com.deloitte.its.respository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.deloitte.its.entity.User;

public interface UserRepository extends JpaRepository<User, Integer> {
	Optional<User> findByEmailIgnoreCase(String email);

	boolean existsByEmailIgnoreCase(String email);

	Optional<User> findByNameIgnoreCase(String name);

	boolean existsByNameIgnoreCase(String name);

	boolean existsById(Integer userId);
}