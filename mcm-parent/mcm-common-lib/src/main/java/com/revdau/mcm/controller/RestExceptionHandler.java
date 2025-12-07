package com.revdau.mcm.controller;

import static org.springframework.http.HttpStatus.BAD_REQUEST;
import static org.springframework.http.HttpStatus.CONFLICT;
import static org.springframework.http.HttpStatus.FORBIDDEN;
import static org.springframework.http.HttpStatus.INTERNAL_SERVER_ERROR;
import static org.springframework.http.HttpStatus.NOT_FOUND;
import static org.springframework.http.HttpStatus.OK;
import static org.springframework.http.HttpStatus.UNAUTHORIZED;

import java.util.ArrayList;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.InternalAuthenticationServiceException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

import com.revdau.mcm.controller.dto.ErrorResponseWrapper;
import com.revdau.mcm.exceptions.AccessDeniedException;
import com.revdau.mcm.exceptions.ApiException;
import com.revdau.mcm.exceptions.CustomException;
import com.revdau.mcm.exceptions.DuplicateException;
import com.revdau.mcm.exceptions.NotFoundException;
import com.revdau.mcm.exceptions.QueryNotFoundException;
import  com.revdau.mcm.exceptions.UnKnownMetricException;

import lombok.extern.slf4j.Slf4j;

@ControllerAdvice
@Slf4j
public class RestExceptionHandler {

	@ExceptionHandler(NotFoundException.class)
	public ResponseEntity<ErrorResponseWrapper> handleNotFoundException(NotFoundException e) {
		log.error("Some exception occurred : ", e);
		return ResponseEntity.status(OK).body(ErrorResponseWrapper.populateErrorResponse(NOT_FOUND.name(), e.getMessage()));
	}
	
	@ExceptionHandler(ApiException.class)
	public ResponseEntity<ErrorResponseWrapper> handleApiException(ApiException e) {
		log.error("Some exception occurred : ", e);
		return ResponseEntity.status(e.getStatusCode()).body(ErrorResponseWrapper.populateErrorResponse(BAD_REQUEST.name(), e.getMessage()));
	}
	
	@ExceptionHandler(CustomException.class)
	public ResponseEntity<ErrorResponseWrapper> handleCustomException(CustomException e) {
		log.error("Some exception occurred : ", e);
		return ResponseEntity.status(e.getStatusCode()).body(ErrorResponseWrapper.populateErrorResponse(e.getErrorCode(), e.getMessage()));
	}
	
	//TODO Dinesh : Wrap all the error responses with ErrorResponse Wrapper
	@ExceptionHandler(MethodArgumentNotValidException.class)
	public ResponseEntity<ErrorResponseWrapper> handleRequestNotValidException(MethodArgumentNotValidException e) {
		log.error("Some exception occurred : ", e);
		List<String> errors = new ArrayList<>();
		e.getBindingResult().getFieldErrors()
				.forEach(error -> errors.add(error.getField() + ": " + error.getDefaultMessage()));
		e.getBindingResult().getGlobalErrors() // Global errors are not associated with a specific field but are related
												// to the entire object being validated.
				.forEach(error -> errors.add(error.getObjectName() + ": " + error.getDefaultMessage()));

		String message = "Validation of request failed: %s".formatted(String.join(", ", errors));
		return ResponseEntity.status(BAD_REQUEST).body(ErrorResponseWrapper.populateErrorResponse(BAD_REQUEST.name(), message));
	}

	@ExceptionHandler(BadCredentialsException.class)
	public ResponseEntity<ErrorResponseWrapper> handleBadCredentialsException() {
		return ResponseEntity.status(UNAUTHORIZED)
				.body(ErrorResponseWrapper.populateErrorResponse(UNAUTHORIZED.name(), "Invalid username or password"));
	}

	@ExceptionHandler(DuplicateException.class)
	public ResponseEntity<ErrorResponseWrapper> handleDuplicateException(DuplicateException e) {
		log.error("Some exception occurred : ", e);
		return ResponseEntity.status(CONFLICT).body(ErrorResponseWrapper.populateErrorResponse(CONFLICT.name(), e.getMessage()));
	}

	@ExceptionHandler(InternalAuthenticationServiceException.class)
	public ResponseEntity<ErrorResponseWrapper> handleInternalAuthenticationServiceException(
			InternalAuthenticationServiceException e) {
		log.error("Some exception occurred : ", e);
		return ResponseEntity.status(UNAUTHORIZED).body(ErrorResponseWrapper.populateErrorResponse(UNAUTHORIZED.name(), e.getMessage()));
	}

	@ExceptionHandler(AccessDeniedException.class)
	public ResponseEntity<ErrorResponseWrapper> handleAccessDeniedException(Exception e) {
		log.error("Some exception occurred : ", e);
		return ResponseEntity.status(FORBIDDEN)
				.body(ErrorResponseWrapper.populateErrorResponse(FORBIDDEN.name(), e.getMessage()));
	}

	@ExceptionHandler(Exception.class)
	public ResponseEntity<ErrorResponseWrapper> handleUnknownException(Exception e) {
		log.error("Some exception occurred : ", e);
		return ResponseEntity.status(INTERNAL_SERVER_ERROR)
				.body(ErrorResponseWrapper.populateErrorResponse(INTERNAL_SERVER_ERROR.name(), e.getMessage()));
	}
	@ExceptionHandler(UnKnownMetricException.class)
	public ResponseEntity<ErrorResponseWrapper> handleUnknownMetricException(UnKnownMetricException e) {
		log.error("Unknown metric type supplied : ", e);
		return ResponseEntity.status(BAD_REQUEST)
				.body(ErrorResponseWrapper.populateErrorResponse(BAD_REQUEST.name(), e.getMessage()));
	}

	@ExceptionHandler(QueryNotFoundException.class)
	public ResponseEntity<ErrorResponseWrapper> handleQueryNotFoundException(QueryNotFoundException e) {
		log.error("Query not found : ", e);
		return ResponseEntity.status(INTERNAL_SERVER_ERROR)
				.body(ErrorResponseWrapper.populateErrorResponse(INTERNAL_SERVER_ERROR.name(), e.getMessage()));
	}
}
