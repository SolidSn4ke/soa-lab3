package itmo.soa.lab.discipline_service.exception;

import java.time.Instant;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeFormatterBuilder;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import itmo.soa.lab.discipline_service.model.dto.ErrorMsg;

@RestControllerAdvice
public class GlobalExceptionHandler {

	private static final DateTimeFormatter TIMESTAMP_FORMAT = new DateTimeFormatterBuilder().appendInstant(3)
		.toFormatter();

    @ExceptionHandler(ApiException.class)
    public ResponseEntity<ErrorMsg> handleApi(ApiException exception) {
        return error(HttpStatus.valueOf(exception.getStatus()), exception.getMessage());
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ErrorMsg> handleInvalidId(MethodArgumentTypeMismatchException exception) {
        return error(HttpStatus.BAD_REQUEST, "Invalid identifier: " + exception.getName());
    }

    @ExceptionHandler(RestClientResponseException.class)
    public ResponseEntity<ErrorMsg> handleRestClient(RestClientResponseException exception) {
        String detail = switch (exception.getStatusCode().value()) {
            case 400 -> "Bad request to external service: " + exception.getResponseBodyAsString();
            case 404 -> "Requested resource was not found";
            default -> "External service returned an error: " + exception.getResponseBodyAsString();
        };
        return error(HttpStatus.valueOf(exception.getStatusCode().value()), detail);
    }

    @ExceptionHandler(RestClientException.class)
    public ResponseEntity<ErrorMsg> handleRestClient(RestClientException exception) {
        return error(HttpStatus.SERVICE_UNAVAILABLE, "External service unavailable: " + exception.getMessage());
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorMsg> handleUnexpected(Exception exception) {
        return error(HttpStatus.INTERNAL_SERVER_ERROR, "An internal server error occurred while processing the request");
    }

    private ResponseEntity<ErrorMsg> error(HttpStatus status, String detail) {
        return ResponseEntity.status(status).contentType(MediaType.APPLICATION_XML)
                .body(new ErrorMsg(status.getReasonPhrase(), TIMESTAMP_FORMAT.format(Instant.now()), List.of(detail)));
    }
}
