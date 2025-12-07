package com.revdau.mcm.controller.dto;

import java.io.Serializable;
import java.util.Map;

import com.revdau.mcm.enums.PermissionType;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data @AllArgsConstructor @NoArgsConstructor  @Builder
public class UserSessionInfo implements Serializable {
    
	private static final long serialVersionUID = 1L;
	
	private String sessionId;
	
	private String tenantId;
    
	/**
	 * Generally email id of the logged in user
	 */
	private String userName;

	/**
	 * This will store the permissions by subscriptionId
	 */
	private Map<PermissionType, String> permissionsMap;

	private String lastLoggedIn;
}
