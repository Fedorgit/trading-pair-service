package io.github.fedorgit.tradingpairservice.exception;

import io.github.fedorgit.tradingpairservice.exception.custom.DateValidationException;
import jakarta.persistence.EntityNotFoundException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.Instant;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(EntityNotFoundException.class)
    public ProblemDetail handleNotFoundException(EntityNotFoundException e){
        log.info("Resource not found: {}", e.getMessage());

        ProblemDetail problem = ProblemDetail.forStatus(
                HttpStatus.NOT_FOUND);

        problem.setTitle("Not found");
        problem.setDetail("Requested resource not found");

        problem.setProperty("timestamp", Instant.now());

        return problem;
    }

    @ExceptionHandler(DateValidationException.class)
    public ProblemDetail handleDateValidationException(DateValidationException e){
        log.info("Date validation failed: {}", e.getMessage());

        ProblemDetail problem = ProblemDetail.forStatus(HttpStatus.BAD_REQUEST);

        problem.setTitle("Invalid Date");
        problem.setDetail(e.getMessage());

        problem.setProperty("timestamp", Instant.now());

        return problem;
    }

}
