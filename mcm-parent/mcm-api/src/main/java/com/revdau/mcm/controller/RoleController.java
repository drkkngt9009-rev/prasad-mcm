package com.revdau.mcm.controller;

import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.revdau.mcm.controller.AbstractCrudController;
import com.revdau.mcm.controller.constants.AppConstants;
import com.revdau.mcm.controller.dto.ApiResponseWrapper;
import com.revdau.mcm.controller.dto.ErrorResponseWrapper;
import com.revdau.mcm.controller.dto.RoleRequest;
import com.revdau.mcm.controller.dto.UserSessionInfo;
import com.revdau.mcm.domain.Role;
import com.revdau.mcm.enums.RecordPermission;
import com.revdau.mcm.service.RoleService;
import com.revdau.mcm.service.jwt.JwtService;

import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/role")
@ApiResponse(responseCode = "401", content = @Content(schema = @Schema(implementation = ErrorResponseWrapper.class)))
@ApiResponse(responseCode = "404", content = @Content(schema = @Schema(implementation = ErrorResponseWrapper.class)))
@ApiResponse(responseCode = "500", content = @Content(schema = @Schema(implementation = ErrorResponseWrapper.class)))
@RequiredArgsConstructor
public class RoleController implements AbstractCrudController<RoleRequest, Role> {

    Logger log = LoggerFactory.getLogger(RoleController.class);

    private final JwtService jwtService;
    
    private final RoleService service;

    private static final String BEARER = "Bearer ";

    @PreAuthorize("hasPermission('/role', 'R')")
    public ResponseEntity<ApiResponseWrapper<Iterable<Role>>> getAll(String authorization) {
        log.info("/all method called for Role");
        String token = authorization.replace(BEARER, "");

        String tenantId = "set tenantId";
        return ApiResponseWrapper.populateHttpResponse(service.getAllBySubscription(tenantId, token));
    }

    @PreAuthorize("hasPermission('/role', 'R')")
    public ResponseEntity<ApiResponseWrapper<Role>> getById(String id, String authorization) {
        log.info("/id method called with id : {}" , id);

        String token = authorization.replace(BEARER, "");

        String tenantId = "set tenantId";
        Optional<Role> optionalRole = service.getById(id, tenantId, token);
                return optionalRole.map(ApiResponseWrapper::populateHttpResponse)
                .orElseGet(() -> ApiResponseWrapper.populateHttpErrorResponse(AppConstants.ERROR_DATA_NOT_FOUND, "Records not found"));
    }


    @PreAuthorize("hasPermission('/role', 'W')")
    public ResponseEntity<ApiResponseWrapper<Role>> create(@RequestBody RoleRequest requestDto, String authorization) {

    	String token = authorization.replace(BEARER, "");
        log.debug("Create method called for Role with name : {}" , requestDto.getName());
        UserSessionInfo sessionInfo = jwtService.getSessionInfo(token);

        Role entity = service.create(requestDto, sessionInfo.getUserName(), sessionInfo.getTenantId(), token, RecordPermission.UPDATABLE_DELETABLE);

        log.debug("Role created with role id : {}" , entity.getId());
        return ApiResponseWrapper.populateHttpResponse(entity);
    }

    @PreAuthorize("hasPermission('/role', 'U')")
    public ResponseEntity<ApiResponseWrapper<Role>> update(String id, RoleRequest entity, String authorization) {
        log.info("/Update method called for Role with id : {}" , id);

        String token = authorization.replace(BEARER, "");
        UserSessionInfo sessionInfo = jwtService.getSessionInfo(token);

        Role updatedRole = service.update(id, entity, sessionInfo, token);
        
        return ApiResponseWrapper.populateHttpResponse(updatedRole);
    }

    @PreAuthorize("hasPermission('/role', 'D')")
    public ResponseEntity<Void> delete(String id, String authorization) {

        log.info("/delete method called for Resource with id : {}" , id);
        String token = authorization.replace(BEARER, "");
        
        service.delete(id, token);
        return new ResponseEntity<>(HttpStatus.OK);
    }

}
