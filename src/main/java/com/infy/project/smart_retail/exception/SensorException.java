package com.infy.project.smart_retail.exception;

import org.springframework.http.HttpStatus;

public class SensorException extends HttpException {
    public SensorException(String messageKey, String errorCode, HttpStatus httpStatus) {
        super(messageKey, errorCode, httpStatus);
    }
}
