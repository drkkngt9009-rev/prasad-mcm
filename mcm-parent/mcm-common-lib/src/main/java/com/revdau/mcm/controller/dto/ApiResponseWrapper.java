package com.revdau.mcm.controller.dto;

import java.io.Serializable;

import org.apache.commons.lang3.StringUtils;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonMappingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data @Builder @AllArgsConstructor @NoArgsConstructor
@JsonInclude(Include.NON_NULL)
public class ApiResponseWrapper<T> implements Serializable{
	
	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;

	/**
	 * The Response object
	 */
	private T data;
	
	/**
	 * Error response details
	 */
	private ErrorResponse errorResponse;
	
	/**
	 * This method wraps the response into APIResponseWrapper
	 * @param data
	 * @param errorCode
	 * @param errorMessage 
	 * @return
	 */
	public static <T> ApiResponseWrapper<T> populateResponse(T data, String errorCode, String errorMessage) {
		ErrorResponse errorResponse = null;
		if(StringUtils.isNotBlank(errorCode) || StringUtils.isNotBlank(errorMessage)) {
			errorResponse = ErrorResponse.builder().code(errorCode).message(errorMessage).build();
		}
		return new ApiResponseWrapper<T>(data, errorResponse);
		
	}
	
	/**
	 * Populate response without error details
	 * @param <T>
	 * @param data
	 * @return
	 */
	public static <T> ResponseEntity<ApiResponseWrapper<T>> populateHttpResponse(T data) {
		return populateHttpResponse(data, null, null, HttpStatus.OK);
		
	}
	
	/**
	 * Creates HTTP response with 200 status
	 * @param data
	 * @param errorCode
	 * @param errorMessage
	 * @return
	 */
	public static <T> ResponseEntity<ApiResponseWrapper<T>> populateHttpResponse(T data, String errorCode, String errorMessage) {
		return populateHttpResponse(data, errorCode, errorMessage, HttpStatus.OK);
		
	}
	
	/**
	 * To generate HTTP response with error and 200 http status code
	 * @param errorCode
	 * @param errorMessage
	 * @return
	 */
	public static <T> ResponseEntity<ApiResponseWrapper<T>> populateHttpErrorResponse(String errorCode, String errorMessage) {
		return populateHttpResponse(null, errorCode, errorMessage, HttpStatus.OK);
		
	}
	
	/**
	 * To generate HTTP response with error and specific http status code
	 * @param <T>
	 * @param errorCode
	 * @param errorMessage
	 * @param httpStatus
	 * @return
	 */
	public static <T> ResponseEntity<ApiResponseWrapper<T>> populateHttpErrorResponse(String errorCode, String errorMessage, 
			HttpStatus httpStatus) {
		return populateHttpResponse(null, errorCode, errorMessage, httpStatus);
		
	}
	
	/**
	 * Creates HTTPResponse with given HTTP status code 
	 * @param data
	 * @param errorCode
	 * @param errorMessage
	 * @param httpStatus
	 * @return
	 */
	public static <T> ResponseEntity<ApiResponseWrapper<T>> populateHttpResponse(T data, String errorCode, String errorMessage, 
			HttpStatus httpStatus) {
		ErrorResponse errorResponse = null;
		if(StringUtils.isNotBlank(errorCode) || StringUtils.isNotBlank(errorMessage)) {
			errorResponse = ErrorResponse.builder().code(errorCode).message(errorMessage).build();
		}
		
		ApiResponseWrapper<T> apiResponse = new ApiResponseWrapper<T>(data, errorResponse);
		return new ResponseEntity<>(apiResponse, httpStatus);
	}
	
	public static <T> ApiResponseWrapper<T> deserialize(String jsonStr, ObjectMapper objectMapper) throws JsonProcessingException {
		TypeReference<ApiResponseWrapper<T>> typeRef = new TypeReference<ApiResponseWrapper<T>>() {};
		return objectMapper.readValue(jsonStr, typeRef);
	}
}
