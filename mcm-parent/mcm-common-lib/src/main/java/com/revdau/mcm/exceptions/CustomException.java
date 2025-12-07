package com.revdau.mcm.exceptions;

import org.springframework.http.HttpStatusCode;

import com.revdau.mcm.controller.constants.AppConstants;

public class CustomException extends RuntimeException{
    /**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	
	private final HttpStatusCode httpStatusCode;
    private String errorCode;

    public CustomException(String message) {
        super(message);
        this.httpStatusCode = HttpStatusCode.valueOf(500);
        this.errorCode = AppConstants.ERROR_INTERNAL_SERVER;
    }
    
    public CustomException(String message, HttpStatusCode statusCode, String errorCode) {
        super(message);
        this.httpStatusCode = statusCode;
        this.errorCode = errorCode;
    }

    public String getErrorCode() {
    	return this.errorCode;
    }
    
    public int getStatusCode() {
        return httpStatusCode.value();
    }
}
