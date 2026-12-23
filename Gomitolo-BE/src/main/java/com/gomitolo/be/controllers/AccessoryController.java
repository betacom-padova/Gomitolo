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

import com.gomitolo.be.dto.input.AccessoryReq;
import com.gomitolo.be.dto.input.ValidationGroup;
import com.gomitolo.be.dto.output.ResponseDTO;
import com.gomitolo.be.services.interfaces.IAccessoryServices;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RequiredArgsConstructor
@RestController
@RequestMapping("/rest/accessory")
public class AccessoryController {

	private final IAccessoryServices accessoryS;

	@PostMapping("/create")
	public ResponseEntity<ResponseDTO> create(
			@Validated(ValidationGroup.Create.class)
			@RequestBody AccessoryReq req) throws Exception {

		accessoryS.create(req);
		return ResponseEntity.ok(ResponseDTO.builder()
				.msg("create successful")
				.build());
	}

	@PatchMapping("/update")
	public ResponseEntity<ResponseDTO> update(
			@Validated(ValidationGroup.Update.class)
			@RequestBody AccessoryReq req) throws Exception {

		accessoryS.update(req);
		return ResponseEntity.ok(ResponseDTO.builder()
				.msg("update successful")
				.build());
	}

	@DeleteMapping("/delete/{id}")
	public ResponseEntity<ResponseDTO> delete(@PathVariable Integer id) throws Exception {

		accessoryS.delete(id);
		return ResponseEntity.ok(ResponseDTO.builder()
				.msg("delete successful")
				.build());
	}

	@GetMapping("/list")
	public ResponseEntity<Object> list() throws Exception {
		return ResponseEntity.ok(accessoryS.list());
	}

	// used to fill the "Materiale" filter dropdown in the shop,
	// only returns the materials that actually exist on a saved accessory
	@GetMapping("/materials")
	public ResponseEntity<Object> materials() throws Exception {
		return ResponseEntity.ok(accessoryS.distinctMaterials());
	}

	// same idea but for "Colore"
	@GetMapping("/colors")
	public ResponseEntity<Object> colors() throws Exception {
		return ResponseEntity.ok(accessoryS.distinctColors());
	}

}
