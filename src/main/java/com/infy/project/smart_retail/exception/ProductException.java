package com.infy.project.smart_retail.exception;

import org.springframework.http.HttpStatus;

public class ProductException extends HttpException {
    public ProductException(String messageKey, String errorCode, HttpStatus httpStatus) {
        super(messageKey, errorCode, httpStatus);
    }
}
