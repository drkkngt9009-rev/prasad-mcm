package com.revdau.mcm.service;

import static com.revdau.mcm.controller.constants.AppConstants.COST_SMART_KEYCLOAK_USER;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.apache.commons.lang3.StringUtils;
import org.keycloak.admin.client.Keycloak;
import org.keycloak.representations.idm.RoleRepresentation;
import org.keycloak.representations.idm.UserRepresentation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.elasticsearch.core.ElasticsearchOperations;
import org.springframework.data.elasticsearch.core.query.Criteria;
import org.springframework.data.elasticsearch.core.query.CriteriaQuery;
import org.springframework.data.elasticsearch.repository.ElasticsearchRepository;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.revdau.mcm.controller.constants.AppConstants;
import com.revdau.mcm.controller.dto.CommonUtils;
import com.revdau.mcm.controller.dto.ErrorResponse;
import com.revdau.mcm.controller.dto.ErrorResponseWrapper;
import com.revdau.mcm.domain.AWSCredentials;
import com.revdau.mcm.domain.AzureCredentials;
import com.revdau.mcm.domain.BaseEntity;
import com.revdau.mcm.domain.CloudCredentials;
import com.revdau.mcm.domain.Role;
import com.revdau.mcm.domain.User;
import com.revdau.mcm.domain.cloud.CloudAccountInfo;
import com.revdau.mcm.enums.CSP;
import com.revdau.mcm.enums.PermissionType;
import com.revdau.mcm.enums.RecordPermission;
import com.revdau.mcm.enums.StatusType;
import com.revdau.mcm.enums.UserType;
import com.revdau.mcm.exceptions.AccessDeniedException;
import com.revdau.mcm.exceptions.CustomException;
import com.revdau.mcm.repository.CloudAccountInfoRepository;
import com.revdau.mcm.service.jwt.KeycloakService;

import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;


@Service
@Slf4j
@RequiredArgsConstructor
public class CommonService {

	private final ObjectMapper objectMapper;
	private final CloudAccountInfoRepository cloudAccountInfoRepository;
	private final ElasticsearchOperations elasticOps;

	@Value("${keycloak.realm}")
	private String realm;
	
	private static final String APPLICATION_JSON= "application/json";

	public <T extends BaseEntity> void setCreatedFields(T entity, String createdBy, String tenantId) {
		entity.setCreatedAt(Instant.now());
		entity.setCreatedBy(createdBy);
		entity.setTenantId(tenantId);
	}

	public <T extends BaseEntity> void setUpdatedFields(T entity, String updatedBy) {
		entity.setUpdatedAt(Instant.now());
		entity.setUpdatedBy(updatedBy);
	}

	public <T> T deserialize(String jsonStr, Class<T> t) {

		T response = null;
		try {
			if(jsonStr != null) {
				response = objectMapper.readValue(jsonStr, t);
			}
		} catch (Exception e) {
			log.error("Exception occurred in deserializing the json string", e);
		}
		return response;
	}
	
	public <T> T deserialize(String jsonStr, TypeReference<T> typeReference) {

		T response = null;
		try {
			if(jsonStr != null) {
				response = CommonUtils.deserialize(jsonStr, typeReference, objectMapper);
			}
		} catch (Exception e) {
			log.error("Exception occurred in deserializing the json string", e);
		}
		return response;
	}
	
	public String serialize(Object obj) {
		String response = null;
		try {
			if(obj != null) {
				response =  objectMapper.writeValueAsString(obj);
			}
		} catch (Exception e) {
			log.error("Exception occurred in Serializing the Object", e);
		}
		return response;
	}

	public <T> T convert(Object obj, Class<T> t) {

		T response = null;
		try {
			if(obj != null) {
				response = objectMapper.convertValue(obj, t);
			}
		} catch (Exception e) {
			log.error("Exception occurred in converting the object : " + obj, e);
		}
		return response;
	}
	
	public <T> T convert(Object obj, TypeReference<T> typeReference) {

		T response = null;
		try {
			if(obj != null) {
				response = objectMapper.convertValue(obj, typeReference);
			}
		} catch (Exception e) {
			log.error("Exception occurred in converting the object : " + obj, e);
		}
		return response;
	}
	
	public CloudCredentials parseCloudCredentials(CSP csp, Object obj){
		CloudCredentials cloudCredentials = null;
		switch (csp) {
		case AWS: 
			cloudCredentials = convert(obj, AWSCredentials.class);
			break;
		case Azure:
			cloudCredentials = convert(obj, AzureCredentials.class);
			break;
		default:
			throw new IllegalArgumentException("Unexpected value: " + csp);
		}
		
		String validationErrors  = CommonUtils.validate(cloudCredentials);
		if(StringUtils.isNotBlank(validationErrors)) {
			throw new CustomException(validationErrors);
		}
		return cloudCredentials;
		
	}

	/*
	 * public <T extends BaseEntity> void checkRecordType(T entity) { if
	 * (RecordType.SYSTEM.equals(entity.getRecordType())){ throw new
	 */

	public <T extends BaseEntity> void checkUpdatePermission(T entity) {
		if (RecordPermission.UPDATABLE.equals(entity.get_type())
				|| RecordPermission.UPDATABLE_DELETABLE.equals(entity.get_type())) {
			return;
		}
		throw new AccessDeniedException(AppConstants.ERROR_RECORD_NOT_UPDATABLE);
	}

	public <T extends BaseEntity> void checkDeletePermission(T entity) {
		if (RecordPermission.DELETABLE.equals(entity.get_type())
				|| RecordPermission.UPDATABLE_DELETABLE.equals(entity.get_type())) {
			return;
		}
		throw new AccessDeniedException(AppConstants.ERROR_RECORD_NOT_DELETABLE);
	}
	
	public  void checkUpdatePermission(String recordPermissionStr) {
		if (RecordPermission.UPDATABLE.name().equals(recordPermissionStr)
				|| RecordPermission.UPDATABLE_DELETABLE.name().equals(recordPermissionStr)) {
			return;
		}
		throw new AccessDeniedException(AppConstants.ERROR_RECORD_NOT_UPDATABLE);
	}

	public void checkDeletePermission(String recordPermissionStr) {
		if (RecordPermission.DELETABLE.name().equals(recordPermissionStr)
				|| RecordPermission.UPDATABLE_DELETABLE.name().equals(recordPermissionStr)) {
			return;
		}
		throw new AccessDeniedException(AppConstants.ERROR_RECORD_NOT_DELETABLE);
	}

	public <T extends BaseEntity> boolean isUpdatable(T entity) {
		return  (RecordPermission.UPDATABLE_DELETABLE.equals(entity.get_type())
				|| RecordPermission.UPDATABLE.equals(entity.get_type()));
	}

	public <T extends BaseEntity> boolean isDeletable(T entity) {
		return  (RecordPermission.UPDATABLE_DELETABLE.equals(entity.get_type())
				|| RecordPermission.DELETABLE.equals(entity.get_type()));
	}

	public boolean isValidEmailDomain(String subscriptionEmail, String validateEmail) {
		if (subscriptionEmail != null && validateEmail != null) {
			try {
				String subscriptionEmailDomain = subscriptionEmail.split("@")[1];
				String validateEmailDomain = validateEmail.split("@")[1];

				return validateEmailDomain.equals(subscriptionEmailDomain);
			} catch (Exception e){
				log.error("email is not in correct format");
				throw new CustomException("Exception while validating email domain");
			}
		}
		return false;
	}
	
	public User convertKeyCloakUser(Keycloak keycloak, UserRepresentation ur, String tenantId, KeycloakService keycloakService) {
    	User user = null;
    	try {
    		Map<String, String> userPreferences = 
    				deserialize(keycloakService.getCustomAttribute(ur, AppConstants.USER_PREFRENCES_KEY), Map.class);
    		
    		String lastLoggedInStr = keycloakService.getCustomAttribute(ur, AppConstants.LAST_LOGGED_IN_KEY);
    		Instant lastLogedIn = StringUtils.isBlank(lastLoggedInStr)? null : Instant.parse(lastLoggedInStr);

			String createdAtDateStr = keycloakService.getCustomAttribute(ur, AppConstants.CREATED_AT_KEY);
			Instant createdAt = StringUtils.isBlank(createdAtDateStr)? null : Instant.parse(createdAtDateStr);

			String statusTYpeStr = keycloakService.getCustomAttribute(ur, AppConstants.STATUS_TYPE_KEY);
			StatusType statusType = StringUtils.isBlank(statusTYpeStr)
					? null
					: StatusType.valueOf(statusTYpeStr.toUpperCase());

    		String pwdExpiryStr = keycloakService.getCustomAttribute(ur, AppConstants.PWD_EXP_DATE_KEY);
    		Instant pwdExpiryDate = StringUtils.isBlank(pwdExpiryStr)? null : Instant.parse(pwdExpiryStr);
    		
    		List<String> requiredActions = ur.getRequiredActions();
            boolean hasTemporaryPassword = requiredActions.contains(AppConstants.UPDATE_PASSWORD_KEY);
            
            List<RoleRepresentation> roleRepresentations = keycloakService.findRolesByUser(keycloak, ur);

			Role role = null;
			if (roleRepresentations!=null && !roleRepresentations.isEmpty() && !ur.getEmail().equalsIgnoreCase(COST_SMART_KEYCLOAK_USER)) {
				role = convertKeycloakRole(keycloak,tenantId, roleRepresentations);
			}

    		user = User.builder()
    				.id(ur.getId())
    				.tenantId(tenantId)
    				.username(ur.getEmail())
    				.email(ur.getEmail())
    				.firstName(ur.getFirstName())
    				.lastName(ur.getLastName())
    				.role(role)
    				.userType(UserType.valueOf(keycloakService.getCustomAttribute(ur, AppConstants.USER_TYPE_KEY)))
    				.statusType(statusType)
    				.emailVerified(ur.isEmailVerified())
    				.lastloggedIn(lastLogedIn)
    				.changePwdNeeded(hasTemporaryPassword)
    				.pwdExpiryDate(pwdExpiryDate)
					.createdAt(createdAt)
    				.build();

		} catch (Exception e) {
			log.error("Exception in converting keycloak user : {} to User object",ur.getEmail(), e);
		}
		return user;
    }
	
	public Role convertKeycloakRole(Keycloak keycloak, String tenantId, List<RoleRepresentation> roleRepresentations) {
    	Role role = null;
    	try {
    		RoleRepresentation keyClockRole= null;
    		Map<PermissionType, String> permissions = null;
			for(RoleRepresentation rr : roleRepresentations) {
				if(rr.getName().startsWith(AppConstants.ROLE_PREFIX_MCN)) {
					
					permissions = getRolePermissions(keycloak, rr);
					
					if(!permissions.isEmpty()) {
						keyClockRole = rr;
						break;
					}
				}
			}
			RecordPermission recPerm = RecordPermission.UPDATABLE_DELETABLE;
			if (keyClockRole == null) {
				return null;
			}
			if(AppConstants.DEFAULT_MCN_ROLES.contains(keyClockRole.getName())) {
				recPerm = RecordPermission.NONE;
			}
			String mcnRoleName = keyClockRole.getName().replace(AppConstants.ROLE_PREFIX_MCN, "");
			role = Role.builder()
					.id(keyClockRole.getId())
					.tenantId(tenantId)
					.name(mcnRoleName)
					.description(keyClockRole.getDescription())
					.permissions(permissions)
					._type(recPerm)
					.build();
		} catch (Exception e) {
			log.error("Exception in converting role : {}", role.getName(), e);
		}
    	return role;
    }
	
	public Map<PermissionType, String> getRolePermissions(Keycloak keycloak, RoleRepresentation rr) {
		Map<PermissionType, String> permissions = new HashMap<>();
		try {
			RoleRepresentation deailedRole = null;
			if(rr.getAttributes() != null) {
				deailedRole = rr;
			} else {
				deailedRole = keycloak.realm(realm).rolesById().getRole(rr.getId());
			}
			if(deailedRole.getAttributes() != null && !deailedRole.getAttributes().isEmpty()) {
				for(String key : deailedRole.getAttributes().keySet()) {
					PermissionType perm = PermissionType.convertToEnum(key);
					
					if(perm != null && deailedRole.getAttributes().get(perm.name()) != null) {
						permissions.put(perm, deailedRole.getAttributes().get(perm.name()).get(0));
					}
				}
			}
		} catch (Exception e) {
			log.error("Exception in determining keyclock role attriutes for role : {}", rr.getName(), e);
		}
		return permissions;
	}
	
	
	public void sendErrorResponse(HttpServletResponse response, int statusCode, String code, String message)  {

		try {

			if (response.isCommitted()) {
				log.warn("Response is already committed. Resetting the response. Committed Response: {}", response);
				response.reset();
			}
			response.setStatus(statusCode);
			response.setContentType(APPLICATION_JSON);

			ErrorResponse err = new ErrorResponse(code, message);
			ErrorResponseWrapper errorResponseWrapper = new ErrorResponseWrapper(err);

			String jsonResponse = this.serialize(errorResponseWrapper);

			response.getWriter().write(jsonResponse);
		}
		catch (Exception e){
			log.error("Error while sending error response! Response : {}", response);
		}
	}

	public boolean isValidLastLoggedInTime(Instant lastLoggedIn) {
		if (lastLoggedIn == null) {
			log.error("Last logged-in time is null");
			throw new IllegalArgumentException("Last logged-in time cannot be null");
		}
		Instant currentSystemTime = Instant.now();
		return lastLoggedIn.isBefore(currentSystemTime);
	}

	public Instant fetchUTCTimeFromApi() throws IOException {
		try {

			HttpRequest request = HttpRequest.newBuilder()
					.uri(URI.create(AppConstants.TIME_API_URL))
					.build();

			HttpResponse<String> response = HttpClient.newHttpClient().send(request, HttpResponse.BodyHandlers.ofString());

			if (response.statusCode() != 200) {
				log.error("Failed to fetch time: HTTP status " + response.statusCode() + " Request: {}", request);
				throw new IOException("Failed to fetch time: HTTP status " + response.statusCode());
			}

			Map<String, Object> responseMap = objectMapper.readValue(response.body(), Map.class);

			String currentDateTime = responseMap.get("dateTime").toString();

			if (!currentDateTime.endsWith("Z")) {
				currentDateTime += "Z";
			}

			return Instant.parse(currentDateTime);

		} catch (InterruptedException e) {
			Thread.currentThread().interrupt();
			log.error("fetchUTCTimeFromApi :: {}", e.getMessage(), e);
			throw new CustomException("Thread interrupted while fetching time", HttpStatusCode.valueOf(500), "ERROR_INTERNAL_SERVER_ERROR");
		} catch (Exception e) {
			log.error("fetchUTCTimeFromApi :: {}", e.getMessage(), e);
			throw new CustomException("Error while fetching time", HttpStatusCode.valueOf(500), "ERROR_INTERNAL_SERVER_ERROR");
		}
	}

	public boolean isValidSystemTime() {
		try {
			Instant apiTime = this.fetchUTCTimeFromApi();

			Instant currentSystemTime = Instant.now();
			Duration duration = Duration.between(apiTime, currentSystemTime);
			long differenceInHours = Math.abs(duration.toHours());

            return differenceInHours <= 1;

        } catch (Exception e) {
			log.error("Exception occurred while validating system time! Error : {}, Message : {}", e, e.getMessage());
			throw new CustomException("Error while validating system time", HttpStatusCode.valueOf(500), "ERROR_INTERNAL_SERVER_ERROR");
		}
	}
	
	public boolean isNumeric(String str){
		return str != null && str.matches("[0-9.]+");
	}

	public HttpHeaders createHeaders(String tenantCode) {
		HttpHeaders headers = new HttpHeaders();
		headers.set("Accept", APPLICATION_JSON);
		headers.set("Content-Type", APPLICATION_JSON);

		headers.set(AppConstants.HEADER_TENANT_ID, tenantCode);
		return headers;
	}

	public HttpHeaders createHeadersWithoutTenant() {
		HttpHeaders headers = new HttpHeaders();
		headers.set("Accept", APPLICATION_JSON);
		headers.set("Content-Type", APPLICATION_JSON);
		return headers;
	}

	public CloudAccountInfo getCloudAccountByClientAccId(String clientAccountId, String tenantId){
		CloudAccountInfo cloudAccount = null;
		if (clientAccountId != null){
			int clientAccountIdInt = Integer.parseInt(clientAccountId);
			Optional<CloudAccountInfo> cloudAccountInfo = cloudAccountInfoRepository.findByClientAccountIdAndTenantId(clientAccountIdInt, tenantId);
			if (cloudAccountInfo.isPresent()){
				return  cloudAccountInfo.get();
			}
		}
		return cloudAccount;
	}
	
	
	public boolean isSameDate(Instant i1, Instant i2) {
		if(i1 == null || i2 == null) {
			return false;
		}
		LocalDate date1 = i1.atZone(ZoneOffset.UTC).toLocalDate();
		LocalDate date2 = i2.atZone(ZoneOffset.UTC).toLocalDate();
		
		// Compare date parts only
		return date1.equals(date2);
	}
	
	/**
	 * 
	 * @param delaySecs
	 * @param before_after_op example "post tunnel creation", "post subnet deletion" , etc.
	 */
	public void startDelay(long delaySecs, String before_after_op) {
		try {
			log.debug("Waiting for {} seconds {}", delaySecs, before_after_op);
			Thread.sleep(delaySecs * 1000);
		} catch (InterruptedException e) {
			log.error("Sleep interrupted for operation : {}", before_after_op, e);
			Thread.currentThread().interrupt();
		}
	}
	
	/**
	 * Returns formatted date string
	 * @param instant
	 * @param dateFormat
	 * @return
	 */
	public String formatDate(Instant instant, String dateFormat) {
		try {
			DateTimeFormatter formatter = DateTimeFormatter.ofPattern(dateFormat)
			        .withZone(ZoneOffset.UTC); // or use your desired time zone
			return formatter.format(instant);
		} catch (Exception e) {
			log.error("Unable to parse instant : {}", instant, e);
			return null;
		}
	}
	
	/**
	 * This method will return Instant date in UTC format from date string
	 * @param dateStr
	 * @param dateFormat
	 * @return
	 */
	public Instant toInstant(String dateStr, String dateFormat) {
		try {
			DateTimeFormatter formatter = DateTimeFormatter.ofPattern(dateFormat)
			        .withZone(ZoneOffset.UTC);
	        return LocalDate.parse(dateStr, formatter)
	                        .atStartOfDay()
	                        .toInstant(ZoneOffset.UTC);
		} catch (Exception e) {
			log.error("toInstant :: Error in parsing date : {} , expected format : {}", dateStr, dateFormat, e.getMessage());
		}
		return null;
    }
	
	/**
	 * Returns end of the day Instant
	 * @param instant
	 * @return
	 */
	public Instant getEndOfDayInstant(Instant instant) {
        LocalDate date = instant.atZone(ZoneOffset.UTC).toLocalDate();
        LocalDateTime endOfDay = date.atTime(LocalTime.MAX); // 23:59:59.999999999
        return endOfDay.atZone(ZoneOffset.UTC).toInstant();
    }


	public String validateCostSmartSubscription() {
		return null;
	}

	public <T, R extends ElasticsearchRepository<T, String>> void deleteRecordsByField(
			String fieldName,
			String fieldValue,
			Class<T> indexClass,
			R repository) {

		try {

			log.debug("deleteRecordsByField :: before delete in {} : {} records found",
					indexClass.getSimpleName(), repository.count());

			// Build query
			Criteria criteria = new Criteria(fieldName).is(fieldValue);
			CriteriaQuery query = new CriteriaQuery(criteria);

			// Delete from Elasticsearch
			//elasticOps.delete(query, indexClass);
			elasticOps.indexOps(indexClass).refresh();

			log.debug("deleteRecordsByField :: after delete in {} : {} records remaining",
					indexClass.getSimpleName(), repository.count());

		} catch (Exception e) {
			log.error("deleteRecordsByField :: error : {}", e.getMessage(), e);
		}
	}



}
