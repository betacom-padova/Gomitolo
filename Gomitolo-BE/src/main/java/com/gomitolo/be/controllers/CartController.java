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
import com.gomitolo.be.dto.output.CartDTO;
import com.gomitolo.be.dto.output.ResponseDTO;
import com.gomitolo.be.services.interfaces.ICartServices;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RequiredArgsConstructor
@RestController
@RequestMapping("/rest/cart")
public class CartController {
//remove(CartItemReq req) add(CartItemReq req  / showCart(Integer cartID
	private final ICartServices cS;
	
	@PostMapping("/createItem")
	public ResponseEntity<ResponseDTO> addItem(
			@Validated(ValidationGroup.Create.class)
			@RequestBody CartItemReq req) throws Exception{
			
		cS.createItem(req);			
		return ResponseEntity.ok(ResponseDTO.builder()
					.msg("update sucessfull")
					.build()
					);
		}
	
	@PatchMapping("/updateItem")
	public ResponseEntity<ResponseDTO> updateItem(
			@Validated(ValidationGroup.Update.class)
			@RequestBody CartItemReq req) throws Exception{
			
		cS.updateItem(req);			
		return ResponseEntity.ok(ResponseDTO.builder()
					.msg("update sucessfull")
					.build()
					);
		}
	
	@DeleteMapping("/deleteItem/{id}")
	public ResponseEntity<ResponseDTO> deleteItem(@PathVariable Integer id) throws Exception {

		cS.deleteItem(id);
		return ResponseEntity.ok(ResponseDTO.builder()
				.msg("delete successful")
				.build());
	}
	
	@GetMapping("showCart")
	public ResponseEntity<Object> showCart(@RequestParam Integer cartID) 
				throws Exception {
		return ResponseEntity.ok(cS.showCart(cartID));
	}
	
	@GetMapping("/getCartByUserId/{userID}")
	public ResponseEntity<CartDTO> getByUserId(
	        @PathVariable Integer userID) throws Exception {
	    CartDTO cart = cS.getByUserId(userID);
	    return ResponseEntity.ok(cart);
	}
	
	@GetMapping("/my-cart")
	public ResponseEntity<CartDTO> getMyCart(
	        ) throws Exception {
	    String username = "user7";
	    return ResponseEntity.ok(cS.getMyCart(username));
	}
	
	
}
