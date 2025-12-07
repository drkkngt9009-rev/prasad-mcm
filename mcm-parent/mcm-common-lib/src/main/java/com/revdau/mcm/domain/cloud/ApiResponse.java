package com.revdau.mcm.domain.cloud;

import org.apache.commons.lang3.StringUtils;
import org.springframework.http.HttpStatusCode;

import com.revdau.mcm.response.ErrorResponse;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

@Data
@AllArgsConstructor
@NoArgsConstructor
@SuperBuilder
public class ApiResponse <T> {
    private T data;
    /**
     * Added to hold the status code from backend api call
     */

    private String errorMessage;
    private HttpStatusCode httpStatusCode;

    private ErrorResponse errorResponse;
    
    public boolean matchesError(String message) {
    	return StringUtils.containsIgnoreCase(errorResponse.getMessage(), message);
    }
}
