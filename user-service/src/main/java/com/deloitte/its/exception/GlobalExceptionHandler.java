package com.deloitte.its.exception;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.context.request.WebRequest;

import io.swagger.v3.oas.annotations.Hidden;
import jakarta.validation.ConstraintViolationException;

/**
 * Global exception handler for the application.
 * 
 * <p>
 * Intercepts exceptions thrown by controllers and converts them into
 * standardized HTTP error responses.
 * </p>
 */
@Hidden
@ControllerAdvice
public class GlobalExceptionHandler {

	/**
	 * Handles duplicate email registration attempts.
	 */
	@ExceptionHandler(EmailAlreadyExists.class)
	public ResponseEntity<Map<String, Object>> handleEmailAlreadyExists(EmailAlreadyExists ex, WebRequest request) {
		return buildError(HttpStatus.BAD_REQUEST, "Email already exists", ex.getMessage(), request, null);
	}

	/**
	 * Handles cases where a user is not found in the system.
	 */
	@ExceptionHandler(UserNotFoundException.class)
	public ResponseEntity<Map<String, Object>> handleUserNotFoundException(UserNotFoundException ex,
			WebRequest request) {
		return buildError(HttpStatus.NOT_FOUND, "User Not Found", ex.getMessage(), request, null);
	}

	/**
	 * Handles invalid login credentials.
	 */
	@ExceptionHandler(InvalidCredentialsException.class)
	public ResponseEntity<Map<String, Object>> handleInvalidCredentialsException(InvalidCredentialsException ex,
			WebRequest request) {
		return buildError(HttpStatus.UNAUTHORIZED, "Unauthorized", ex.getMessage(), request, null);
	}
	
	/** Handles access restriction violations. */
	@ExceptionHandler(AccessDeniedException.class)
	public ResponseEntity<Map<String, Object>> handleAccessDenied(AccessDeniedException ex, WebRequest request) {
		return buildError(HttpStatus.CONFLICT, "Access Denied", ex.getMessage(), request, null);
	}

	/**
	 * Handles validation failures for request body DTOs annotated with {@code @Valid}.
	 */
	@ExceptionHandler(MethodArgumentNotValidException.class)
	public ResponseEntity<Map<String, Object>> handleMethodArgumentNotValid(MethodArgumentNotValidException ex,
			WebRequest request) {

		Map<String, String> fieldErrors = new LinkedHashMap<>();

		for (FieldError fe : ex.getBindingResult().getFieldErrors()) {
			fieldErrors.putIfAbsent(fe.getField(), fe.getDefaultMessage());
		}

		return buildError(HttpStatus.BAD_REQUEST, "Validation failed", "Invalid request body", request, fieldErrors);
	}

	/**
	 * Handles validation failures for request parameters or path variables
	 * (triggered when using {@code @Validated}).
	 */
	@ExceptionHandler(ConstraintViolationException.class)
	public ResponseEntity<Map<String, Object>> handleConstraintViolation(ConstraintViolationException ex,
			WebRequest request) {

		Map<String, String> violations = new LinkedHashMap<>();

		ex.getConstraintViolations()
				.forEach(v -> violations.putIfAbsent(String.valueOf(v.getPropertyPath()), v.getMessage()));

		return buildError(HttpStatus.BAD_REQUEST, "Validation failed", "Invalid request parameters", request,
				violations);
	}

	/**
	 * Handles malformed JSON, invalid enum values, or request body parsing errors.
	 */
	@ExceptionHandler(HttpMessageNotReadableException.class)
	public ResponseEntity<Map<String, Object>> handleNotReadable(HttpMessageNotReadableException ex,
			WebRequest request) {

		String message = "Request body is invalid";

		// Custom handling for invalid Role enum values
		if (ex.getMessage().contains("Role"))
			message = "Invalid role. Allowed values are: PROJECT_OWNER, ASSIGNEE";

		return buildError(HttpStatus.BAD_REQUEST, "Malformed JSON", message, request, null);
	}

	/**
	 * Fallback handler for all unhandled exceptions.
	 */
	@ExceptionHandler(Exception.class)
	public ResponseEntity<Map<String, Object>> handleGeneric(Exception ex, WebRequest request) {
		return buildError(HttpStatus.INTERNAL_SERVER_ERROR, "Internal Server Error", "Unexpected error", request, null);
	}

	/**
	 * Builds a standardized error response body.
	 */
	private ResponseEntity<Map<String, Object>> buildError(HttpStatus status, String error, String message,
			WebRequest request, Map<String, String> validationErrors) {

		Map<String, Object> errorDetails = new HashMap<>();

		errorDetails.put("timestamp", LocalDateTime.now());
		errorDetails.put("message", message);
		errorDetails.put("details", request.getDescription(false));
		errorDetails.put("status", status.value());
		errorDetails.put("error", error);

		if (validationErrors != null && !validationErrors.isEmpty()) {
			errorDetails.put("validationErrors", validationErrors);
		}

		return new ResponseEntity<>(errorDetails, status);
	}
}