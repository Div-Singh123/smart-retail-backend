package com.infy.project.smart_retail.utility;

import com.infy.project.smart_retail.dto.APIResponse;
import com.infy.project.smart_retail.exception.HttpException;
import com.infy.project.smart_retail.service.StoreServiceImpl;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.security.SignatureException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

//    private static final Logger logger = LoggerFactory.getLogger(StoreServiceImpl.class);

    private final ErrorMessageSource errorMessageSource;

    public GlobalExceptionHandler(ErrorMessageSource errorMessageSource) {
        this.errorMessageSource = errorMessageSource;
    }


    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Map<String, String> handleValidation(MethodArgumentNotValidException ex) {

        Map<String, String> errors = new HashMap<>();

        ex.getBindingResult().getFieldErrors().forEach(error ->
                errors.put(error.getField(), error.getDefaultMessage())
        );
        return errors;
    }

    @ExceptionHandler(HttpException.class)
    public ResponseEntity<APIResponse> handleException(HttpException exception) {
        return new ResponseEntity<>(APIResponse
                .failure(exception.getErrorCode(),exception.getMessageKey()),exception.getHttpStatus());
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<APIResponse> handleException(Exception exception) {
        if (exception instanceof SignatureException)
            return new ResponseEntity<>(APIResponse
                    .failure("JWT_SIGNATURE_INVALID", "error.jwt.invalid_signature"), HttpStatus.FORBIDDEN);

        if (exception instanceof ExpiredJwtException)
            return new ResponseEntity<>(APIResponse
                    .failure("JWT_TOKEN_EXPIRED", "error.jwt.expired_token"), HttpStatus.FORBIDDEN);

        return new ResponseEntity<>(APIResponse
                .failure("INTERNAL_SERVER_ERROR", exception.getMessage()), HttpStatus.INTERNAL_SERVER_ERROR);
    }
}
