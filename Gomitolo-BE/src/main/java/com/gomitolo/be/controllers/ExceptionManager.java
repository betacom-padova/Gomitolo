package com.gomitolo.be.controllers;

import org.springframework.dao.ConcurrencyFailureException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.servlet.resource.NoResourceFoundException;
import org.springframework.web.servlet.NoHandlerFoundException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.HttpMediaTypeNotAcceptableException;

import com.gomitolo.be.dto.output.ResponseDTO;
import com.gomitolo.be.exceptions.GomitoloException;
import com.gomitolo.be.security.ratelimit.LoginRateLimitException;
import com.gomitolo.be.services.interfaces.IMessageServices;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j

@RequiredArgsConstructor
@RestControllerAdvice
public class ExceptionManager {

	private final IMessageServices msgS;

	// ==============================
	// UNEXPECTED EXCEPTION HANDLER
	// ==============================

	@ExceptionHandler(Exception.class)
	public ResponseEntity<ResponseDTO> handlerException(Exception e) {

		// Log the unexpected exception type without exposing sensitive data
		log.error("Unexpected backend exception: {}", e.getClass().getName());

		// Return a generic error without depending on the database
		return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
				.body(ResponseDTO.builder().msg("Si è verificato un errore interno. Riprova più tardi.").build());
	}

	// ==============================
	// DTO VALIDATION EXCEPTION
	// ==============================

	@ExceptionHandler(MethodArgumentNotValidException.class)
	public ResponseEntity<ResponseDTO> handleValidationException(MethodArgumentNotValidException e) {

		// Retrieve the first validation error code
		String code = e.getBindingResult().getFieldErrors().stream().findFirst().map(FieldError::getDefaultMessage)
				.orElse(null);

		// Resolve the validation message safely
		String message = msgS.getSafe(code, "Uno o più dati inseriti non sono validi.");

		return buildErrorResponse(HttpStatus.BAD_REQUEST, message);
	}

	// ==============================
	// HANDLE ACCESS DENIED EXCEPTIONS
	// ==============================

	@ExceptionHandler(AccessDeniedException.class)
	public ResponseEntity<ResponseDTO> handleAccessDeniedException(AccessDeniedException e) {

		return ResponseEntity.status(HttpStatus.FORBIDDEN).body(
				ResponseDTO.builder().msg("Non disponi dei permessi necessari per accedere a questa risorsa.").build());
	}

	// ==============================
	// HANDLE AUTHENTICATION EXCEPTIONS
	// ==============================

	@ExceptionHandler(AuthenticationException.class)
	public ResponseEntity<ResponseDTO> handleAuthenticationException(AuthenticationException e) {

		return ResponseEntity.status(HttpStatus.UNAUTHORIZED).header("WWW-Authenticate", "Bearer")
				.body(ResponseDTO.builder().msg("Autenticazione richiesta o token non valido.").build());
	}

	// ==============================
	// CONCURRENT OPERATION HANDLER
	// ==============================

	@ExceptionHandler(ConcurrencyFailureException.class)
	public ResponseEntity<ResponseDTO> handleConcurrencyFailure(ConcurrencyFailureException e) {

		String message = msgS.getSafe("concurrent-operation",
				"L'operazione è in conflitto con un'altra operazione. Riprova.");

		return buildErrorResponse(HttpStatus.CONFLICT, message);
	}

	// ==============================
	// LOGIN RATE LIMIT EXCEPTION
	// ==============================

	@ExceptionHandler(LoginRateLimitException.class)
	public ResponseEntity<ResponseDTO> handleLoginRateLimitException(LoginRateLimitException e) {

		long retryAfter = e.getRetryAfterSeconds();

		String message = msgS.getSafe("login-rate-limit", "Troppi tentativi di accesso. Riprova più tardi.");

		return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS)
				.header(HttpHeaders.RETRY_AFTER, String.valueOf(retryAfter))
				.body(ResponseDTO.builder().msg(message).build());
	}

	// ==============================
	// APPLICATION EXCEPTION HANDLER
	// ==============================

	@ExceptionHandler(GomitoloException.class)
	public ResponseEntity<ResponseDTO> handleGomitoloException(GomitoloException e) {

		String message = msgS.getSafe(e.getMessage(), "Non è stato possibile completare l'operazione.");

		return buildErrorResponse(HttpStatus.BAD_REQUEST, message);
	}

	// ==============================
	// ERROR RESPONSE BUILDER
	// ==============================

	private ResponseEntity<ResponseDTO> buildErrorResponse(HttpStatus status, String message) {

		return ResponseEntity.status(status).body(ResponseDTO.builder().msg(message).build());
	}

	// ==============================
	// INVALID REQUEST BODY
	// ==============================

	@ExceptionHandler(HttpMessageNotReadableException.class)
	public ResponseEntity<ResponseDTO> handleInvalidRequestBody(HttpMessageNotReadableException e) {

		return buildLocalizedErrorResponse(HttpStatus.BAD_REQUEST, "invalid-request-body",
				"Il contenuto della richiesta non è valido.");
	}

	// ==============================
	// INVALID PARAMETER TYPE
	// ==============================

	@ExceptionHandler(MethodArgumentTypeMismatchException.class)
	public ResponseEntity<ResponseDTO> handleTypeMismatch(MethodArgumentTypeMismatchException e) {

		return buildLocalizedErrorResponse(HttpStatus.BAD_REQUEST, "invalid-request-parameter",
				"Uno o più parametri della richiesta non sono validi.");
	}

	// ==============================
	// MISSING REQUEST PARAMETER
	// ==============================

	@ExceptionHandler(MissingServletRequestParameterException.class)
	public ResponseEntity<ResponseDTO> handleMissingParameter(MissingServletRequestParameterException e) {

		return buildLocalizedErrorResponse(HttpStatus.BAD_REQUEST, "missing-request-parameter",
				"Uno o più parametri obbligatori sono mancanti.");
	}

	// ==============================
	// METHOD VALIDATION EXCEPTION
	// ==============================

	@ExceptionHandler(HandlerMethodValidationException.class)
	public ResponseEntity<ResponseDTO> handleMethodValidation(HandlerMethodValidationException e) {

		if (e.isForReturnValue()) {

			return handlerException(e);
		}

		return buildLocalizedErrorResponse(HttpStatus.BAD_REQUEST, "invalid-request-parameter",
				"Uno o più parametri della richiesta non sono validi.");
	}

	// ==============================
	// RESOURCE NOT FOUND
	// ==============================

	@ExceptionHandler({ NoResourceFoundException.class, NoHandlerFoundException.class })
	public ResponseEntity<ResponseDTO> handleResourceNotFound(Exception e) {

		return buildLocalizedErrorResponse(HttpStatus.NOT_FOUND, "resource-not-found",
				"La risorsa richiesta non è stata trovata.");
	}

	// ==============================
	// HTTP METHOD NOT SUPPORTED
	// ==============================

	@ExceptionHandler(HttpRequestMethodNotSupportedException.class)
	public ResponseEntity<ResponseDTO> handleMethodNotSupported(HttpRequestMethodNotSupportedException e) {

		return ResponseEntity.status(HttpStatus.METHOD_NOT_ALLOWED).headers(e.getHeaders())
				.body(ResponseDTO.builder().msg("Il metodo HTTP utilizzato non è supportato.").build());
	}

	// ==============================
	// UNSUPPORTED MEDIA TYPE
	// ==============================

	@ExceptionHandler(HttpMediaTypeNotSupportedException.class)
	public ResponseEntity<ResponseDTO> handleUnsupportedMediaType(HttpMediaTypeNotSupportedException e) {

		String message = msgS.getSafe("unsupported-media-type", "Il formato della richiesta non è supportato.");

		return ResponseEntity.status(HttpStatus.UNSUPPORTED_MEDIA_TYPE).headers(e.getHeaders())
				.body(ResponseDTO.builder().msg(message).build());
	}

	// ==============================
	// RESPONSE MEDIA TYPE NOT ACCEPTABLE
	// ==============================

	@ExceptionHandler(HttpMediaTypeNotAcceptableException.class)
	public ResponseEntity<Void> handleMediaTypeNotAcceptable(HttpMediaTypeNotAcceptableException e) {

		return ResponseEntity.status(HttpStatus.NOT_ACCEPTABLE).headers(e.getHeaders()).build();
	}

	// ==============================
	// LOCALIZED ERROR RESPONSE BUILDER
	// ==============================

	private ResponseEntity<ResponseDTO> buildLocalizedErrorResponse(HttpStatus status, String code, String fallback) {

		return buildErrorResponse(status, msgS.getSafe(code, fallback));
	}

}
