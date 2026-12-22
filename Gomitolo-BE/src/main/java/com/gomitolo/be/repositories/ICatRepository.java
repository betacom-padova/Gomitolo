package com.gomitolo.be.repositories;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.gomitolo.be.models.Cat;

public interface ICatRepository extends JpaRepository<Cat, Integer>{
	
	List<Cat> findByAdoptedTrue();
	List<Cat> findByAdoptedFalse();
	@Query(name="cat.filter")
	List<Cat> list(
			@Param("name") String name, 
			@Param("gender") Boolean gender, 
			@Param("sterilized") Boolean sterilized, 
			@Param("adopted") Boolean adopted);
}
