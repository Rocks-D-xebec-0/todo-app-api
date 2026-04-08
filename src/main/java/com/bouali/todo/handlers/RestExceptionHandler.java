package com.bouali.todo.handlers;

import com.bouali.todo.exception.EntityNotFoundException;
import com.bouali.todo.exception.ErrorCodes;
import com.bouali.todo.exception.InvalidEntityException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import java.util.ArrayList;
import java.util.List;

@RestControllerAdvice
@Slf4j
public class RestExceptionHandler extends ResponseEntityExceptionHandler {

    @ExceptionHandler(EntityNotFoundException.class)
    public ResponseEntity<ErrorDto> handleException(EntityNotFoundException exception, WebRequest webRequest) {
        // NULL SAFETY FIX #1: Add null checks for exception fields
        log.error(exception.getMessage(), exception);
        final HttpStatus notFound = HttpStatus.NOT_FOUND;
        
        final ErrorDto errorDto = ErrorDto.builder()
                .code(exception != null && exception.getErrorCode() != null ? exception.getErrorCode() : ErrorCodes.USER_NOT_FOUND)
                .httpCode(notFound.value())
                .message(exception != null ? exception.getMessage() : "Entity not found")
                .build();

        return new ResponseEntity<>(errorDto, notFound);
    }

    @ExceptionHandler(InvalidEntityException.class)
    public ResponseEntity<ErrorDto> handleException(InvalidEntityException exception, WebRequest webRequest) {
        // NULL SAFETY FIX #1: Add null checks for exception fields
        log.error(exception.getMessage(), exception);
        final HttpStatus badRequest = HttpStatus.BAD_REQUEST;
        
        final ErrorDto errorDto = ErrorDto.builder()
                .code(exception != null && exception.getErrorCode() != null ? exception.getErrorCode() : ErrorCodes.USER_NOT_VALID)
                .httpCode(badRequest.value())
                .message(exception != null ? exception.getMessage() : "Invalid entity provided")
                .errors(exception != null && exception.getErrors() != null ? exception.getErrors() : new ArrayList<>())
                .build();

        return new ResponseEntity<>(errorDto, badRequest);
    }
}
