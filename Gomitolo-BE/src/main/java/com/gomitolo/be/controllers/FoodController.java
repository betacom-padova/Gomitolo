package com.gomitolo.be.controllers;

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

import com.gomitolo.be.dto.input.FoodReq;
import com.gomitolo.be.dto.input.ValidationGroup;
import com.gomitolo.be.dto.output.ResponseDTO;
import com.gomitolo.be.services.interfaces.IFoodServices;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RequiredArgsConstructor
@RestController
@RequestMapping("/rest/food")
public class FoodController {

	private final IFoodServices foodS;

	@PostMapping("/create")
	public ResponseEntity<ResponseDTO> create(
			@Validated(ValidationGroup.Create.class)
			@RequestBody FoodReq req) throws Exception {

		foodS.create(req);
		return ResponseEntity.ok(ResponseDTO.builder()
				.msg("create successful")
				.build());
	}

	@PatchMapping("/update")
	public ResponseEntity<ResponseDTO> update(
			@Validated(ValidationGroup.Update.class)
			@RequestBody FoodReq req) throws Exception {

		foodS.update(req);
		return ResponseEntity.ok(ResponseDTO.builder()
				.msg("update successful")
				.build());
	}

	@DeleteMapping("/delete/{id}")
	public ResponseEntity<ResponseDTO> delete(@PathVariable Integer id) throws Exception {

		foodS.delete(id);
		return ResponseEntity.ok(ResponseDTO.builder()
				.msg("delete successful")
				.build());
	}

	@GetMapping("/list")
	public ResponseEntity<Object> list() throws Exception {
		return ResponseEntity.ok(foodS.list());
	}

	// used to fill the "Marca" filter dropdown in the shop,
	// only returns the brands that actually exist on a saved food item
	@GetMapping("/brands")
	public ResponseEntity<Object> brands() throws Exception {
		return ResponseEntity.ok(foodS.distinctBrands());
	}

}
