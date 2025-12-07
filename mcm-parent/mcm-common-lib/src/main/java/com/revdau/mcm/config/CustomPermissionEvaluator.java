package com.revdau.mcm.config;


import java.io.Serializable;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

import org.keycloak.admin.client.Keycloak;
import org.keycloak.admin.client.resource.RoleResource;
import org.keycloak.representations.idm.RoleRepresentation;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.access.PermissionEvaluator;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;

import com.revdau.mcm.controller.constants.AppConstants;
import com.revdau.mcm.enums.AccessType;
import com.revdau.mcm.enums.PermissionType;
import com.revdau.mcm.service.CommonService;
import com.revdau.mcm.service.jwt.JwtService;
import com.revdau.mcm.service.jwt.KeycloakService;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;

@Component
@Log4j2
@RequiredArgsConstructor
public class CustomPermissionEvaluator implements PermissionEvaluator {

	private final JwtService jwtService;
	private final KeycloakService keycloakService;
	private final CommonService commonService;
	
	@Value("${keycloak.realm}")
	private String realm;
	
    private final HttpServletRequest request;

    private static final String BEARER = "Bearer ";
    private static final String AUTHORIZATION = "Authorization";

    @Override
    public boolean hasPermission(Authentication authentication, Object targetDomainObject, Object permission) {
        boolean allowed = false;
        try {
        	String token = request.getHeader(AUTHORIZATION).replace(BEARER, "");

        	String resourcePath = (String) targetDomainObject;
        	AccessType accessType =  AccessType.valueOf((String)permission);
        	
        	Map<PermissionType, String> permissionsMap = null;
     		
        	permissionsMap = getKeyCloakPermissions(token);
        	 
        	allowed = checkPermission(permissionsMap, resourcePath, accessType);

		} catch (Exception e) {
			log.error(String.format("Some exception occurred in checking permission for "
					+ "Resource : %s,  Permission : %s", targetDomainObject, permission), e );
		}
    	
       return allowed;
    }

	/**
	 * Checks whether the User is allowed to perform given operation
	 * @param permissionsMap
	 * @param resourcePath
	 * @param accessType
	 * @return
	 */
	private boolean checkPermission(Map<PermissionType, String> permissionsMap, String resourcePath, AccessType accessType) {
    	
    	PermissionType requiredPerm = AppConstants.PERMISSIONS_MAPPING.get(resourcePath);
    	List<String> allowedPerms = null;
    	boolean allowed = false;
    	
    	if(permissionsMap != null && permissionsMap.get(requiredPerm) != null) {
    		allowedPerms = Arrays.asList(permissionsMap.get(requiredPerm).split("-"));
    		allowed = allowedPerms.contains(accessType.name());
    	}
    	if(!allowed) {
    		log.warn("Access denied for resource with PermissionType : {}, accessType : {}, allowedPermissions : {}",
    				requiredPerm, accessType, allowedPerms);
    	}
    	return allowed;
	}
	
	/**
	 * Returns permission map for given User
	 * @param sessionInfo
	 * @param token
	 * @return
	 */
	private Map<PermissionType, String> getKeyCloakPermissions(String token) {
		Map<PermissionType, String> permissions = null;
		Keycloak keycloak = keycloakService.keyCloakInstance(token);
		Map tokenInfo = keycloakService.getTokenInfo(token);
		
		if(tokenInfo != null && tokenInfo.containsKey("realm_access")) {
			Map realmAccess = (Map) tokenInfo.get("realm_access");
			if(realmAccess.containsKey("roles")) {
				List<String> roles = (List<String>) realmAccess.get("roles");
				
				if(!roles.isEmpty()) {
					roles.removeIf(r -> !r.startsWith(AppConstants.ROLE_PREFIX_MCN));
				}
				String roleName = roles.isEmpty() ? null : roles.get(0);
				RoleResource roleResource = keycloak.realm(realm).roles().get(roleName);
				
				RoleRepresentation rr = roleResource.toRepresentation();
				permissions = commonService.getRolePermissions(keycloak, rr);
			}
		}
		return permissions;
	}

	@Override
	public boolean hasPermission(Authentication authentication, Serializable targetId, String targetType,
			Object permission) {
		// This method can be used for more complex scenarios where you have a target ID
		// and type
		log.error("Please use other method for permission check");
		return false;
	}
}
