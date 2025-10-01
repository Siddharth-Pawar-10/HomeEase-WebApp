package com.homeease.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.homeease.entity.User;

public interface UserRepository extends JpaRepository<User, Integer> {
	public Optional<User> findByEmail(String email);
	public Optional<User> findByEmailAndPassword(String email, String password);
}
