package com.revdau.mcm.controller.dto;

import java.io.Serializable;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data @AllArgsConstructor
public class ErrorResponseWrapper implements Serializable {
    
	private static final long serialVersionUID = 1L;
	
	
	private ErrorResponse errorResponse;
	
	public static ErrorResponseWrapper populateErrorResponse(String code, String message) {
		ErrorResponse errorResponse = new ErrorResponse(code, message);
		return new ErrorResponseWrapper(errorResponse);
	}

}
