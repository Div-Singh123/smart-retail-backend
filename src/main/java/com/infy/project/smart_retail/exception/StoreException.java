package com.infy.project.smart_retail.exception;

import org.springframework.http.HttpStatus;

public class StoreException extends HttpException {
    public StoreException(String messageKey, String errorCode, HttpStatus httpStatus) {
        super(messageKey, errorCode, httpStatus);
    }
}
