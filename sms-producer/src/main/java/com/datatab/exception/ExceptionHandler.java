package com.datatab.exception;

import java.util.ArrayList;
import java.util.List;

import org.jspecify.annotations.NonNull;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.bind.support.WebExchangeBindException;
import org.springframework.web.reactive.result.method.annotation.ResponseEntityExceptionHandler;
import org.springframework.web.server.ServerWebExchange;
import org.springframework.web.server.ServerWebInputException;
import reactor.core.publisher.Mono;

@RestControllerAdvice
public class ExceptionHandler extends ResponseEntityExceptionHandler {
    @Override
    @NonNull
    protected Mono<ResponseEntity<Object>> handleWebExchangeBindException(WebExchangeBindException ex, @NonNull HttpHeaders headers, @NonNull HttpStatusCode status, @NonNull ServerWebExchange exchange) {
        List<ErrorItem> errorItemList = new ArrayList<>();
        ex.getBindingResult().getAllErrors().forEach(err -> {
            FieldError field = (FieldError) err;
            errorItemList.add(new ErrorItem(field.getField(), field.getDefaultMessage()));
        });
        return Mono.just(new ResponseEntity<>(new ErrorResponse("Sorry, validation errors occurred", errorItemList), HttpStatus.BAD_REQUEST));
    }

    @Override
    @NonNull
    protected Mono<ResponseEntity<Object>> handleExceptionInternal(Exception ex, Object body, HttpHeaders headers, @NonNull HttpStatusCode status, @NonNull ServerWebExchange exchange) {
        return Mono.just(new ResponseEntity<>(new ErrorResponse(ex.getMessage(), List.of()), HttpStatus.INTERNAL_SERVER_ERROR));
    }

    @Override
    @NonNull
    protected Mono<ResponseEntity<Object>> handleServerWebInputException(ServerWebInputException ex, @NonNull HttpHeaders headers, @NonNull HttpStatusCode status, @NonNull ServerWebExchange exchange) {
        return Mono.just(new ResponseEntity<>(new ErrorResponse(ex.getMessage(), List.of()), HttpStatus.BAD_REQUEST));
    }
}
