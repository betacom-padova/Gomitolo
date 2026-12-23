package com.gomitolo.be.repositories;

import java.util.Optional;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.gomitolo.be.enums.UserRole;
import com.gomitolo.be.models.User;

public interface IUserRepository extends JpaRepository<User, Integer> {

	boolean existsByUsername(String username);

	boolean existsByEmail(String email);

	boolean existsByPhoneNumber(String phoneNumber);

	Optional<User> findByUsername(String username);

	// Find all users whose username contains the provided text,
	// ignoring uppercase and lowercase differences
	List<User> findByUsernameContainingIgnoreCase(String username);

	long countByRole(UserRole role);
}