package com.revdau.mcm.exceptions;

import org.springframework.http.HttpStatusCode;

public class ApiException extends RuntimeException{
    private final HttpStatusCode httpStatusCode;

    public ApiException(String message, HttpStatusCode statusCode) {
        super(message);
        this.httpStatusCode = statusCode;
    }

    public int getStatusCode() {
        return httpStatusCode.value();
    }
}
