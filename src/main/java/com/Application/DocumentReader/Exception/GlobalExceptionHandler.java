package com.Application.DocumentReader.Exception;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.validation.FieldError;
import org.springframework.web.ErrorResponse;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.multipart.MaxUploadSizeExceededException;

import com.Application.DocumentReader.Dto.ApiResponse;

@RestControllerAdvice
public class GlobalExceptionHandler {

	private static final Logger logger = LoggerFactory.getLogger(GlobalExceptionHandler.class);

	@ExceptionHandler(ResourceNotFoundException.class)
	public ResponseEntity<ApiResponse<Object>> handleNotFound(ResourceNotFoundException ex) {
		logger.warn("Resource not found: {}", ex.getMessage());
		return ResponseEntity.status(HttpStatus.NOT_FOUND).body(ApiResponse.builder().success(false)
				.message(ex.getMessage()).data(null).timestamp(LocalDateTime.now()).build());
	}

	@ExceptionHandler(DocumentProcessingException.class)
	public ResponseEntity<ApiResponse<Object>> handleProcessingError(DocumentProcessingException ex) {
		logger.error("Document processing error: {}", ex.getMessage(), ex);
		return ResponseEntity.status(HttpStatus.UNPROCESSABLE_CONTENT).body(ApiResponse.builder().success(false)
				.message(ex.getMessage()).data(null).timestamp(LocalDateTime.now()).build());
	}

	@ExceptionHandler(MaxUploadSizeExceededException.class)
	public ResponseEntity<ApiResponse<Object>> handleMaxSize(MaxUploadSizeExceededException ex) {
		logger.warn("File size limit exceeded: {}", ex.getMessage());
		return ResponseEntity.status(HttpStatus.valueOf(413))
				.body(ApiResponse.builder().success(false).message("File size exceeds the allowed limit (25MB)")
						.data(null).timestamp(LocalDateTime.now()).build());
	}

	@ExceptionHandler(MethodArgumentNotValidException.class)
	public ResponseEntity<ApiResponse<Map<String, String>>> handleValidation(MethodArgumentNotValidException ex) {
		Map<String, String> errors = new HashMap<>();
		for (FieldError error : ex.getBindingResult().getFieldErrors()) {
			errors.put(error.getField(), error.getDefaultMessage());
		}

		return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(ApiResponse.<Map<String, String>>builder()
				.success(false).message("Validation Failed").data(errors).timestamp(LocalDateTime.now()).build());
	}

	@ExceptionHandler(IllegalArgumentException.class)
	public ResponseEntity<ApiResponse<Object>> handleIllegalArgument(IllegalArgumentException ex) {
		logger.warn("Illegal argument: {}", ex.getMessage());
		return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(ApiResponse.builder().success(false)
				.message(ex.getMessage()).data(null).timestamp(LocalDateTime.now()).build());
	}

	@ExceptionHandler(BadCredentialsException.class)
	public ResponseEntity<ApiResponse<Object>> handleBadCredentials(BadCredentialsException ex) {
		logger.warn("Authentication failed: {}", ex.getMessage());
		return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(ApiResponse.builder().success(false)
				.message("Invalid username or password").data(null).timestamp(LocalDateTime.now()).build());
	}

	@ExceptionHandler(AccessDeniedException.class)
	public ResponseEntity<ApiResponse<Object>> handleAccessDenied(AccessDeniedException ex) {
		logger.warn("Access denied: {}", ex.getMessage());
		return ResponseEntity.status(HttpStatus.FORBIDDEN)
				.body(ApiResponse.builder().success(false).message("You do not have permission to access this resource")
						.data(null).timestamp(LocalDateTime.now()).build());
	}

	@ExceptionHandler(Exception.class)
	public ResponseEntity<ApiResponse<Object>> handleGeneric(Exception ex) {
		HttpStatusCode status = HttpStatus.INTERNAL_SERVER_ERROR;
		String message = "An unexpected internal error occurred. Please try again later.";

		if (ex instanceof ErrorResponse er) {
			status = er.getStatusCode();
			message = er.getBody().getDetail() != null ? er.getBody().getDetail() : "Request failed";
		} else if (ex instanceof HttpMessageNotReadableException || ex instanceof MethodArgumentTypeMismatchException) {
			status = HttpStatus.BAD_REQUEST;
			message = "Malformed request payload or invalid parameter type.";
		}

		if (status.is5xxServerError()) {
			logger.error("Unexpected server error occurred", ex);
		} else {
			logger.warn("Client error ({}): {}", status.value(), ex.getMessage());
		}

		return ResponseEntity.status(status).body(ApiResponse.builder().success(false).message(message).data(null)
				.timestamp(LocalDateTime.now()).build());
	}
}
