package com.infy.project.smart_retail.exception;

import org.springframework.http.HttpStatus;

public class IssueException extends HttpException {
    public IssueException(String messageKey, String errorCode, HttpStatus httpStatus) {
        super(messageKey, errorCode, httpStatus);
    }
}
