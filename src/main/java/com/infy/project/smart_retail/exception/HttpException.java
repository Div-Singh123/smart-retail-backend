package com.infy.project.smart_retail.exception;

import org.springframework.http.HttpStatus;

public class HttpException extends RuntimeException {
    private final String errorCode;
    private final HttpStatus httpStatus;
    private final String messageKey;

    public HttpException(String messageKey, String errorCode, HttpStatus httpStatus) {
        super();
        this.messageKey = messageKey;
        this.errorCode = errorCode;
        this.httpStatus = httpStatus;
    }

    public String getErrorCode() { return errorCode; }
    public HttpStatus getHttpStatus() { return httpStatus; }
    public String getMessageKey() { return messageKey; }
}
