package com.infy.project.smart_retail.exception;

import org.springframework.http.HttpStatus;

public class UserException extends HttpException {
    public UserException(String messageKey, String errorCode, HttpStatus httpStatus) {
        super(messageKey, errorCode, httpStatus);
    }
}
