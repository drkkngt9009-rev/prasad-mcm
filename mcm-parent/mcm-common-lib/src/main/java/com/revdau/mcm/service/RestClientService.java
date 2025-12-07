package com.revdau.mcm.service;

import java.net.URI;
import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.RestTemplate;

import com.revdau.mcm.controller.constants.AppConstants;
import com.revdau.mcm.domain.cloud.ApiResponse;
import com.revdau.mcm.exceptions.CustomException;
import com.revdau.mcm.response.ErrorResponse;
import com.revdau.mcm.response.SuccessResponse;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
@RequiredArgsConstructor
public class RestClientService {

	@Autowired
	private RestTemplate restTemplate;

	private final ParameterizedTypeReference<Map<String, Object>> mapReference =  new ParameterizedTypeReference<>() {};
	
	public <T> ApiResponse<T> postRequest(String url, HttpHeaders headers, Map<String, Object> requestBody, Class<T> responseType) {
		ResponseEntity<T> response = null;
		try {
			HttpEntity<Map<String, Object>> entity = new HttpEntity<>(requestBody, headers);
			
			logEntry(HttpMethod.POST, url, headers, requestBody);
			response = restTemplate.exchange(url, HttpMethod.POST, entity, responseType);

			logResponse(HttpMethod.POST, url, response);
			return new ApiResponse<>(response.getBody(), null, response.getStatusCode(),null);

		}catch (HttpClientErrorException | HttpServerErrorException e) {
			logErrorResponse(HttpMethod.POST, url, e);
			ErrorResponse errorResponse = e.getResponseBodyAs(ErrorResponse.class);
			return new ApiResponse<>(null, e.getMessage(), e.getStatusCode(),errorResponse);
		} catch (Exception e) {
			logErrorResponse(HttpMethod.POST, url, e);
			log.error("Got some exception from  post API : " + url, e);
			return new ApiResponse<>(null, e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR,null);
		}
	}

	public <T> ApiResponse<T> postRequest(
			String url,
			HttpHeaders headers,
			Object requestBody,
			ParameterizedTypeReference<T> responseType) {

		try {
			HttpEntity<Object> entity = new HttpEntity<>(requestBody, headers);
			
			boolean logReqRes = true;
			if(url.contains("openid-connect/token/introspect")) {
				logReqRes = false;
			}
			
			if(logReqRes) {
				logEntry(HttpMethod.POST, url, headers, requestBody);
			}

			ResponseEntity<T> response = restTemplate.exchange(
					url,
					HttpMethod.POST,
					entity,
					responseType
			);

			if(logReqRes) {
				logResponse(HttpMethod.POST, url, response);
			}
			return new ApiResponse<>(response.getBody(), null, response.getStatusCode(), null);

		} catch (HttpClientErrorException | HttpServerErrorException e) {
			logErrorResponse(HttpMethod.POST, url, e);
			ErrorResponse errorResponse = e.getResponseBodyAs(ErrorResponse.class);
			return new ApiResponse<>(null, e.getMessage(), e.getStatusCode(), errorResponse);
		} catch (Exception e) {
			logErrorResponse(HttpMethod.POST, url, e);
			return new ApiResponse<>(null, e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR, null);
		}
	}


	public <T> ApiResponse<T> postRequest(String url, HttpHeaders headers, HttpEntity<?> entity, Class<T> responseType) {
		ResponseEntity<T> response = null;
		try {
			
			logEntry(HttpMethod.POST, url, headers, entity);
			response = restTemplate.exchange(url, HttpMethod.POST, entity, responseType);

			logResponse(HttpMethod.POST, url, response);
			return new ApiResponse<>(response.getBody(), null, response.getStatusCode(),null);

		}catch (HttpClientErrorException | HttpServerErrorException e) {
			logErrorResponse(HttpMethod.POST, url, e);
			ErrorResponse errorResponse = e.getResponseBodyAs(ErrorResponse.class);
			return new ApiResponse<>(null, e.getMessage(), e.getStatusCode(),errorResponse);
		} catch (Exception e) {
			logErrorResponse(HttpMethod.POST, url, e);
			return new ApiResponse<>(null, e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR,null);
		}
	}

	public <T> ApiResponse<T> putRequest(String url, HttpHeaders headers, HttpEntity<?> entity, ParameterizedTypeReference<T> typeReference) {
		ResponseEntity<T> response = null;
		try {
			logEntry(HttpMethod.PUT, url, headers, entity);
			response = restTemplate.exchange(url, HttpMethod.PUT, entity, typeReference);

			logResponse(HttpMethod.PUT, url, response);
			return new ApiResponse<>(response.getBody(), null, response.getStatusCode(), null);

		} catch (HttpClientErrorException | HttpServerErrorException e) {
			logErrorResponse(HttpMethod.PUT, url, e);
			ErrorResponse errorResponse = e.getResponseBodyAs(ErrorResponse.class);
			return new ApiResponse<>(null, e.getMessage(), e.getStatusCode(), errorResponse);
		} catch (Exception e) {
			logErrorResponse(HttpMethod.PUT, url, e);
			return new ApiResponse<>(null, e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR, null);
		}
	}


	public <T> ApiResponse<T> postRequest(String url, HttpHeaders headers, String requestBody, Class<T> responseType) {
		ResponseEntity<T> response = null;
		try {
			HttpEntity<String> entity = new HttpEntity<>(requestBody, headers);
			boolean logReqRes = true;
			if(url.contains("openid-connect/token/introspect")) {
				logReqRes = false;
			}
			if(logReqRes) {
				logEntry(HttpMethod.POST, url, headers, requestBody);
			}
			
			response = restTemplate.exchange(url, HttpMethod.POST, entity, responseType);

			if(logReqRes) {
				logResponse(HttpMethod.POST, url, response);
			}
			return new ApiResponse<>(response.getBody(), null, response.getStatusCode(),null);

		}catch (HttpClientErrorException | HttpServerErrorException e) {
			logErrorResponse(HttpMethod.POST, url, e);
			ErrorResponse errorResponse = new ErrorResponse(Instant.now().toString(), e.getResponseBodyAsString(), null, null, null, null);
			return new ApiResponse<>(null, e.getResponseBodyAsString(), e.getStatusCode(),errorResponse);
		} catch (Exception e) {
			logErrorResponse(HttpMethod.POST, url, e);
			return new ApiResponse<>(null, e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR, null);
		}
	}

	public <T> ApiResponse<T> getRequest(String url, HttpHeaders headers, Class<T> responseType) {
		ResponseEntity<T> response = null;
		try {
			
			logEntry(HttpMethod.GET, url, headers, null);
			HttpEntity<Void> entity = new HttpEntity<>(headers);
			
			response = restTemplate.exchange(URI.create(url), HttpMethod.GET, entity, responseType);
			logResponse(HttpMethod.GET, url, response);
			return new ApiResponse<>(response.getBody(), null, response.getStatusCode(),null);
		} catch (HttpClientErrorException | HttpServerErrorException e) {
			logErrorResponse(HttpMethod.GET, url, e);
			return new ApiResponse<>(null, e.getMessage(), e.getStatusCode(),e.getResponseBodyAs(ErrorResponse.class));
		} catch (Exception e) {
			logErrorResponse(HttpMethod.GET, url, e);
			return new ApiResponse<>(null, e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR,null);
		}
	}

	public <T> ApiResponse<T> getRequest(String url, HttpHeaders headers, ParameterizedTypeReference<T> typeReference) {
		ResponseEntity<T> response = null;
		try {
			logEntry(HttpMethod.GET, url, headers, null);
			HttpEntity<String> entity = new HttpEntity<>(headers);

			response = restTemplate.exchange(url, HttpMethod.GET, entity, typeReference);
			
			logResponse(HttpMethod.GET, url, response);
			return new ApiResponse<>(response.getBody(), null, response.getStatusCode(),null);
		} catch (HttpClientErrorException | HttpServerErrorException e) {
			logErrorResponse(HttpMethod.GET, url, e);
			log.error("Got Http error from  get API : {}, Response : {}" , url, e.getResponseBodyAsString());
			return new ApiResponse<>(null, e.getMessage(), e.getStatusCode(),e.getResponseBodyAs(ErrorResponse.class));
		} catch (Exception e) {
			logErrorResponse(HttpMethod.GET, url, e);
			return new ApiResponse<>(null, e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR,null);
		}
	}

	public <T> ApiResponse<T> putRequest(String url, HttpHeaders headers, String requestBody, Class<T> responseType) {
		ResponseEntity<T> response = null;
		try {
			headers.setContentType(MediaType.APPLICATION_JSON);
			HttpEntity<String> entity = new HttpEntity<>(requestBody, headers);
			
			logEntry(HttpMethod.PUT, url, headers, requestBody);
			
			response = restTemplate.exchange(url, HttpMethod.PUT, entity, responseType);
			logResponse(HttpMethod.PUT, url, response);
			
			return new ApiResponse<>(response.getBody(), null, response.getStatusCode(),null);
		} catch (HttpClientErrorException | HttpServerErrorException e) {
			logErrorResponse(HttpMethod.PUT, url, e);
			return new ApiResponse<>(null, e.getMessage(), e.getStatusCode(),null);
		} catch (Exception e) {
			logErrorResponse(HttpMethod.PUT, url, e);
			return new ApiResponse<>(null, e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR,null);
		}
	}

	public <T> ApiResponse<T> patchRequest(String url, HttpHeaders headers, Map<String, Object> requestBody, ParameterizedTypeReference<T> typeReference) {
		ResponseEntity<T> response = null;
		try {
			headers.setContentType(MediaType.APPLICATION_JSON);
			HttpEntity<Map<String, Object>> entity = new HttpEntity<>(requestBody, headers);
			
			logEntry(HttpMethod.PATCH, url, headers, requestBody);
			
			response = restTemplate.exchange(url, HttpMethod.PATCH, entity, typeReference);

			logResponse(HttpMethod.PATCH, url, response);
			return new ApiResponse<>(response.getBody(), null, response.getStatusCode(),null);
		} catch (HttpClientErrorException | HttpServerErrorException e) {
			logErrorResponse(HttpMethod.PATCH, url, e);
			return new ApiResponse<>(null, e.getMessage(), e.getStatusCode(),e.getResponseBodyAs(ErrorResponse.class));
		} catch (Exception e) {
			logErrorResponse(HttpMethod.PATCH, url, e);
			return new ApiResponse<>(null, e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR,null);
		}
	}

	public boolean deleteRequest(String url, HttpHeaders headers) {
		try {
			HttpEntity<String> entity = new HttpEntity<>(headers);
			
			logEntry(HttpMethod.DELETE, url, headers, null);

			ResponseEntity<SuccessResponse> response = restTemplate.exchange(url, HttpMethod.DELETE, entity, SuccessResponse.class);
			logResponse(HttpMethod.DELETE, url, response);

			return response.getBody().isSuccess();

		} catch (Exception e) {
			logErrorResponse(HttpMethod.DELETE, url, e);
			return false;
		}
	}

	public Map<String, Object> sendDeleteRequest(String url, HttpHeaders headers) {
		try {
			HttpEntity<String> entity = new HttpEntity<>(headers);

			logEntry(HttpMethod.DELETE, url, headers, null);

			Map<String, Object> apiResponse = null;
			//Bulk delete api giving string in response
			if(url.contains("bulkDelete")) {
				ResponseEntity<String> response = restTemplate.exchange(url, HttpMethod.DELETE, entity, String.class);
				apiResponse = new HashMap<>();
				apiResponse.put("success", true);
				apiResponse.put("message", response.getBody());
			} else {
				ResponseEntity<Map<String, Object>> response = restTemplate.exchange(url, HttpMethod.DELETE, entity, 
						mapReference);
				apiResponse = response.getBody();
			}
			logResponse(HttpMethod.DELETE, url, apiResponse);
			return apiResponse;

		} catch (HttpClientErrorException | HttpServerErrorException e) {
			Map<String, Object> responseBody = e.getResponseBodyAs(mapReference);
			logErrorResponse(HttpMethod.DELETE, url, e);
			return responseBody;
		} catch (Exception e) {
			logErrorResponse(HttpMethod.DELETE, url, e);
			throw new CustomException("Account deletion failed due to an exception : " + e.getMessage());
		}
	}
	
	public Map<String, Object> sendDeleteRequest(String url, String request, HttpHeaders headers) {
		try {
			HttpEntity<String> entity = new HttpEntity<>(request, headers);

			logEntry(HttpMethod.DELETE, url, headers, null);

			ResponseEntity<Map<String, Object>> response = restTemplate.exchange(url, HttpMethod.DELETE, entity, mapReference);
			logResponse(HttpMethod.DELETE, url, response);
			
			return response.getBody();
		} catch (HttpClientErrorException | HttpServerErrorException e) {
			Map<String, Object> responseBody = e.getResponseBodyAs(mapReference);
			logErrorResponse(HttpMethod.DELETE, url, e);
			return responseBody;
		} catch (Exception e) {
			logErrorResponse(HttpMethod.DELETE, url, e);
			throw new CustomException("Account deletion failed due to an exception : " + e.getMessage());
		}
	}
	
	public <T> ApiResponse<T> sendDeleteRequest(String url, HttpHeaders headers, ParameterizedTypeReference<T> typeReference) {
		try {
			HttpEntity<String> entity = new HttpEntity<>(headers);

			logEntry(HttpMethod.DELETE, url, headers, null);
			log.debug("sendDeleteRequest :: Calling delete API {} with headers : {}", url, headers.toString());

			ResponseEntity<T> response = restTemplate.exchange(url, HttpMethod.DELETE, entity, typeReference);
			logResponse(HttpMethod.DELETE, url, response);

			return new ApiResponse<>(response.getBody(), null, response.getStatusCode(), null);

		} catch (HttpClientErrorException | HttpServerErrorException e) {
			logErrorResponse(HttpMethod.DELETE, url, e);
			ErrorResponse errorResponse = null;
			try {
				errorResponse = e.getResponseBodyAs(ErrorResponse.class);
			} catch (Exception e2) {
				log.error("sendDeleteRequest :: exception e2 error : {}", e.getMessage(), e);
			}
			return new ApiResponse<>(null, e.getMessage(), e.getStatusCode(), errorResponse);
		} catch (Exception e) {
			logErrorResponse(HttpMethod.DELETE, url, e);
			return new ApiResponse<>(null, e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR, null);
		}
	}
	
	/**
	 * This method will return whole http response with response headers
	 * @param <T>
	 * @param url
	 * @param headers
	 * @param requestBody
	 * @param responseType
	 * @return
	 */
	public <T> ResponseEntity<T> postRequestWithResponseHeaders(
			String url,
			HttpHeaders headers,
			Object requestBody,
			ParameterizedTypeReference<T> responseType) {

		try {
			HttpEntity<Object> entity = new HttpEntity<>(requestBody, headers);
			
			logEntry(HttpMethod.POST, url, headers, requestBody);

			ResponseEntity<T> response = restTemplate.exchange(
					url,
					HttpMethod.POST,
					entity,
					responseType
			);

			logResponse(HttpMethod.POST, url, response);
			
			return response;

		} catch (HttpClientErrorException | HttpServerErrorException e) {
			logErrorResponse(HttpMethod.POST, url, e);
			 return ResponseEntity
			            .status(e.getStatusCode())
			            .headers(e.getResponseHeaders())
			            .body(null);
		} catch (Exception e) {
			logErrorResponse(HttpMethod.POST, url, e);
			 return ResponseEntity
			            .status(HttpStatus.INTERNAL_SERVER_ERROR)
			            .body(null);
		}
	}

	
	private void logEntry(HttpMethod httpMethod, String url, HttpHeaders headers, Object requestBody ) {
		log.debug("Calling {} API {} with headers : {}, body : {}", httpMethod, url, maskHeaders(headers), requestBody);
	}
	
	private void logResponse(HttpMethod httpMethod, String url, Object response ) {
		log.debug("Got success response from {} API : {}, response : {}", httpMethod, url, response);
	}
	
	private void logErrorResponse(HttpMethod httpMethod, String url, Exception e ) {
		log.error("Got error from  {} API : {}", httpMethod, url, e);
	}
	
	private String maskHeaders(HttpHeaders headers) {
		HttpHeaders maskedHeaders = new HttpHeaders();
	    headers.forEach((key, value) -> {
	        if (AppConstants.AUTH_HEADER.equalsIgnoreCase(key) || AppConstants.CUSTOM_AUTH_HEADER.equals(key)) {
	    		if(value != null  && !value.isEmpty() && StringUtils.isNotBlank(value.get(0))) {
	    			maskedHeaders.add(key, "*****"); // Masked
	    		}
	        } else {
	            maskedHeaders.put(key, value);
	        }
	    });
	    return maskedHeaders.toString();
	}
	
	public <T> ApiResponse<T> sendDeleteRequest(String url, HttpHeaders headers, Object requestBody,
		ParameterizedTypeReference<T> responseType) {

		try {
			HttpEntity<Object> entity = new HttpEntity<>(requestBody, headers);

			logEntry(HttpMethod.DELETE, url, headers, requestBody);

			ResponseEntity<T> response = restTemplate.exchange(url, HttpMethod.DELETE, entity,
				responseType);

			logResponse(HttpMethod.DELETE, url, response);

			return new ApiResponse<>(response.getBody(), null, response.getStatusCode(), null);

		} catch (HttpClientErrorException | HttpServerErrorException e) {
			logErrorResponse(HttpMethod.DELETE, url, e);
			ErrorResponse errorResponse = e.getResponseBodyAs(ErrorResponse.class);
			return new ApiResponse<>(null, e.getMessage(), e.getStatusCode(), errorResponse);
		} catch (Exception e) {
			logErrorResponse(HttpMethod.DELETE, url, e);
			return new ApiResponse<>(null, e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR, null);
		}
	}

}