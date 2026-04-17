package com.infy.project.smart_retail.exception;

import org.springframework.http.HttpStatus;

public class AdminException extends HttpException {

    public AdminException(String messageKey, String errorCode, HttpStatus httpStatus) {
        super(messageKey, errorCode, httpStatus);
    }
}
