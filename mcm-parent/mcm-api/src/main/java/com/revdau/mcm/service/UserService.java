package com.revdau.mcm.service;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.apache.commons.lang3.StringUtils;
import org.keycloak.admin.client.Keycloak;
import org.keycloak.admin.client.resource.RealmResource;
import org.keycloak.admin.client.resource.UserResource;
import org.keycloak.representations.idm.RoleRepresentation;
import org.keycloak.representations.idm.UserRepresentation;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Service;

import com.revdau.mcm.controller.constants.AppConstants;
import com.revdau.mcm.controller.dto.CommonUtils;
import com.revdau.mcm.controller.dto.UserSessionInfo;
import com.revdau.mcm.controller.dto.UsersRequest;
import com.revdau.mcm.controller.dto.UsersUpdateRequest;
import com.revdau.mcm.domain.User;
import com.revdau.mcm.enums.PermissionType;
import com.revdau.mcm.enums.UserType;
import com.revdau.mcm.exceptions.CustomException;
import com.revdau.mcm.exceptions.NotFoundException;
import com.revdau.mcm.service.CommonService;
import com.revdau.mcm.service.jwt.KeycloakService;

import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;

@Service
@Log4j2
@RequiredArgsConstructor
public class UserService {

    @Value("${o2c.auth_url}")
    private String o2cOathUrl;
    
    @Value("${o2c.subscriptionName:tata}")
    private String subscriptionName;

    @Value("${keycloak.admin.username}")
    private String keyCloakAdminUsername;
    
    @Value("${keycloak.admin.password}")
    private String keyCloakAdminPassword;
    
    @Value("${keycloak.realm}")
	private String realm;
    
    @Value("${server.port}")
	private String serverPort;
    
    private final KeycloakService keycloakService;
    private final CommonService commonService;

    private static final String READ_ONLY_ACCESS = "Read Only Access";
    private static final String FULL_ACCESS = "Full Access";


    public Iterable<User> getAllBySub(String tenantId, String token) {
		List<User> users = new ArrayList<>();
		
		Keycloak keycloak = keycloakService.keyCloakInstance(token);
		List<UserRepresentation> userRepresentations = keycloakService.getUsersBySubscription(keycloak, tenantId);
		
		for(UserRepresentation userRepresentation : userRepresentations) {
			users.add(commonService.convertKeyCloakUser(keycloak, userRepresentation, tenantId, keycloakService));
		}
		return users;
    }
    
    public long countUsersBySub(String tenantId, String token) {
		Keycloak keycloak = null;
		if(StringUtils.isBlank(token)) {
			keycloak = keycloakService.keyCloakInstance(keyCloakAdminUsername, keyCloakAdminPassword);
		} else {
			keycloak = keycloakService.keyCloakInstance(token);	
		}
		
		List<UserRepresentation> userRepresentations = keycloakService.getUsersBySubscription(keycloak, tenantId);
		
		return userRepresentations.size();
    }
    
    public Optional<User> getByIdAndSubscription(String id, String tenantId, String token) {
		Keycloak keycloak = keycloakService.keyCloakInstance(token);
		UserRepresentation ur = keycloakService.getUserById(keycloak, id);
		if(ur == null) {
			throw new NotFoundException("User not found with id : " + id);
		}
		User user = commonService.convertKeyCloakUser(keycloak, ur, tenantId, keycloakService);
		return Optional.of(user);
    }

    public Optional<User> getByEmail(String email) {
		Keycloak keycloak = keycloakService.keyCloakInstance(keyCloakAdminUsername, keyCloakAdminPassword);
		
		UserRepresentation ur = keycloakService.getUserByEmail(keycloak, email);
		User user = null;
		if(ur != null) {
			user = commonService.convertKeyCloakUser(keycloak, ur, keycloakService.getCustomAttribute(ur, AppConstants.TENANT_ID_KEY), keycloakService);
		}
		return user != null ? Optional.of(user) : Optional.empty() ;
    }

    public boolean existsByIdAndSubscriptions(String id, String token) {
		Keycloak keycloak = keycloakService.keyCloakInstance(token);
		UserRepresentation ur = keycloakService.getUserById(keycloak, id);
		return ur != null;
    }
    
    public User createUser(UsersRequest request, String token, String tenantId, UserSessionInfo sessionInfo) {
		Keycloak keycloak = keycloakService.keyCloakInstance(token);
		RealmResource realmResource = keycloak.realm(realm);

        RoleRepresentation role = keycloakService.findRoleById(realmResource, request.getRoleId());
        if (role==null){
            throw new CustomException("Role not found with ID : "+request.getRoleId(), HttpStatusCode.valueOf(404),AppConstants.ERROR_DATA_NOT_FOUND);
        }
		UserResource userResource = keycloakService.registerUser(request, keycloak, tenantId, UserType.DEFAULT
				, sessionInfo.getUserName());
		
		boolean roleAssignment = keycloakService.assignRealmRolesToUser(userResource, List.of(role));
		log.debug("Role : {} assignment to user : {} is successful : {}",role.getName(), request.getEmail(), roleAssignment);
		
		List<String> newRoles = getRealMgmtRoles(role);
        keycloakService.assignRealmMgmtRoles(userResource, keycloak, newRoles);
        
        return commonService.convertKeyCloakUser(keycloak, userResource.toRepresentation(), tenantId, keycloakService);
    }

    public User updateUser(String userId, UsersUpdateRequest request, String token, UserSessionInfo sessionInfo) {
		Keycloak keycloak = keycloakService.keyCloakInstance(token);
		RealmResource realmResource = keycloak.realm(realm);

        UserRepresentation ur = keycloakService.updateUser(userId, request, keycloak, sessionInfo.getUserName());
		UserResource userResource = realmResource.users().get(ur.getId());
		
		List<RoleRepresentation> roles = keycloakService.findRolesByUser(keycloak, ur);

		boolean roleChanged =  roles.stream()
				  .filter(role -> role.getId().equals(request.getRoleId()))
				  .findAny()
				  .orElse(null) == null;
		
		if(roleChanged) {
			RoleRepresentation changedRole = keycloakService.findRoleById(realmResource, request.getRoleId());
			keycloakService.unAssignRealmRolesToUser(userResource);
			keycloakService.assignRealmRolesToUser(userResource, List.of(changedRole));
			
			//Realm mgmt roles
			keycloakService.unAssignRealmMgmtRoles(userResource, keycloak);
			
			List<String> newRoles = getRealMgmtRoles(changedRole);
            keycloakService.assignRealmMgmtRoles(userResource, keycloak, newRoles);
		}
        return commonService.convertKeyCloakUser(keycloak, userResource.toRepresentation(), sessionInfo.getTenantId(), keycloakService);
    }

    public User updateMyAccount(User user, UsersUpdateRequest request, UserSessionInfo sessionInfo) {
		Keycloak keycloak = keycloakService.keyCloakInstance(keyCloakAdminUsername, keyCloakAdminPassword);
		RealmResource realmResource = keycloak.realm(realm);    		
		
		UserRepresentation ur = keycloakService.updateUser(user.getId(), request, keycloak, sessionInfo.getUserName());
		UserResource userResource = realmResource.users().get(ur.getId());
		
        return commonService.convertKeyCloakUser(keycloak, userResource.toRepresentation(), sessionInfo.getTenantId(), keycloakService);
    }

    public void updateLastLoggedIn(User user) {
		 updateLastLoggedInKeycloak(user);
    }
    
    public String delete(String id, String token) {
        return deleteKeyClockUser(id, token);
    }
    
    public String deleteKeyClockUser(String id, String token) {
    	Keycloak keycloak = keycloakService.keyCloakInstance(token);
    	
    	UserResource userResource = keycloak.realm(realm).users().get(id);
    	UserRepresentation ur = userResource.toRepresentation();
    	
    	Map<String, List<String>> userAttributes = ur.getAttributes();
    	if(userAttributes.containsKey(AppConstants.RECORD_TYPE_KEY)) {
			String recordType = userAttributes.get(AppConstants.RECORD_TYPE_KEY).get(0);
			
			commonService.checkDeletePermission(recordType);
		}
    	userResource.remove();//Delete user
        return ur.getEmail();
    }

    public boolean existById(String id, String token) {
		Keycloak keycloak = keycloakService.keyCloakInstance(token);
		UserRepresentation ur = keycloakService.getUserById(keycloak, id);
		return ur != null;
    }

    public Optional<User> getById(String id, String tenantId, String token) {
		Keycloak keycloak = keycloakService.keyCloakInstance(token);
		
		UserRepresentation ur = keycloakService.getUserById(keycloak, id);
		User user = commonService.convertKeyCloakUser(keycloak, ur, tenantId, keycloakService);
		return Optional.of(user);
    }

    /**
     * @deprecated
     */


    // refreshes the user attributes, if present more than one it will set last from them
    /**
     *
     * @param userEmail
     * @param userResource
     * @param ur
     */
    public void refreshUserInKeycloak(String userEmail,  UserResource userResource, UserRepresentation ur){
        log.info("refreshUserInKeycloak :: entering for user email : {}", userEmail);

        try{

            //all attributes of user
            Map<String, List<String>> userAttributes = ur.getAttributes();

            boolean isMultiValued = false;
            //iterate attributes
            for (String attribute  : userAttributes.keySet()){

                //values associated with attribute
                List<String> attributeValues = userAttributes.get(attribute);

                if (attributeValues == null){
                    log.debug("refreshUserInKeycloak :: Attribute values found null for attribute {}", attribute);
                    continue;
                }

                //if values are more than one then last value in keycloak will be newest so take last value from list
                if (attributeValues.size()>1){
                    log.debug("refreshUserInKeycloak :: Attribute : {} found more than one value, values : {}", attribute,attributeValues);

                    attributeValues = new ArrayList<>(List.of(attributeValues.getLast()));

                    isMultiValued = true;
                }

                userAttributes.put(attribute, attributeValues);
            }

            if (isMultiValued) {
                log.debug("refreshUserInKeycloak :: multivalued found, going to refresh user in keycloak");
                userResource.update(ur);
            } else {
                log.debug("refreshUserInKeycloak :: multivalued not found, skipping to refresh user in keycloak");
            }

        } catch (Exception e) {
            log.error("refreshUserInKeycloak :: error : {}", e.getMessage(), e);
        }
    }
    
    public void updateLastLoggedInKeycloak(User user) {
    	try {
    		// Access the realm
    		Keycloak keycloak = keycloakService.keyCloakInstance(keyCloakAdminUsername, keyCloakAdminPassword);
            RealmResource realmResource = keycloak.realm(realm);
            
            UserRepresentation ur = keycloakService.getUserByEmail(keycloak, user.getEmail());
            UserResource userResource = realmResource.users().get(user.getId());

            ur.getAttributes().put(AppConstants.LAST_LOGGED_IN_KEY, List.of(Instant.now().toString()));
            
            // Apply the update
            userResource.update(ur);
            log.debug("User :{} lastLoggedIn updated successfully.", user.getEmail());
		} catch (Exception e) {
			log.error("Exception in updating lastLoggedIn for user : {}", user.getEmail(), e );
		}
    }

    
    public boolean existsByEmail(String email) {
		Keycloak keycloak = keycloakService.keyCloakInstance(keyCloakAdminUsername, keyCloakAdminPassword);
		
		UserRepresentation ur = keycloakService.getUserByEmail(keycloak, email);
		return ur != null;
    }

	public User createSuperAdminUserInKeyclock(UsersRequest userReq, String tenantId) {
		Keycloak keycloak = keycloakService.keyCloakInstance(keyCloakAdminUsername, keyCloakAdminPassword);
		
		/*
		 * UsersRequest userReq = UsersRequest.builder() .email(request.getEmail())
		 * .firstName(request.getFirstName()) .lastName(request.getLastName())
		 * .userPreferences(request.getUserPreferences()) .build();
		 */
		
		UserResource userResource = keycloakService.registerUser(userReq, keycloak, tenantId, UserType.FIRST, AppConstants.SYSTEM_USER);

        //Create role if doesn't exist
        RoleRepresentation adminRole =  keycloakService.createNewRealmRole(keycloak, AppConstants.ROLE_MCN_ADMIN, FULL_ACCESS,
                CommonUtils.mapToKeycloakPermissions(CommonUtils.getDefaultAdminPermissions()));

        keycloakService.createNewRealmRole(keycloak, AppConstants.ROLE_MCN_VIEWER, READ_ONLY_ACCESS,
                CommonUtils.mapToKeycloakPermissions(CommonUtils.getReadOnlyPermissions()));

        keycloakService.assignRealmRolesToUser(userResource, List.of(adminRole));
		
        keycloakService.assignRealmMgmtRoles(userResource, keycloak, AppConstants.ROLES_KK_ADMIN);
        
        return commonService.convertKeyCloakUser(keycloak, userResource.toRepresentation(), tenantId, keycloakService);
	}

	public User createSuperAdminUser(UsersRequest userReq, String tenantId) {
		return createSuperAdminUserInKeyclock(userReq, tenantId);
	}
	
	private List<String> getRealMgmtRoles(RoleRepresentation role) {
		List<String> realmMgmtRoles = null;
		realmMgmtRoles = AppConstants.ROLES_KK_VIEWERS;
		
		if(role != null && role.getAttributes() != null) {
			List<String> values =  role.getAttributes().get(PermissionType.USER_MGMT.name());
			
			if(values != null && !values.isEmpty()) {
				String userPermissions = values.get(0);
				if(!AppConstants.READ_PERMISSION.equalsIgnoreCase(userPermissions)) {
					realmMgmtRoles = AppConstants.ROLES_KK_ADMIN;
				}
			}
		}
		return realmMgmtRoles;
	}
    
}
