package com.gomitolo.be.repositories;

import org.springframework.data.jpa.repository.JpaRepository;

import com.gomitolo.be.models.User;

public interface IUserRepository extends JpaRepository<User, Integer>{

}
