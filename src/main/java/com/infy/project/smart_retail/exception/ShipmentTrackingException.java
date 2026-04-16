package com.infy.project.smart_retail.exception;



import org.springframework.http.HttpStatus;

public class ShipmentTrackingException extends HttpException {

    public ShipmentTrackingException(String messageKey, String errorCode, HttpStatus httpStatus) {
        super(messageKey, errorCode, httpStatus);
    }
}
