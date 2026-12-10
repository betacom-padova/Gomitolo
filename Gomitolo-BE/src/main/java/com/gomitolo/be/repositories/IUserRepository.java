package com.gomitolo.be.repositories;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.gomitolo.be.models.User;

public interface IUserRepository extends JpaRepository<User, Integer>{
	
	boolean existsByUsername(String username);

    boolean existsByEmail(String email);

    boolean existsByPhoneNumber(String phoneNumber);
    
    Optional<User> findByUsername(String username);

}