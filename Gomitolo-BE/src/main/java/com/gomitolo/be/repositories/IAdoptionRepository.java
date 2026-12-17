package com.gomitolo.be.repositories;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.gomitolo.be.models.Adoption;

public interface IAdoptionRepository extends JpaRepository<Adoption, Integer>{

	@Query(name="adoption.filter")
	List<Adoption> list(
		@Param("idCat") Integer idCat, 
		@Param("idUser") Integer idUser, 
		@Param("status") String status);
}
