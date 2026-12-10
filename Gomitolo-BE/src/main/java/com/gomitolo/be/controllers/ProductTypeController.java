package com.gomitolo.be.controllers;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.gomitolo.be.dto.input.ProductTypeReq;
import com.gomitolo.be.dto.input.ValidationGroup;
import com.gomitolo.be.dto.output.ProductTypeDTO;
import com.gomitolo.be.dto.output.ResponseDTO;
import com.gomitolo.be.exceptions.GomitoloException;
import com.gomitolo.be.services.interfaces.IProductTypeServices;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;


@Slf4j
@RequiredArgsConstructor
@RestController
@RequestMapping("/rest/productType")
public class ProductTypeController {

	
	private final IProductTypeServices prodTypeS;

	/**
	 * Crea una nuova tipologia di prodotto applicando le regole di validazione {@link ValidationGroup.Create}.
	 */
	@PostMapping("/create")
	public ResponseEntity<ResponseDTO> create(
			@Validated(ValidationGroup.Create.class)
			@RequestBody ProductTypeReq req) throws GomitoloException {
		log.info("Dati ricevuti dal client: {}", req);
		prodTypeS.create(req);
		return ResponseEntity.ok(ResponseDTO.builder()
				.msg("create successful")
				.build());
	}

	/**
	 * Aggiorna una tipologia di prodotto esistente tramite {@code req.getId()} applicando {@link ValidationGroup.Update}.
	 */
	@PatchMapping("/update")
	public ResponseEntity<ResponseDTO> update(
			@Validated(ValidationGroup.Update.class)
			@RequestBody ProductTypeReq req) throws GomitoloException {
		log.info("Aggiornamento tipologia prodotto - dati ricevuti: {}", req);
		// Passa al service l'ID della tipologia contenuto nel body della richiesta
		prodTypeS.update(req.getId(), req);
		return ResponseEntity.ok(ResponseDTO.builder()
				.msg("update successful")
				.build());
	}

	/**
	 * Elimina una tipologia di prodotto tramite ID se non è associata a prodotti esistenti.
	 */
	@DeleteMapping("/delete/{id}")
	public ResponseEntity<ResponseDTO> delete(
			@PathVariable Integer id) throws GomitoloException {
		log.info("Eliminazione tipologia prodotto id: {}", id);
		prodTypeS.delete(id);
		return ResponseEntity.ok(ResponseDTO.builder()
				.msg("delete successful")
				.build());
	}

	/**
	 * Recupera una singola tipologia di prodotto tramite il suo identificativo.
	 */
	@GetMapping("/getById/{id}")
	public ResponseEntity<ProductTypeDTO> getById(
			@PathVariable Integer id) throws GomitoloException {
		log.info("Ricerca tipologia prodotto id: {}", id);
		return ResponseEntity.ok(prodTypeS.getById(id));
	}

	/**
	 * Restituisce la lista completa delle tipologie di prodotto disponibili.
	 */
	@GetMapping("/list")
	public ResponseEntity<List<ProductTypeDTO>> list() throws GomitoloException {
		log.info("Lista tipologie prodotto");
		return ResponseEntity.ok(prodTypeS.list());
	}
}