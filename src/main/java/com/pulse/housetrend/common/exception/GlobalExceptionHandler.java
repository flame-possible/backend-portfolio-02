package com.pulse.housetrend.common.exception;

import com.pulse.housetrend.common.ApiResponse;
import com.pulse.housetrend.common.ErrorResponse;
import jakarta.validation.ConstraintViolationException;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.ObjectError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;
import org.springframework.validation.BindException;
import org.springframework.web.bind.annotation.*;


@RestControllerAdvice
public class GlobalExceptionHandler {

    // 1) @RequestBody @Valid 검증 실패
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiResponse<Void>> handleBodyValidation(MethodArgumentNotValidException e) {
        String msg = e.getBindingResult().getAllErrors().stream()
                .findFirst()
                .map(ObjectError::getDefaultMessage)
                .orElse(ErrorCode.INVALID_REQUEST.message());

        var ec = ErrorCode.INVALID_REQUEST;
        return ResponseEntity.badRequest()
                .body(ApiResponse.fail(new ErrorResponse(ec.code(), msg)));
    }

    // 2) @ModelAttribute / 폼 바인딩 검증 실패
    @ExceptionHandler(BindException.class)
    public ResponseEntity<ApiResponse<Void>> handleBindException(BindException e) {
        String msg = e.getBindingResult().getAllErrors().stream()
                .findFirst()
                .map(ObjectError::getDefaultMessage)
                .orElse(ErrorCode.INVALID_REQUEST.message());

        var ec = ErrorCode.INVALID_REQUEST;
        return ResponseEntity.badRequest()
                .body(ApiResponse.fail(new ErrorResponse(ec.code(), msg)));
    }

    // 3) @RequestParam/@PathVariable/@RequestHeader 검증 실패
    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ApiResponse<Void>> handleConstraint(ConstraintViolationException e) {
        String msg = e.getConstraintViolations().stream()
                .findFirst()
                .map(v -> v.getMessage())
                .orElse(ErrorCode.INVALID_REQUEST.message());

        var ec = ErrorCode.INVALID_REQUEST;
        return ResponseEntity.badRequest()
                .body(ApiResponse.fail(new ErrorResponse(ec.code(), msg)));
    }

}