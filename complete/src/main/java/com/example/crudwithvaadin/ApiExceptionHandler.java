package com.example.crudwithvaadin;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

/**
 * Converts exceptions thrown by REST controllers into JSON error responses
 * with the correct HTTP status code.
 * <p>
 * Example 404 body:
 * <pre>
 * {"timestamp":"...","status":404,"error":"Not Found","message":"Customer with id 99 not found"}
 * </pre>
 */
@RestControllerAdvice(assignableTypes = CustomerRestController.class)
public class ApiExceptionHandler {

	// Customer id does not exist -> 404
	@ExceptionHandler(CustomerNotFoundException.class)
	public ResponseEntity<Map<String, Object>> handleNotFound(CustomerNotFoundException ex) {
		return error(HttpStatus.NOT_FOUND, ex.getMessage(), null);
	}

	// @Valid failed (e.g. empty firstName, bad email) -> 400 with a list of field errors
	@ExceptionHandler(MethodArgumentNotValidException.class)
	public ResponseEntity<Map<String, Object>> handleValidation(MethodArgumentNotValidException ex) {
		Map<String, String> fields = new LinkedHashMap<>();
		ex.getBindingResult().getFieldErrors()
				.forEach(e -> fields.put(e.getField(), e.getDefaultMessage()));
		return error(HttpStatus.BAD_REQUEST, "Validation failed", fields);
	}

	// Body is not valid JSON or is missing -> 400
	@ExceptionHandler(HttpMessageNotReadableException.class)
	public ResponseEntity<Map<String, Object>> handleBadJson(HttpMessageNotReadableException ex) {
		return error(HttpStatus.BAD_REQUEST, "Request body is missing or is not valid JSON", null);
	}

	// Id in the URL is not a number, e.g. /api/customers/abc -> 400
	@ExceptionHandler(MethodArgumentTypeMismatchException.class)
	public ResponseEntity<Map<String, Object>> handleTypeMismatch(MethodArgumentTypeMismatchException ex) {
		return error(HttpStatus.BAD_REQUEST,
				"Parameter '" + ex.getName() + "' has an invalid value: " + ex.getValue(), null);
	}

	private ResponseEntity<Map<String, Object>> error(HttpStatus status, String message,
			Map<String, String> fieldErrors) {
		Map<String, Object> body = new LinkedHashMap<>();
		body.put("timestamp", Instant.now().toString());
		body.put("status", status.value());
		body.put("error", status.getReasonPhrase());
		body.put("message", message);
		if (fieldErrors != null) {
			body.put("fieldErrors", fieldErrors);
		}
		return ResponseEntity.status(status).body(body);
	}
}
