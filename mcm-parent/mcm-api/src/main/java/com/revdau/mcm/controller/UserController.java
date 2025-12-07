package com.revdau.mcm.controller;


import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.revdau.mcm.controller.AbstractCrudController;
import com.revdau.mcm.controller.constants.AppConstants;
import com.revdau.mcm.controller.dto.ApiResponseWrapper;
import com.revdau.mcm.controller.dto.ErrorResponseWrapper;
import com.revdau.mcm.controller.dto.UserSessionInfo;
import com.revdau.mcm.controller.dto.UsersRequest;
import com.revdau.mcm.controller.dto.UsersUpdateRequest;
import com.revdau.mcm.domain.User;
import com.revdau.mcm.exceptions.CustomException;
import com.revdau.mcm.service.EmailConfigService;
import com.revdau.mcm.service.UserService;
import com.revdau.mcm.service.jwt.JwtService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@RestController
@RequestMapping("/user")
@ApiResponse(responseCode = "401", content = @Content(schema = @Schema(implementation = ErrorResponseWrapper.class)))
@ApiResponse(responseCode = "404", content = @Content(schema = @Schema(implementation = ErrorResponseWrapper.class)))
@ApiResponse(responseCode = "500", content = @Content(schema = @Schema(implementation = ErrorResponseWrapper.class)))
public class UserController implements AbstractCrudController<UsersRequest, User> {

	Logger log = LoggerFactory.getLogger(UserController.class);

	@Autowired
	private JwtService jwtService;

	private final EmailConfigService emailConfigService;
	private final UserService service;

	@Value("${server.port}")
	private String serverPort;

	private static final String BEARER = "Bearer ";
	private static final String BAD_REQUEST = "BAD_REQUEST";

	@PreAuthorize("hasPermission('/user', 'R')")
	public ResponseEntity<ApiResponseWrapper<Iterable<User>>> getAll(String authorization) {
		String token = authorization.replace(BEARER, "");
		UserSessionInfo sessionInfo = jwtService.getSessionInfo(token);
		log.info("/all method called for users with sub : {}", sessionInfo.getTenantId());
		
		
		Iterable<User> user = service.getAllBySub(sessionInfo.getTenantId(), token);
		return ApiResponseWrapper.populateHttpResponse(user);

	}

	@PreAuthorize("hasPermission('/user', 'R')")
	public ResponseEntity<ApiResponseWrapper<User>> getById(String id, String authorization) {
		log.info("/id method called with id : {}", id);
		String token = authorization.replace( BEARER, "");
		UserSessionInfo sessionInfo = jwtService.getSessionInfo(token);

		Optional<User> optionalEntity = service.getByIdAndSubscription(id, sessionInfo.getTenantId(), token);
		return optionalEntity.map(ApiResponseWrapper::populateHttpResponse)
				.orElseGet(() -> ApiResponseWrapper.populateHttpErrorResponse(AppConstants.ERROR_DATA_NOT_FOUND, "Records not found"));
	}

	@PreAuthorize("hasPermission('/user', 'W')")
	public ResponseEntity<ApiResponseWrapper<User>> create(UsersRequest requestDto, String authorization) {
		log.debug("/Create method called for User with email : {}" , requestDto.getEmail());
		String token = authorization.replace( BEARER, "");
		UserSessionInfo sessionInfo =  jwtService.getSessionInfo(token);

		if (service.existsByEmail(requestDto.getEmail())){
			return ApiResponseWrapper.populateHttpErrorResponse(BAD_REQUEST, "User is already present with email : "+requestDto.getEmail(), HttpStatus.BAD_REQUEST);
		}
		String tenantId = "set this tenant id";

		User user = service.createUser(requestDto, token, tenantId, sessionInfo);
		
		log.debug("User {} created with id {} : " , user.getEmail(), user.getId());

		emailConfigService.checkAndSendEmailVerification(user.getEmail());

		return ApiResponseWrapper.populateHttpResponse(user);
	}

	@Operation(summary = "Update")
	@ApiResponse(responseCode = "200")
	@PutMapping(path = "/{id}")
	@PreAuthorize("hasPermission('/user', 'U')")
	public ResponseEntity<ApiResponseWrapper<User>> update(@PathVariable(name="id") String id, @Valid @RequestBody UsersUpdateRequest entity,
														   @RequestHeader(required = true, name = "Authorization") String authorization){
		log.info("/Update method called for Subscription with id : {}" , id);
		String token = authorization.replace(BEARER, "");
		UserSessionInfo sessionInfo = jwtService.getSessionInfo(token);

		User updated = service.updateUser(id, entity, token, sessionInfo);
		return ApiResponseWrapper.populateHttpResponse(updated);
	}

	@PreAuthorize("hasPermission('/user', 'D')")
	public ResponseEntity<Void> delete(String id, String authorization) {
		log.info("delete method called for Resource with id: {}" , id);
		
		String token = authorization.replace(BEARER, "");
		UserSessionInfo sessionInfo = jwtService.getSessionInfo(token);

		if (!service.existById(id, token)) {
			return new ResponseEntity<>(HttpStatus.NOT_FOUND);
		}
		String deletedUserEmail = service.delete(id, token);
		if (deletedUserEmail.contains("@")){
			log.info("Deleted user email : {}",deletedUserEmail);
			log.info("Deleting users email identity from SES");
			emailConfigService.deleteEmailIdentity(deletedUserEmail);
		}
		return new ResponseEntity<>(HttpStatus.OK);
	}

	/**
	 * @deprecated
	 */

	@Override
	@Deprecated(since = "")
	@PutMapping(path = "/donouse")
	public ResponseEntity<ApiResponseWrapper<User>> update(String id, UsersRequest entity, String authorization) {
		throw new CustomException("Invalid API.");
	}
	
}
