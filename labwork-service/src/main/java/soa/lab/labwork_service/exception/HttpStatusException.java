package soa.lab.labwork_service.exception;

import java.util.List;

import org.springframework.http.HttpStatus;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@AllArgsConstructor
@RequiredArgsConstructor
public class HttpStatusException extends RuntimeException {

	final HttpStatus status;

	List<String> details;

}
