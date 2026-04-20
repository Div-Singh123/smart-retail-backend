package com.infy.project.smart_retail.exception;


import org.springframework.http.HttpStatus;

public class ReorderRequestException extends HttpException {
    public ReorderRequestException(String messageKey, String errorCode, HttpStatus httpStatus) {
        super(messageKey, errorCode, httpStatus);
    }
}

