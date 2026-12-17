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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.gomitolo.be.dto.input.CatReq;
import com.gomitolo.be.dto.input.ValidationGroup;
import com.gomitolo.be.dto.output.CatDTO;
import com.gomitolo.be.dto.output.ResponseDTO;
import com.gomitolo.be.services.interfaces.ICatServices;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RequiredArgsConstructor
@RestController
@RequestMapping("/rest/cat")
public class CatController {

	private final ICatServices catS;
	
	@PostMapping("/create")
	public ResponseEntity<ResponseDTO> create(
			@Validated(ValidationGroup.Create.class)
			@RequestBody CatReq req) throws Exception {

		catS.create(req);
		return ResponseEntity.ok(ResponseDTO.builder()
				.msg("create successful")
				.build());
	}

	@PatchMapping("/update")
	public ResponseEntity<ResponseDTO> update(
			@Validated(ValidationGroup.Update.class)
			@RequestBody CatReq req) throws Exception {

		catS.update(req);
		return ResponseEntity.ok(ResponseDTO.builder()
				.msg("update successful")
				.build());
	}

	@DeleteMapping("/delete/{id}")
	public ResponseEntity<ResponseDTO> delete(@PathVariable Integer id) throws Exception {

		catS.delete(id);
		return ResponseEntity.ok(ResponseDTO.builder()
				.msg("delete successful")
				.build());
	}

	@GetMapping("/available")
	public ResponseEntity<Object> available() throws Exception {
		return ResponseEntity.ok(catS.available());
	}
	
	@GetMapping("/adopted")
	public ResponseEntity<Object> adopted() throws Exception {
		return ResponseEntity.ok(catS.adopted());
	}

	@GetMapping("/list")
	public ResponseEntity<List<CatDTO>> list(
			@RequestParam(required=false) String name,
			@RequestParam(required=false) Boolean gender,
			@RequestParam(required=false) Boolean sterilized,
			@RequestParam(required=false) Boolean adopted) throws Exception {

	    // Search for cats matching the provided text
	    List<CatDTO> cats = catS.list(name, gender, sterilized, adopted);

	    // Return HTTP 200 with the matching users
	    return ResponseEntity.ok(cats);
	}
	
}
