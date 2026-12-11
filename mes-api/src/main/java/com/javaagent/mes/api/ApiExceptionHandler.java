package com.javaagent.mes.api;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import com.javaagent.mes.schedule.InvalidScheduleException;

@RestControllerAdvice
public class ApiExceptionHandler {

    @ExceptionHandler(InvalidScheduleException.class)
    public ResponseEntity<RejectedBody> invalid(InvalidScheduleException exception) {
        return ResponseEntity.status(HttpStatus.UNPROCESSABLE_ENTITY)
                .body(new RejectedBody(exception.getMessage()));
    }

    @ExceptionHandler(NotFoundException.class)
    public ResponseEntity<RejectedBody> missing(NotFoundException exception) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(new RejectedBody(exception.getMessage()));
    }

    public record RejectedBody(String rejectedReason) {
    }
}
