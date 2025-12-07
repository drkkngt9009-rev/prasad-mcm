package com.revdau.mcm.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.apache.commons.lang3.StringUtils;
import org.keycloak.admin.client.Keycloak;
import org.keycloak.admin.client.resource.RealmResource;
import org.keycloak.admin.client.resource.RoleResource;
import org.keycloak.representations.idm.RoleRepresentation;
import org.keycloak.representations.idm.UserRepresentation;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.revdau.mcm.controller.constants.AppConstants;
import com.revdau.mcm.controller.dto.CommonUtils;
import com.revdau.mcm.controller.dto.RoleRequest;
import com.revdau.mcm.controller.dto.UserSessionInfo;
import com.revdau.mcm.domain.Role;
import com.revdau.mcm.domain.User;
import com.revdau.mcm.enums.RecordPermission;
import com.revdau.mcm.exceptions.AccessDeniedException;
import com.revdau.mcm.service.CommonService;
import com.revdau.mcm.service.jwt.KeycloakService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class RoleService {

	private final KeycloakService keycloakService;
	private final CommonService commonService;
    
    @Value("${keycloak.realm}")
	private String realm;

    public Iterable<Role> getAllBySubscription(String tenantId, String token) {
    	List<Role> roles = null;

		roles = new ArrayList<>();
		
		Keycloak keycloak = keycloakService.keyCloakInstance(token);
		RealmResource realmResource = keycloak.realm(realm);
		
		List<RoleRepresentation> realmRoles =  realmResource.roles().list();
		
		realmRoles.removeIf(role -> !role.getName().startsWith(AppConstants.ROLE_PREFIX_MCN));

		for (RoleRepresentation rr : realmRoles) {
			Role role = commonService.convertKeycloakRole(keycloak, tenantId, List.of(rr));
			if (role == null) {
				continue;
			}

			RoleResource roleResource = realmResource.roles().get(rr.getName());

			// Fetch all users assigned to the role
			List<UserRepresentation> urs = roleResource.getUserMembers();
			urs.removeIf(ur -> !tenantId.equals(keycloakService.getCustomAttribute(ur, AppConstants.TENANT_ID_KEY)));
			
			List<User> users = urs.stream()
		            .map(ur -> commonService.convertKeyCloakUser(keycloak, ur, tenantId, keycloakService))
		            .toList();

			role.setUsers(users);
			roles.add(role);
		}
		
    	return roles;
    }

	public void delete(String id, String token) {
		Keycloak keycloak = keycloakService.keyCloakInstance(token);
		
		RoleRepresentation rr = keycloak.realm(realm).rolesById().getRole(id);
		
		if(AppConstants.DEFAULT_MCN_ROLES.contains(rr.getName())) {
			throw new AccessDeniedException(AppConstants.ERROR_RECORD_NOT_DELETABLE);
		}
		
		keycloakService.deleteRealmRoleById(keycloak, id);
	}

    public Optional<Role> getById(String id, String tenantId, String token) {
		Role role = getKeyClockRoleById(id, tenantId, token);
		return Optional.of(role);
    }
    
    public Role create(RoleRequest requestDto, String createdBy, String tenantId, String token, RecordPermission recordPerm) {
    	Keycloak keycloak = null;
		if(StringUtils.isNotBlank(token)) {
			keycloak = keycloakService.keyCloakInstance(token);
		} else {
			keycloak = keycloakService.keyCloakInstance();
		}
		
		String roleName = AppConstants.ROLE_PREFIX_MCN + requestDto.getName();
		
		RoleRepresentation newRole =  keycloakService.createNewRealmRole(keycloak, roleName, requestDto.getDescription(), 
			CommonUtils.mapToKeycloakPermissions(requestDto.getPermissions()));
		
		return commonService.convertKeycloakRole(keycloak, tenantId, List.of(newRole));
    }

    public Role update(String id, RoleRequest entity, UserSessionInfo sessionInfo, String token) {
		Keycloak keycloak = keycloakService.keyCloakInstance(token);
		RealmResource realmResource = keycloak.realm(realm);
		
		RoleRepresentation rr = realmResource.rolesById().getRole(id);
		RoleResource roleResource =  realmResource.roles().get(rr.getName());
		
		if(AppConstants.DEFAULT_MCN_ROLES.contains(rr.getName())) {
			throw new AccessDeniedException(AppConstants.ERROR_RECORD_NOT_UPDATABLE);
		}
		
		rr.setDescription(entity.getDescription());
		rr.setAttributes(CommonUtils.mapToKeycloakPermissions(entity.getPermissions()));
		
		roleResource.update(rr);
		return commonService.convertKeycloakRole(keycloak, sessionInfo.getTenantId(), List.of(rr));
    }
    
	public Role getKeyClockRoleById(String id, String tenantId, String token) {
		Role role = null;
		try {
			Keycloak keycloak = keycloakService.keyCloakInstance(token);
			RealmResource realmResource = keycloak.realm(realm);

			RoleRepresentation rr = realmResource.rolesById().getRole(id);
			role = commonService.convertKeycloakRole(keycloak, tenantId, List.of(rr));
		} catch (Exception e) {
			log.error("Exception occurred in getting keycloak role for id : {}", id, e);
		}
		return role;
	}
}
