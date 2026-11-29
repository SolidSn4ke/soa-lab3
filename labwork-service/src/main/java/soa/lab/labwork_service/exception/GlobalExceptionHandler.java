package soa.lab.labwork_service.exception;

import java.time.Instant;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeFormatterBuilder;
import java.util.List;

import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import soa.lab.labwork_service.model.ErrorMsg;

@RestControllerAdvice
public class GlobalExceptionHandler {

	private static final DateTimeFormatter TIMESTAMP_FORMAT = new DateTimeFormatterBuilder().appendInstant(3)
		.toFormatter();

	@ExceptionHandler(HttpStatusException.class)
	public ResponseEntity<ErrorMsg> handleHttpStatusException(HttpStatusException ex) {
		ErrorMsg errorMsg = new ErrorMsg(HttpStatus.valueOf(ex.getStatus().value()).getReasonPhrase(),
				TIMESTAMP_FORMAT.format(Instant.now()), ex.getDetails());

		return ResponseEntity.status(ex.getStatus()).contentType(MediaType.APPLICATION_XML).body(errorMsg);
	}

	@ExceptionHandler(MethodArgumentNotValidException.class)
	public ResponseEntity<ErrorMsg> handleMethodArgumentNotValidException(MethodArgumentNotValidException ex) {
		ErrorMsg errorMsg = new ErrorMsg(HttpStatus.BAD_REQUEST.getReasonPhrase(),
				TIMESTAMP_FORMAT.format(Instant.now()),
				ex.getAllErrors()
					.stream()
					.map(e -> String.format("%s %s", ((FieldError) e).getField(), e.getDefaultMessage()))
					.toList());

		return ResponseEntity.status(HttpStatus.BAD_REQUEST).contentType(MediaType.APPLICATION_XML).body(errorMsg);
	}

	@ExceptionHandler(HttpMessageNotReadableException.class)
	public ResponseEntity<ErrorMsg> handleHttpMessageNotReadableException(HttpMessageNotReadableException ex) {
		ErrorMsg errorMsg = new ErrorMsg(HttpStatus.BAD_REQUEST.getReasonPhrase(),
				TIMESTAMP_FORMAT.format(Instant.now()), List.of(ex.getMessage()));

		return ResponseEntity.status(HttpStatus.BAD_REQUEST).contentType(MediaType.APPLICATION_XML).body(errorMsg);
	}

	@ExceptionHandler(OptimisticLockingFailureException.class)
	public ResponseEntity<ErrorMsg> handleOptimisticLockingFailureException(OptimisticLockingFailureException ex) {
		ErrorMsg errorMsg = new ErrorMsg(HttpStatus.CONFLICT.getReasonPhrase(), TIMESTAMP_FORMAT.format(Instant.now()),
				List.of("The resource was changed or deleted by another request"));

		return ResponseEntity.status(HttpStatus.CONFLICT).contentType(MediaType.APPLICATION_XML).body(errorMsg);
	}

	// @ExceptionHandler(Exception.class)
	// public ResponseEntity<ErrorMsg> handleException(Exception ex) {
	// ErrorMsg errorMsg = new
	// ErrorMsg(HttpStatus.INTERNAL_SERVER_ERROR.getReasonPhrase(),
	// TIMESTAMP_FORMAT.format(Instant.now()), List.of(ex.getMessage()));

	// return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
	// .contentType(MediaType.APPLICATION_XML)
	// .body(errorMsg);
	// }

}
