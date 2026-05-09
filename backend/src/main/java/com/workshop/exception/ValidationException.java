package com.workshop.exception;

import lombok.Getter;

import java.util.List;

/**
 * 参数验证异常
 */
@Getter
public class ValidationException extends RuntimeException {
    
    private final List<String> errors;
    
    public ValidationException(String message) {
        super(message);
        this.errors = List.of(message);
    }
    
    public ValidationException(List<String> errors) {
        super(String.join(", ", errors));
        this.errors = errors;
    }
}
