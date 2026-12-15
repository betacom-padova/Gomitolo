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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.gomitolo.be.dto.input.CartItemReq;
import com.gomitolo.be.dto.input.ValidationGroup;
import com.gomitolo.be.dto.output.ResponseDTO;
import com.gomitolo.be.services.interfaces.ICartItemServices;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RequiredArgsConstructor
@RestController
@RequestMapping("/rest/cartItem")
public class CartItemController {

	private final ICartItemServices ciS;
	
//	@PostMapping("/create")
//	public ResponseEntity<ResponseDTO> create(
//			@Validated(ValidationGroup.Create.class)
//			@RequestBody CartItemReq req) throws Exception{
//
//		ciS.create(req);
//		return ResponseEntity.ok(ResponseDTO.builder()
//				.msg("create sucessfull")
//				.build()
//				);	
//		}
//	
//	@PatchMapping("/update")
//	public ResponseEntity<ResponseDTO> update(
//			@Validated(ValidationGroup.Update.class)
//			@RequestBody CartItemReq req) throws Exception{
//			
//		ciS.update(req);			
//		return ResponseEntity.ok(ResponseDTO.builder()
//					.msg("update sucessfull")
//					.build()
//					);
//		}
	
//	@DeleteMapping("/delete/{id}")
//	public ResponseEntity<ResponseDTO> delete(@PathVariable Integer id) throws Exception{
//		ciS.delete(id);
//		return ResponseEntity.ok(ResponseDTO.builder()
//				.msg("delete sucessfull")
//				.build()
//				);
//	}
	
	@GetMapping("list")
	public ResponseEntity<Object> list() throws Exception{
		return ResponseEntity.ok(ciS.list());
	}
	
	@GetMapping("listByUser")
	public ResponseEntity<Object> listByCar(@RequestParam Integer userID) 
				throws Exception {
		return ResponseEntity.ok(ciS.listByCart(userID));
	}

}
