package com.deloitte.its.exception;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.dao.DataIntegrityViolationException;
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
 * Global exception handler that converts application exceptions
 * into consistent HTTP responses for REST APIs.
 */
@Hidden
@ControllerAdvice
public class GlobalExceptionHandler {

	/** Handles cases where a requested resource is not found. */
	@ExceptionHandler(ResourceNotFoundException.class)
	public ResponseEntity<Map<String, Object>> handleNotFound(ResourceNotFoundException ex, WebRequest request) {
		return build(HttpStatus.NOT_FOUND, "Not Found", ex.getMessage(), request, null);
	}

	/** Handles duplicate issue creation attempts. */
	@ExceptionHandler(DuplicateIssueException.class)
	public ResponseEntity<Map<String, Object>> handleDuplicateIssue(DuplicateIssueException ex, WebRequest request) {
		return build(HttpStatus.CONFLICT, "Duplicate Issue", ex.getMessage(), request, null);
	}

	/** Handles failures from Feign client calls to other microservices. */
	@ExceptionHandler(feign.FeignException.class)
	public ResponseEntity<Map<String, Object>> handleFeign(feign.FeignException ex, WebRequest request) {
		return build(HttpStatus.BAD_GATEWAY, "Not found", "User Not Found", request, null);
	}

	/** Handles invalid arguments passed to service methods. */
	@ExceptionHandler(IllegalArgumentException.class)
	public ResponseEntity<Map<String, Object>> handleIllegalArgument(IllegalArgumentException ex, WebRequest request) {
		return build(HttpStatus.FORBIDDEN, "Access Denied", ex.getMessage(), request, null);
	}

	/** Handles authorization failures. */
	@ExceptionHandler(AccessDeniedException.class)
	public ResponseEntity<Map<String, Object>> handleAccessDenied(AccessDeniedException ex, WebRequest request) {
		return build(HttpStatus.FORBIDDEN, "Access Denied", ex.getMessage(), request, null);
	}

	/** Handles database constraint violations such as duplicate keys. */
	@ExceptionHandler(DataIntegrityViolationException.class)
	public ResponseEntity<Map<String, Object>> handleDataIntegrity(DataIntegrityViolationException ex,
			WebRequest request) {
		return build(HttpStatus.CONFLICT, "Data Integrity Violation", "Duplicate or invalid data", request, null);
	}

	/**
	 * Handles validation failures for request bodies annotated with {@code @Valid}.
	 *
	 * @return response containing field validation errors
	 */
	@ExceptionHandler(MethodArgumentNotValidException.class)
	public ResponseEntity<Map<String, Object>> handleBodyValidation(MethodArgumentNotValidException ex,
			WebRequest request) {

		Map<String, String> fieldErrors = new LinkedHashMap<>();

		for (FieldError fe : ex.getBindingResult().getFieldErrors()) {
			fieldErrors.putIfAbsent(fe.getField(), fe.getDefaultMessage());
		}

		return build(HttpStatus.BAD_REQUEST, "Bad Request", "Validation failed", request, fieldErrors);
	}

	/**
	 * Handles validation failures for path variables and query parameters.
	 *
	 * @return response containing constraint violations
	 */
	@ExceptionHandler(ConstraintViolationException.class)
	public ResponseEntity<Map<String, Object>> handleParamValidation(ConstraintViolationException ex,
			WebRequest request) {

		Map<String, String> violations = new LinkedHashMap<>();

		ex.getConstraintViolations()
				.forEach(v -> violations.putIfAbsent(String.valueOf(v.getPropertyPath()), v.getMessage()));

		return build(HttpStatus.BAD_REQUEST, "Bad Request", "Validation failed", request, violations);
	}

	/** Handles malformed JSON request bodies. */
	@ExceptionHandler(HttpMessageNotReadableException.class)
	public ResponseEntity<Map<String, Object>> handleBadJson(HttpMessageNotReadableException ex, WebRequest request) {

		String message = "Request body is invalid";

		if (ex.getMessage().contains("IssuePriority"))
			message = "Invalid IssuePriority. Allowed values are: LOW, MEDIUM, HIGH, CRITICAL";

		if (ex.getMessage().contains("IssueStatus"))
			message = "Invalid IssueStatus. Allowed values are: OPEN, IN_PROGRESS, RESOLVED, CLOSED";

		if (ex.getMessage().contains("IssueType"))
			message = "Invalid IssueType. Allowed values are: BUG, TASK, STORY, EPIC";

		return build(HttpStatus.BAD_REQUEST, "Malformed JSON", message, request, null);
	}

	/** Fallback handler for unexpected exceptions. */
	@ExceptionHandler(Exception.class)
	public ResponseEntity<Map<String, Object>> handleAny(Exception ex, WebRequest request) {
		return build(HttpStatus.INTERNAL_SERVER_ERROR, "Internal Server Error",
				"Unexpected error occurred", request, null);
	}

	/**
	 * Builds a standardized API error response.
	 */
	private ResponseEntity<Map<String, Object>> build(HttpStatus status, String error, String message,
			WebRequest request, Map<String, String> validationErrors) {

		Map<String, Object> body = new HashMap<>();
		body.put("timestamp", LocalDateTime.now());
		body.put("message", message);
		body.put("details", request.getDescription(false));
		body.put("status", status.value());
		body.put("error", error);

		if (validationErrors != null && !validationErrors.isEmpty()) {
			body.put("validationErrors", validationErrors);
		}

		return new ResponseEntity<>(body, status);
	}
}