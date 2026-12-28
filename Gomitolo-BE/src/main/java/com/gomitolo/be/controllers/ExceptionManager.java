package com.gomitolo.be.controllers;

import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpStatus;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.dao.ConcurrencyFailureException;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;

import com.gomitolo.be.dto.output.ResponseDTO;
import com.gomitolo.be.services.interfaces.IMessageServices;

import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@RestControllerAdvice
public class ExceptionManager {
	
	private final IMessageServices msgS;
	
	@ExceptionHandler(Exception.class)
	public ResponseEntity<ResponseDTO> handlerException(Exception e){
		return ResponseEntity.badRequest()
				.body(ResponseDTO.builder()
						.msg(msgS.get(e.getMessage()))
						.build()
						);
	}

	@ExceptionHandler(MethodArgumentNotValidException.class)
	public ResponseEntity<ResponseDTO>handlerValidationExeption(MethodArgumentNotValidException e){
		  String msg = e.getBindingResult()
	                .getFieldErrors()
	                .stream()
	                .findFirst()
	                .map(FieldError::getDefaultMessage)
	                .orElse("Errore di validazione");
		  
		  return ResponseEntity.badRequest()
				  .body(ResponseDTO.builder()
						  .msg(msgS.get(msg))
						  .build()
						  );

	}
	
	// ==============================
	// HANDLE ACCESS DENIED EXCEPTIONS
	// ==============================

	@ExceptionHandler(AccessDeniedException.class)
	public ResponseEntity<ResponseDTO> handleAccessDeniedException(
	        AccessDeniedException e) {

	    return ResponseEntity
	            .status(HttpStatus.FORBIDDEN)
	            .body(ResponseDTO.builder()
	                .msg("Non disponi dei permessi necessari per accedere a questa risorsa.")
	                .build());
	}
	
	// ==============================
	// HANDLE AUTHENTICATION EXCEPTIONS
	// ==============================

	@ExceptionHandler(AuthenticationException.class)
	public ResponseEntity<ResponseDTO> handleAuthenticationException(
	        AuthenticationException e) {

	    return ResponseEntity
	            .status(HttpStatus.UNAUTHORIZED)
	            .header("WWW-Authenticate", "Bearer")
	            .body(ResponseDTO.builder()
	                .msg("Autenticazione richiesta o token non valido.")
	                .build());
	}
	
	// ==============================
	// CONCURRENT OPERATION HANDLER
	// ==============================

	@ExceptionHandler(ConcurrencyFailureException.class)
	public ResponseEntity<ResponseDTO> handleConcurrencyFailure(
	        ConcurrencyFailureException e) {

	    return ResponseEntity
	            .status(HttpStatus.CONFLICT)
	            .body(
	                ResponseDTO.builder()
	                    .msg(msgS.get("concurrent-operation"))
	                    .build()
	            );
	}
	
}
