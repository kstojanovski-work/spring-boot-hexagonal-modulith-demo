package com.example.hexagonal.web;

import com.example.hexagonal.shared.exception.DomainException;
import com.example.hexagonal.order.api.OrderNotFoundException;
import com.example.hexagonal.product.api.ProductNotFoundException;
import org.springframework.http.HttpStatus;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.Instant;
import java.util.List;

@RestControllerAdvice
class ApiErrorHandler {

    @ExceptionHandler(ProductNotFoundException.class)
    @ResponseStatus(HttpStatus.UNPROCESSABLE_ENTITY)
    ApiError handle(ProductNotFoundException exception) {
        return ApiError.of("PRODUCT_NOT_FOUND", exception.getMessage());
    }

    @ExceptionHandler(OrderNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    ApiError handle(OrderNotFoundException exception) {
        return ApiError.of("ORDER_NOT_FOUND", exception.getMessage());
    }

    @ExceptionHandler(DomainException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    ApiError handle(DomainException exception) {
        return ApiError.of("DOMAIN_RULE_VIOLATION", exception.getMessage());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    ApiError handle(MethodArgumentNotValidException exception) {
        List<String> details = exception.getBindingResult().getFieldErrors().stream()
                .map(this::format)
                .toList();

        return new ApiError(Instant.now(), "VALIDATION_FAILED", "Request validation failed", details);
    }

    private String format(FieldError error) {
        return error.getField() + ": " + error.getDefaultMessage();
    }

    record ApiError(Instant timestamp, String code, String message, List<String> details) {

        static ApiError of(String code, String message) {
            return new ApiError(Instant.now(), code, message, List.of());
        }
    }
}
