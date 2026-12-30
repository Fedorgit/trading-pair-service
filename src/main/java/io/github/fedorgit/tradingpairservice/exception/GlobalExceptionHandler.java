package io.github.fedorgit.tradingpairservice.exception;

import io.github.fedorgit.tradingpairservice.exception.custom.DateValidationException;
import jakarta.persistence.EntityNotFoundException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.TypeMismatchException;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import java.time.Instant;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

    @ExceptionHandler(EntityNotFoundException.class)
    public ProblemDetail handleNotFoundException(EntityNotFoundException e) {
        log.info("Resource not found: {}", e.getMessage());

        ProblemDetail problem = ProblemDetail.forStatus(
                HttpStatus.NOT_FOUND);

        problem.setTitle("Not found");
        problem.setDetail("Requested resource not found");

        problem.setProperty("timestamp", Instant.now());

        return problem;
    }

    @ExceptionHandler(DateValidationException.class)
    public ProblemDetail handleDateValidationException(DateValidationException e) {
        log.info("Date validation failed: {}", e.getMessage());

        ProblemDetail problem = ProblemDetail.forStatus(HttpStatus.BAD_REQUEST);

        problem.setTitle("Invalid Date");
        problem.setDetail(e.getMessage());

        problem.setProperty("timestamp", Instant.now());

        return problem;
    }

    @Override
    protected ResponseEntity<Object> handleTypeMismatch(
            TypeMismatchException ex,
            HttpHeaders headers,
            HttpStatusCode status,
            WebRequest request) {
        log.info("Client sent invalid parameter type: {}", ex.getMessage());

        ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(
                HttpStatus.BAD_REQUEST,
                "Invalid value for parameter '" + ex.getPropertyName() + "'"
        );
        problemDetail.setTitle("Bad Request");
        return ResponseEntity.badRequest().body(problemDetail);
    }

    @ExceptionHandler(Exception.class)
    public ProblemDetail handleAnyException(Exception e) {
        log.error("Unhandled internal server error", e);

        ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "An unexpected internal error occurred. Please try again later."
        );
        problemDetail.setTitle("Internal Server Error");
        return problemDetail;
    }

}
