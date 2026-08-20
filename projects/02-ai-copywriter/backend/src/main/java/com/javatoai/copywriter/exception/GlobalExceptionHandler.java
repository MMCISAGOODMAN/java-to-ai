/*
 * GlobalExceptionHandler.java
 *
 * Created on 2026-08-20
 *
 * Copyright (C) 2026 Volkswagen AG, All rights reserved.
 */

package com.javatoai.copywriter.exception;

import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

  @ExceptionHandler(CopywritingGenerationException.class)
  public ResponseEntity<Map<String, String>> handleGeneration(CopywritingGenerationException error) {
    return ResponseEntity.status(HttpStatus.BAD_GATEWAY)
                         .body(Map.of("message", error.getMessage()));
  }

  @ExceptionHandler(MethodArgumentNotValidException.class)
  public ResponseEntity<Map<String, String>> handleValidation(MethodArgumentNotValidException error) {
    String message = error.getBindingResult().getFieldErrors().stream()
                          .findFirst()
                          .map(fieldError -> fieldError.getDefaultMessage())
                          .orElse("请求参数不正确");
    return ResponseEntity.badRequest().body(Map.of("message", message));
  }
}
