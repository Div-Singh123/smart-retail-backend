package com.infy.project.smart_retail.exception;

import org.springframework.http.HttpStatus;

public class WareHouseException extends HttpException {
    public WareHouseException(String messageKey, String errorCode, HttpStatus httpStatus) {
        super(messageKey, errorCode, httpStatus);
    }
}
