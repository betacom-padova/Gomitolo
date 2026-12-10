package com.gomitolo.be.controllers;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.gomitolo.be.dto.input.ProductReq;
import com.gomitolo.be.dto.input.ValidationGroup;
import com.gomitolo.be.dto.output.ProductDTO;
import com.gomitolo.be.dto.output.ResponseDTO;
import com.gomitolo.be.exceptions.GomitoloException;
import com.gomitolo.be.services.interfaces.IProductServices;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;


@Slf4j
@RequiredArgsConstructor
@RestController
@RequestMapping("/rest/product")
public class ProductController {

	
	private final IProductServices prodS;

	/**
	 * Crea un nuovo prodotto applicando le regole di validazione {@link ValidationGroup.Create}.
	 */
	@PostMapping("/create")
	public ResponseEntity<ResponseDTO> create(
			@Validated(ValidationGroup.Create.class)
			@RequestBody ProductReq req) throws GomitoloException {
		log.info("Dati ricevuti dal client: {}", req);
		prodS.create(req);
		return ResponseEntity.ok(ResponseDTO.builder()
				.msg("create successful")
				.build());
	}

	/**
	 * Aggiorna un prodotto esistente tramite {@code req.getId()} applicando {@link ValidationGroup.Update}.
	 */
	@PatchMapping("/update")
	public ResponseEntity<ResponseDTO> update(
			@Validated(ValidationGroup.Update.class)
			@RequestBody ProductReq req) throws GomitoloException {
		log.info("Aggiornamento prodotto - dati ricevuti: {}", req);
		// Passa al service l'ID del prodotto contenuto nel body della richiesta
		prodS.update(req.getId(), req);
		return ResponseEntity.ok(ResponseDTO.builder()
				.msg("update successful")
				.build());
	}

	/**
	 * Recupera un singolo prodotto tramite il suo identificativo.
	 */
	@GetMapping("/getById/{id}")
	public ResponseEntity<ProductDTO> getById(
			@PathVariable Integer id) throws GomitoloException {
		log.info("Ricerca prodotto id: {}", id);
		return ResponseEntity.ok(prodS.getById(id));
	}

	/**
	 * Restituisce la lista completa dei prodotti disponibili.
	 */
	@GetMapping("/list")
	public ResponseEntity<List<ProductDTO>> list() throws GomitoloException {
		log.info("Lista prodotti");
		return ResponseEntity.ok(prodS.list());
	}

	/**
	 * Filtra i prodotti in base ai parametri opzionali ({@code id}, {@code name}, {@code productTypeId}).
	 */
	@GetMapping("/listBy")
	public ResponseEntity<List<ProductDTO>> listBy(
			@RequestParam(required = false) Integer id,
			@RequestParam(required = false) String name,
			@RequestParam(required = false) Integer productTypeId) throws GomitoloException {
		log.info("Filtro prodotti - id: {}, name: {}, productTypeId: {}", id, name, productTypeId);
		return ResponseEntity.ok(prodS.listBy(id, name, productTypeId));
	}
}