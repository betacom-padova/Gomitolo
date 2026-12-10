package com.gomitolo.be.controllers;

import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.gomitolo.be.dto.input.OrderItemReq;
import com.gomitolo.be.dto.input.ValidationGroup;
import com.gomitolo.be.dto.output.ResponseDTO;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RequiredArgsConstructor
@RestController
@RequestMapping("/rest/orders")
public class OrdersController {

	private final IOrdersService ciS;
	
}
