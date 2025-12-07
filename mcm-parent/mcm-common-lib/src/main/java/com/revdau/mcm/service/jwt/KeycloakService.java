package com.revdau.mcm.service.jwt;

import java.net.URI;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.commons.lang3.StringUtils;
import org.jboss.resteasy.client.jaxrs.ResteasyClient;
import org.keycloak.admin.client.Keycloak;
import org.keycloak.admin.client.KeycloakBuilder;
import org.keycloak.admin.client.resource.RealmResource;
import org.keycloak.admin.client.resource.RolesResource;
import org.keycloak.admin.client.resource.UserResource;
import org.keycloak.admin.client.resource.UsersResource;
import org.keycloak.representations.AccessTokenResponse;
import org.keycloak.representations.idm.ClientRepresentation;
import org.keycloak.representations.idm.CredentialRepresentation;
import org.keycloak.representations.idm.RoleRepresentation;
import org.keycloak.representations.idm.UserRepresentation;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.revdau.mcm.controller.constants.AppConstants;
import com.revdau.mcm.controller.dto.UsersRequest;
import com.revdau.mcm.controller.dto.UsersUpdateRequest;
import com.revdau.mcm.domain.cloud.ApiResponse;
import com.revdau.mcm.enums.RecordPermission;
import com.revdau.mcm.enums.StatusType;
import com.revdau.mcm.enums.UserType;
import com.revdau.mcm.exceptions.AccessDeniedException;
import com.revdau.mcm.exceptions.CustomException;
import com.revdau.mcm.service.CommonService;
import com.revdau.mcm.service.RestClientService;

import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.GenericType;
import jakarta.ws.rs.core.Response;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
@RequiredArgsConstructor
public class KeycloakService {

	private final RestClientService restClientService;
	private final ResteasyClient resteasyClient;
	private final ObjectMapper objectMapper;
	private final CommonService commonService;

	@Value("${keycloak.auth-server-url}")
	private String authServerUrl;

	@Value("${keycloak.realm}")
	private String realm;

	@Value("${keycloak.client-id}")
	private String clientId;

	@Value("${keycloak.client-secret}")
	private String clientSecret;
	
	@Value("${keycloak.admin.username}")
    private String keyCloakAdminUsername;
    
    @Value("${keycloak.admin.password}")
    private String keyCloakAdminPassword;

	private static final String PASSWORD = "password";
	private static final String IS_VALID = "isValid";
	private static final String EXCEPTION_IN_USER_REGISTRATION_FOR = "Exception in User registration for : {}";

	/**
	 * Generate Access token from Keycloak
	 * @param userId
	 * @param pwd
	 * @return
	 */
	public AccessTokenResponse getAccessToken(String userId, String pwd) {
		try {
			Keycloak keycloak = KeycloakBuilder.builder()
					.serverUrl(authServerUrl)
					.realm(realm)
					.clientId(clientId)
					.clientSecret(clientSecret)
					.grantType(PASSWORD)
					.username(userId)
					.password(pwd)
					.resteasyClient(resteasyClient)
					.build();

			AccessTokenResponse response = keycloak.tokenManager().getAccessToken();
			
			if(StringUtils.isNotBlank(response.getError())) {
				throw new AccessDeniedException(response.getError());
			}
			return response;
		} catch (WebApplicationException waex){
			String errorMessage = waex.getResponse().readEntity(String.class);
			throw new AccessDeniedException(errorMessage);
		} catch (Exception e) {
			log.error("getAccessToken :: {}", e.getMessage(), e);
			throw new CustomException("Failed to generate token using Keycloak",HttpStatusCode.valueOf(500), "ERROR_INTERNAL_SERVER_ERROR");
		}
	}

	/**
	 * Validate if the given jwt token is valid
	 * @param token
	 * @return
	 */
	public boolean isTokenValid(String token) {
		boolean isValid = false;
		Map<String, Object> tokenDetails = getTokenInfo(token);
		if (tokenDetails != null && Boolean.TRUE.equals(tokenDetails.get("active"))) {
			isValid = true;
		}
		return isValid;
	}
	
	public Map<String, Object> getTokenInfo(String token) {
		String introspectionEndpoint = authServerUrl + "/realms/" + realm + "/protocol/openid-connect/token/introspect";
		Map<String, Object> map = null;
		try {
			// Build the request body
			String body = "token=" + URLEncoder.encode(token, StandardCharsets.UTF_8) + "&client_id="
					+ URLEncoder.encode(clientId, StandardCharsets.UTF_8) + "&client_secret="
					+ URLEncoder.encode(clientSecret, StandardCharsets.UTF_8);

			ApiResponse<Map<String, Object>> apiResponse = restClientService.postRequest(
					introspectionEndpoint,
					createHeaders(),
					body,
					new ParameterizedTypeReference<Map<String, Object>>() {}
			);


			if (apiResponse.getData() != null) {
				map = apiResponse.getData();
			}
		}
		catch (Exception e) {
			logKeyClockError(e, "getTokenInfo");
			log.error("Exception in calling introspectionEndpoint", e);
		}
		return map;
	}
	
	public AccessTokenResponse refreshToken(String refreshToken) {

		String tokenEndpoint = authServerUrl + "/realms/" + realm + "/protocol/openid-connect/token";
		// Build the request body
		String body = "refresh_token=" + URLEncoder.encode(refreshToken, StandardCharsets.UTF_8) + "&client_id="
				+ URLEncoder.encode(clientId, StandardCharsets.UTF_8) + "&client_secret="
				+ URLEncoder.encode(clientSecret, StandardCharsets.UTF_8) + "&grant_type="
				+ URLEncoder.encode("refresh_token", StandardCharsets.UTF_8);

		ApiResponse<AccessTokenResponse> apiResponse = restClientService.postRequest(tokenEndpoint, createHeaders(),
				body, AccessTokenResponse.class);

		if (apiResponse.getHttpStatusCode().is2xxSuccessful()) {
			return apiResponse.getData();
		} else {
			log.error("Refresh token error : "+apiResponse.getErrorMessage()+ " Refresh token API response : "+apiResponse.toString());
			throw new CustomException("Token is not active", HttpStatusCode.valueOf(400), "ERROR_REFRESH_TOKEN");
		}

	}
	
	/**
	 * Registers user with Keycloak
	 * @param requestDto
	 * @param keycloak
	 * @param tenantId
	 * @param userType
	 * @return
	 */
	public UserResource registerUser(UsersRequest requestDto, Keycloak keycloak, String tenantId, 
			UserType userType, String currentUser) {
		UserRepresentation user = null;
		UserResource userResource = null;
		try {
			RealmResource realmResource = keycloak.realm(realm);
			user = new UserRepresentation();
			user.setUsername(requestDto.getEmail());
			user.setEmail(requestDto.getEmail());
			user.setFirstName(requestDto.getFirstName());
			user.setLastName(requestDto.getLastName());
			user.setEnabled(true);
			
			Map<String, List<String>> userAttributes = new HashMap<>();
			userAttributes.put(AppConstants.TENANT_ID_KEY, List.of(tenantId));
			userAttributes.put(AppConstants.USER_TYPE_KEY, List.of(userType.name()));
			userAttributes.put(AppConstants.CREATED_AT_KEY, List.of(Instant.now().toString()));
			userAttributes.put(AppConstants.CREATED_BY_KEY, List.of(currentUser));
			userAttributes.put(AppConstants.STATUS_TYPE_KEY,List.of(StatusType.PENDING.toString()));

			if(requestDto.getUserPreferences() != null && !requestDto.getUserPreferences().isEmpty()) {
				String userPreferences = commonService.serialize(requestDto.getUserPreferences());
				userAttributes.put(AppConstants.USER_PREFRENCES_KEY, List.of(userPreferences));
			}

			RecordPermission recordPermission = RecordPermission.UPDATABLE_DELETABLE;
			if(userType.equals(UserType.SYSTEM)) {
				recordPermission = RecordPermission.NONE;
				user.setEmailVerified(true); //No email verification needed for Root user

				boolean temporaryPwd = UserType.DEFAULT.equals(userType);

				String rootUserPassword = "6NndjfoiW7tydbw";

				CredentialRepresentation passwordCredentials = new CredentialRepresentation();
				passwordCredentials.setTemporary(temporaryPwd);
				passwordCredentials.setType(org.keycloak.representations.idm.CredentialRepresentation.PASSWORD);
				passwordCredentials.setValue(rootUserPassword);

				userAttributes.put(AppConstants.STATUS_TYPE_KEY,List.of(StatusType.ACTIVE.toString()));

				user.setCredentials(Collections.singletonList(passwordCredentials));

			} else if(userType.equals(UserType.FIRST)) {
				recordPermission = RecordPermission.UPDATABLE;
				
				//No email verification needed for Root user
				//TODO:Change this once SMTP API is integrated
				user.setEmailVerified(false);
			}
			userAttributes.put(AppConstants.RECORD_TYPE_KEY, List.of(recordPermission.name()));
			
			user.setAttributes(userAttributes);

			// Set password credentials
			//Set default pwd to true for Normal users to force change pwd


			
			//TODO Dinesh : Set this to trigger verification email

			UsersResource usersResource = realmResource.users();
			Response response = usersResource.create(user);
			
			if (response.getStatus() == 201) {
		        URI location = response.getLocation();
                String userId = location.getPath().substring(location.getPath().lastIndexOf("/") + 1);
                log.debug("User : {} created successfully with id : {}.", requestDto.getEmail(), userId);
                userResource = usersResource.get(userId);
		    } else {
		        String errorMessage = response.readEntity(String.class);
		        log.error("Error creating user: {}, {} ",requestDto.getEmail(), errorMessage);
		    }
			
		} catch (Exception e) {
			logKeyClockError(e, "registerUser");
			log.error(EXCEPTION_IN_USER_REGISTRATION_FOR, requestDto.getEmail(), e);
		}
		return userResource;
	}
	
	public UserRepresentation updateUser(String id, UsersUpdateRequest requestDto, Keycloak keycloak, String currentUser) {
		UserRepresentation user = null;
		UserResource userResource = null;
		try {
			RealmResource realmResource = keycloak.realm(realm);
			user = getUserById(keycloak, id);
			
			user.setUsername(requestDto.getEmail());
			user.setEmail(requestDto.getEmail());
			user.setFirstName(requestDto.getFirstName());
			user.setLastName(requestDto.getLastName());


			if (requestDto.getStatusType() != null) {
				user.getAttributes().put(AppConstants.STATUS_TYPE_KEY, List.of(requestDto.getStatusType().toString()));
			}


			Map<String, List<String>> userAttributes = user.getAttributes();
			if(userAttributes == null) {
				userAttributes = new HashMap<>();
			}
			
			if(requestDto.getUserPreferences() != null && !requestDto.getUserPreferences().isEmpty()) {
				String userPreferences = commonService.serialize(requestDto.getUserPreferences());
				userAttributes.put(AppConstants.USER_PREFRENCES_KEY, List.of(userPreferences));
			}
			
			if(userAttributes.containsKey(AppConstants.RECORD_TYPE_KEY)) {
				String recordType = userAttributes.get(AppConstants.RECORD_TYPE_KEY).get(0);
				commonService.checkUpdatePermission(recordType);
			}
			
			userAttributes.put(AppConstants.UPDATED_AT_KEY, List.of(Instant.now().toString()));
			userAttributes.put(AppConstants.UPDATED_BY_KEY, List.of(currentUser));
			userAttributes.put(AppConstants.STATUS_TYPE_KEY,List.of(requestDto.getStatusType().toString()));

			user.setAttributes(userAttributes);
			
			userResource = realmResource.users().get(user.getId());
			userResource.update(user);
		} catch (Exception e) {
			logKeyClockError(e, "updateUser");
			log.error(EXCEPTION_IN_USER_REGISTRATION_FOR, requestDto.getEmail(), e);
		}
		return userResource.toRepresentation();
	}
	
	public UserRepresentation updateUser(UserRepresentation updatedUser, Keycloak keycloak) {
		UserResource userResource = null;
		try {
			RealmResource realmResource = keycloak.realm(realm);
			userResource = realmResource.users().get(updatedUser.getId());
			userResource.update(updatedUser);
		} catch (Exception e) {
			logKeyClockError(e, "updateUser");
			log.error(EXCEPTION_IN_USER_REGISTRATION_FOR, updatedUser.getEmail(), e);
		}
		return userResource.toRepresentation();
	}

	public UserRepresentation getUserByEmail(Keycloak keycloak, String email) {
		UserRepresentation user = null;
		try {
			UsersResource usersResource = keycloak.realm(realm).users();
			List<UserRepresentation> users = usersResource.searchByEmail(email, true); // Search for active users only
			
			if (users != null && !users.isEmpty()) {
				user = users.get(0); // Return the first match
			}
			
		} catch (Exception e) {
			logKeyClockError(e, "getUserByEmail");
		}
		return user;
	}
	
	public UserRepresentation getUserById(Keycloak keycloak, String id) {
		UserRepresentation user = null;
		try {
			UserResource userResource = keycloak.realm(realm).users().get(id);
			user = userResource.toRepresentation();
		} catch (Exception e) {
			logKeyClockError(e, "getUserById");
		}
		return user;
	}
	
	public List<UserRepresentation> getUsersBySubscription(Keycloak keycloak, String tenantId) {
		List<UserRepresentation> users = null;
		try {
			users = keycloak.realm(realm).users().list();
			users.removeIf(user -> !tenantId.equals(getCustomAttribute(user, AppConstants.TENANT_ID_KEY)));
		} catch (Exception e) {
			logKeyClockError(e, "getUsersBySubscription");
			log.error("Exception in getting users for subscription : {}", tenantId, e);
		}
		return users;
	}

	public List<UserRepresentation> getAllUsers(Keycloak keycloak) {
		List<UserRepresentation> users = null;
		try {
			users = keycloak.realm(realm).users().list();
		} catch (Exception e) {
			logKeyClockError(e, "getUsersBySubscription");
			log.error("Exception in getting users ", e);
		}
		return users;
	}
	
	public boolean userExists(Keycloak keycloak, String email) {
		return getUserByEmail(keycloak, email) != null;
	}

	public List<RoleRepresentation> getRealmRolesForUser(UserResource userResource) {
		try {
			return userResource.roles().realmLevel().listEffective(); 
			
		} catch (Exception e) {
			logKeyClockError(e, "getRealmRolesForUser");
			log.error("Exception in getting roles for user : {}",userResource.toRepresentation().getEmail(),    e);
		}
		return List.of();
	} 
	
	public boolean assignRealmRolesToUser(UserResource userResource, List<RoleRepresentation> rolesToAssign) {
		boolean success = false;
		String email = userResource.toRepresentation().getEmail();
		try {
			userResource.roles().realmLevel().add(rolesToAssign); 
			success = true;
			log.debug("Roles : {} assigned to User : {}", rolesToAssign, email);
		} catch (Exception e) {
			logKeyClockError(e, "assignRealmRolesToUser");
			log.error("Exception in assigning Realm roles : {} to user : {}", rolesToAssign, email, e);
		}
		return success;
	}
	
	public boolean unAssignRealmRolesToUser(UserResource userResource) {
		boolean success = false;
		String email = userResource.toRepresentation().getEmail();
		List<RoleRepresentation> existingRoles = null;
		try {
			existingRoles =  userResource.roles().realmLevel().listAll(); 
			
			//Get only MCN roles
			existingRoles.removeIf(rr -> !rr.getName().startsWith(AppConstants.ROLE_PREFIX_MCN));
			userResource.roles().realmLevel().remove(existingRoles);
			success = true;
			log.debug("Roles : {} unAssigned from User : {}", existingRoles, email);
		} catch (Exception e) {
			logKeyClockError(e, "assignRealmRolesToUser");
			log.error("Exception in unAssigning Realm roles : {} for user : {}", existingRoles, email, e);
		}
		return success;
	}
	
	/**
	 * This method will assign realm-management roles to user, 
	 * examples manage-realm, manage-users,view-users, view-realm, query-users,
	 * @param userResource
	 * @param keycloak
	 * @param rolesToAssign
	 * @return
	 */
	public List<RoleRepresentation> assignRealmMgmtRoles(UserResource userResource, Keycloak keycloak,  List<String> rolesToAssign) {
		List<RoleRepresentation> realmMgmtRoles  = new ArrayList<>();
		try {
			 // Get the client role (e.g., manage-users)
			RealmResource realmResource = keycloak.realm(realm);
			
			//Find realm-mamagement client to get the roles
			List<ClientRepresentation> realmMgmtclients = realmResource.clients().findByClientId("realm-management");
			
			if(realmMgmtclients == null || realmMgmtclients.isEmpty()) {
				log.error("Client : {} not found, exiting the method.", clientId);
				return List.of();
			}
			String realmMgmtClientId = realmMgmtclients.get(0).getId();
            RolesResource clientRolesResource = realmResource.clients().get(realmMgmtClientId).roles();
            List<RoleRepresentation> clientRoles = clientRolesResource.list();

            for (RoleRepresentation role : clientRoles) {
                if (rolesToAssign.contains(role.getName())) {
                	realmMgmtRoles.add(role);
                	log.debug("Found role : {}", role.getName());
                }
            }

            if (!realmMgmtRoles.isEmpty()) {
                // Assign the manage-users role to the new user
                userResource.roles().clientLevel(realmMgmtClientId).add(realmMgmtRoles);
                log.debug("Roles : {}  assigned to user : {}", rolesToAssign, userResource.toRepresentation().getEmail());
            } else {
            	log.debug("Roles : {}  assigned to user : {}", rolesToAssign, userResource.toRepresentation().getEmail());
            }
			
		} catch (Exception e) {
			logKeyClockError(e, "assignRealmMgmtRoles");
			log.error("Exception in assigning Realm management roles for user : {}",userResource.toRepresentation().getEmail(), e);
		}
		return realmMgmtRoles;
	}
	
	
	public void unAssignRealmMgmtRoles(UserResource userResource, Keycloak keycloak) {
		try {
			 // Get the client role (e.g., manage-users)
			RealmResource realmResource = keycloak.realm(realm);
			
			//Find realm-mamagement client to get the roles
			List<ClientRepresentation> realmMgmtclients = realmResource.clients().findByClientId("realm-management");
			
			if(realmMgmtclients == null || realmMgmtclients.isEmpty()) {
				log.error("Client :{} not found, exiting the method.", clientId);
				return;
			}
			
			String realmMgmtClientId = realmMgmtclients.get(0).getId();
			List<RoleRepresentation> exstingRoles = userResource.roles().clientLevel(realmMgmtClientId).listAll();
			userResource.roles().clientLevel(realmMgmtClientId).remove(exstingRoles);

            log.debug("Realm Mgmt Roles : {}  un-assigned from user : {}", exstingRoles, userResource.toRepresentation().getEmail());
			
		} catch (Exception e) {
			logKeyClockError(e, "unAssignRealmMgmtRoles");
			log.error("Exception in un-assigning Real management roles for user : {}",userResource.toRepresentation().getEmail(), e);
		}
	}

	
	public RoleRepresentation createNewRealmRole(Keycloak keycloak, String roleName, String description, Map<String, List<String>> attributes) {
		RoleRepresentation newRole = null;
		try {
			RealmResource realmResource = keycloak.realm(realm);
			
			// Check if the role already exists to avoid duplication
	        RoleRepresentation matchedRole = findRoleByName(realmResource, roleName);
            if (matchedRole != null) {
            	log.error("Role: {} already exists." , roleName);
            	return matchedRole;
            }
			
			newRole = new RoleRepresentation();
	        newRole.setName(roleName);
	        newRole.setDescription(description);
	        newRole.setAttributes(attributes);

	        // Create the role
	        realmResource.roles().create(newRole);
	        
	        //Get the role from keycloak to get the role id
	        newRole = findRoleByName(realmResource, roleName);
            if (newRole != null) {
            	log.info("Role: {} created successfully" , roleName);
            }
		} catch (Exception e) {
			logKeyClockError(e, "createNewRealmRole");
			log.error("Exception is adding new role : {}", roleName, e);
		}
		return newRole;
	}
	
	public void deleteRealmRoleById(Keycloak keycloak, String id) {
		try {
            RealmResource realmResource = keycloak.realm(realm);
            realmResource.rolesById().deleteRole(id);
            
            log.info("Role: {} deleted successfully" , id);
		} catch (Exception e) {
			logKeyClockError(e, "deleteRealmroleById");
			log.error("Exception is delete role : {}", id, e);
		}
	}
	
	public RoleRepresentation findRoleByName(RealmResource realmResource, String roleName) {
		try {
			return realmResource.roles().get(roleName).toRepresentation();
		} catch (Exception e) {
			logKeyClockError(e, "findroleByName");
			log.error("Exception in finding role by name : {}", roleName, e);
		}
		return null;
	}
	
	public RoleRepresentation findRoleById(RealmResource realmResource, String id) {
		try {
			return realmResource.rolesById().getRole(id);
		} catch (Exception e) {
			logKeyClockError(e, "findRoleById");
			log.error("Exception in finding role by id : {}",id, e);
		}
		return null;
	}
	
	public List<RoleRepresentation> findRolesByUser(Keycloak keycloak, UserRepresentation user) {
		try {
			RealmResource realmResource = keycloak.realm(realm);
			realmResource.users().get(user.getId()).roles().getAll().getRealmMappings();
			UserResource userResource = realmResource.users().get(user.getId());
			return userResource.roles().realmLevel().listAll();
		} catch (Exception e) {
			logKeyClockError(e, "findRolesByUser");
			log.error("Exception in finding role by name : {}", e.getMessage(), e);
		}
		return new ArrayList<>();
	}

	public UserRepresentation updatePwdInKeycloak(Keycloak keycloak, String email, Instant expiryDate, String pwd,
			boolean temporary) {
		UserRepresentation ur = null;
		try {
			ur = getUserByEmail(keycloak, email);
			if (ur == null) {
				return null;
			}

			// Get the user resource by user ID
			UserResource userResource = keycloak.realm(realm).users().get(ur.getId());
			
			String expiryDtStr = expiryDate != null ? expiryDate.toString() : StringUtils.EMPTY;
			ur.getAttributes().put(AppConstants.PWD_EXP_DATE_KEY, List.of(expiryDtStr));

			// Create the new password credential representation
			CredentialRepresentation credential = new CredentialRepresentation();
			credential.setType(CredentialRepresentation.PASSWORD);
			credential.setValue(pwd);
			credential.setTemporary(temporary); // Set to true if the user must change password on next login
			ur.setCredentials(List.of(credential));

			if(!temporary) {
				ur.getRequiredActions().remove("UPDATE_PASSWORD");
			}
			
			// Reset the user's password and save user
			userResource.update(ur);
			log.debug("Password updated for user : {}, is temporary pwd : {}", email, temporary);
			return ur;
		} catch (Exception e) {
			logKeyClockError(e, "updatePwdInKeycloak");
			log.error("Exception in updating password for user : {}",email, e);
		}
		return ur;
	}
	
	public String getCustomAttribute(UserRepresentation user, String attributeName) {
        Map<String, List<String>> attributes = user.getAttributes();
        if (attributes != null && attributes.containsKey(attributeName)) {
            List<String> values = attributes.get(attributeName);
            return values != null && !values.isEmpty() ? values.get(0) : null;
        }
        return null; // Attribute not found
    }
	
	public Keycloak keyCloakInstance(String token) {
		try {
			return KeycloakBuilder.builder()
					.serverUrl(authServerUrl)
					.realm(realm)
					.authorization(token)
					.resteasyClient(resteasyClient)
					.build();
		} catch (WebApplicationException waex){
			String errorMessage = waex.getResponse().readEntity(String.class);
			throw new AccessDeniedException(errorMessage);
		} catch (Exception e) {
			log.error("keyCloakInstance :: {}", e.getMessage(), e);
			throw new CustomException("Failed to generate keycloak token", HttpStatusCode.valueOf(500), "ERROR_INTERNAL_SERVER_ERROR");
		}
	}
	
	/**
	 * Make sure to use current user's username and pwd, if request is coming from unauthenticated path 
	 * then use Admin username and pwd from properties
	 * @param username
	 * @param pwd
	 * @return
	 */
	public Keycloak keyCloakInstance(String username, String pwd) {
		try {
			Keycloak keycloak = KeycloakBuilder.builder()
					.serverUrl(authServerUrl)
					.realm(realm)
					.clientId(clientId)
					.clientSecret(clientSecret)
					.grantType(PASSWORD).username(username).password(pwd)
					.resteasyClient(resteasyClient)
					.build();
			AccessTokenResponse response = keycloak.tokenManager().grantToken();
			if(StringUtils.isNotBlank(response.getError())) {
				throw new AccessDeniedException(response.getError());
			}
			return keycloak;
		} catch (WebApplicationException waex){
			String errorMessage = waex.getResponse().readEntity(String.class);
			throw new AccessDeniedException(errorMessage);
		} catch (Exception e) {
			log.error("keyCloakInstance :: error : {}", e.getMessage(), e);
			throw new CustomException("Failed to validate keycloak instance", HttpStatusCode.valueOf(500), "ERROR_INTERNAL_SERVER_ERROR");
		}
	}
	
	/**
	 * Use this method only when the request is unauthenticated, for other request use the one with token or user's id and pwd
	 * @return
	 */
	public Keycloak keyCloakInstance() {
		return keyCloakInstance(keyCloakAdminUsername, keyCloakAdminPassword);
	}
	
	public boolean isValidCredentials(String username, String pwd) {
		boolean isValid = false;
		try {
			Keycloak keycloak = KeycloakBuilder.builder()
					.serverUrl(authServerUrl)
					.realm(realm)
					.clientId(clientId)
					.clientSecret(clientSecret)
					.grantType(PASSWORD).username(username).password(pwd)
					.resteasyClient(resteasyClient)
					.build();  
			keycloak.tokenManager().grantToken();
			isValid = true;
		} catch (WebApplicationException waex){
			String accountSetupError = "Account is not fully set up";
			String errorMessage = waex.getResponse().readEntity(String.class);
			if(waex.getResponse().getStatus() == 400 && errorMessage.contains(accountSetupError)) {
				isValid = true;
			}
		} catch (Exception e) {
			log.error("isValidCredentials :: Error : {} ", e.getMessage(), e);
			throw new CustomException("Exception in isValidCredentials method",HttpStatusCode.valueOf(500), "ERROR_INTERNAL_SERVER_ERROR");
		}
		return isValid;
	}

	public Map<String,Object> verifyCredentials(String username, String pwd) {

		Map<String,Object> verificationData = new HashMap<>();

		try {
			Keycloak keycloak = KeycloakBuilder.builder()
					.serverUrl(authServerUrl)
					.realm(realm)
					.clientId(clientId)
					.clientSecret(clientSecret)
					.grantType(PASSWORD).username(username).password(pwd)
					.resteasyClient(resteasyClient)
					.build();
			keycloak.tokenManager().grantToken();

			verificationData.put(IS_VALID,true);

		} catch (WebApplicationException waex){
			String error = "Unknown error";
			String errorDescription = "No description available";

			try {
				Map<String, Object> errorResponse = waex.getResponse()
						.readEntity(new GenericType<Map<String, Object>>() {});

				if (errorResponse != null) {
					error = String.valueOf(errorResponse.getOrDefault("error", "Unknown error"));
					errorDescription = String.valueOf(errorResponse.getOrDefault("error_description", "No description available"));
				}
			} catch (Exception ex) {
				log.error("Failed to parse error response from WebApplicationException", ex);
			}
			if (errorDescription.contains("Account is not fully set up")){
				log.error("got error description {} while verifying credentials for username : {}",errorDescription, username);
				verificationData.put(IS_VALID, true);
			}
			else
			{
				verificationData.put(IS_VALID, false);
			}
			verificationData.put("error",error);
			verificationData.put("error_description", errorDescription);

		} catch (Exception e) {
			log.error("Error occurred while validating user credentials Error : {}",e.toString(), e);
			throw new CustomException("Error while verifying credentials", HttpStatusCode.valueOf(500), "ERROR_INTERNAL_SERVER_ERROR");
		}
		return verificationData;
	}
	
	private HttpHeaders createHeaders() {
		HttpHeaders headers = new HttpHeaders();
		headers.set(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_FORM_URLENCODED_VALUE);
		return headers;
	}

	private void logKeyClockError(Exception e, String methodName) {
		if (e instanceof WebApplicationException waex && waex.getResponse() != null) {
			String errorMessage = waex.getResponse().readEntity(String.class);
			log.error("{} :: Error from Keycloak : {}", methodName, errorMessage);
		}
	}
}
