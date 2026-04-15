package com.infy.project.smart_retail.exception;

import org.springframework.http.HttpStatus;

public class InventoryException extends HttpException {

    public InventoryException(String messageKey, String errorCode, HttpStatus httpStatus) {
        super(messageKey, errorCode, httpStatus);
    }
}
