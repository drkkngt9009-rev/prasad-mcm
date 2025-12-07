package com.revdau.mcm.controller.dto;

import java.io.File;
import java.io.IOException;
import java.net.URISyntaxException;
import java.net.URL;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.apache.commons.lang3.StringUtils;
import org.springframework.http.HttpStatusCode;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.revdau.mcm.controller.constants.AppConstants;
import com.revdau.mcm.enums.PermissionType;
import com.revdau.mcm.exceptions.CustomException;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class CommonUtils {
	private CommonUtils() {
	}

	private static final String EXCEPTION_IN_DESERIALIZING = "Exception occurred in deserializing the json string";

	/**
	 * Always use getValidator() method to get the instance of this
	 */
	private static Validator validator = null;
	
	/**
	 * Try to avoid using this object mapper ,instead Autowire it in services directly
	 */
	public static final ObjectMapper objectMapper = new ObjectMapper();

	static  {
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		validator = factory.getValidator();
	}

	/**
	 * THis method will generate a random password
	 * 
	 * @param inputString
	 * @return
	 */
	public static String generatePwd(String inputString) {

		String initials = inputString.substring(0, Math.min(inputString.length(), 4)).toUpperCase();

		Random random = new Random();
		int randomNumber = 1000 + random.nextInt(9000);

		String generatedString = initials + randomNumber;

		generatedString = shuffleString(generatedString);

		if (generatedString.length() > AppConstants.PASSWORD_MAX_SIZE) {
			generatedString = generatedString.substring(0, AppConstants.PASSWORD_MAX_SIZE);
		}

		return generatedString;
	}

	public static boolean isPastDate(Date date) {
		boolean datePassed = false;
		if (date != null) {
			Calendar cal = Calendar.getInstance();
			datePassed = date.before(cal.getTime());
		}
		return datePassed;
	}

	/**
	 * Shuffles the give String
	 * 
	 * @param input String
	 * @return
	 */
	public static String shuffleString(String input) {

		// Convert String to a list of Characters
		List<Character> characters = new ArrayList<>();
		for (char c : input.toCharArray()) {
			characters.add(c);
		}
		// Shuffle the list
		Collections.shuffle(characters);

		// Convert the list back to String
		StringBuilder shuffledString = new StringBuilder();
		for (char c : characters) {
			shuffledString.append(c);
		}
		return shuffledString.toString();
	}

	public static <T> T deserialize(String jsonStr, Class<T> t, ObjectMapper objectMapper) {

		T response = null;
		try {
			if(StringUtils.isNotBlank(jsonStr)) {
				response = objectMapper.readValue(jsonStr, t);
			}
		} catch (Exception e) {
			log.error(EXCEPTION_IN_DESERIALIZING, e);
		}
		return response;
	}

	public static <T> T deserialize(String jsonStr, TypeReference<T> typeReference, ObjectMapper objectMapper) {

		T response = null;
		try {
			if(StringUtils.isNotBlank(jsonStr)) {
				response = objectMapper.readValue(jsonStr, typeReference);
			}
		} catch (Exception e) {
			log.error(EXCEPTION_IN_DESERIALIZING, e);
		}
		return response;
	}

	public static String convertToJson(Object obj, ObjectMapper objectMapper) {
		try {
			objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false)
					.configure(DeserializationFeature.ACCEPT_EMPTY_STRING_AS_NULL_OBJECT, true);
			return objectMapper.writeValueAsString(obj);
		} catch (Exception e) {
			return StringUtils.EMPTY;
		}
	}

	public static Map<String, Object> convertToMap(Object obj, ObjectMapper objectMapper) {
		try {
			objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false)
					.configure(DeserializationFeature.ACCEPT_EMPTY_STRING_AS_NULL_OBJECT, true);
			return objectMapper.convertValue(obj, Map.class);
		} catch (Exception e) {
			log.error(EXCEPTION_IN_DESERIALIZING, e);
			throw new CustomException("Exception occurred", HttpStatusCode.valueOf(500), "ERROR_INTERNAL_SERVER_ERROR");
		}
	}

	/**
	 * This method gives the path to the classpath and external files
	 * 
	 * @param filePath
	 * @return
	 * @throws IOException
	 * @throws URISyntaxException
	 */
	public static Path getFilePath(String filePath) throws IOException, URISyntaxException {
		Path path = null;

		// First, try to load the file from the classpath
		URL classpathResource = null;
		if (filePath.contains("classpath:")) {
			filePath = filePath.replace("classpath:", StringUtils.EMPTY);
			ClassLoader classLoader = CommonUtils.class.getClassLoader();
			classpathResource = classLoader.getResource(filePath);
			if (classpathResource != null) {
				path = Paths.get(classpathResource.toURI());
			}
		} else {
			// If not in classpath, treat it as an external path
			File externalFile = new File(filePath);

			if (externalFile.exists()) {
				path = externalFile.toPath();
			} else {
				// File not found at both classpath and external path
				throw new IOException("File not found at classpath or external path: " + filePath);
			}
		}
		return path;
	}

	/**
	 * Returns error message if validation fails, returns empty otherwise
	 * 
	 * @param <T> the type of class
	 * @param obj the object to validate
	 * @return
	 */
	public static <T> String validate(T obj) {
		StringBuilder sb = new StringBuilder();
		try {
			Set<ConstraintViolation<T>> violations = validator.validate(obj);
			// Check for validation errors
			if (!violations.isEmpty()) {
				for (ConstraintViolation<T> violation : violations) {
					sb.append(violation.getPropertyPath() + " " + violation.getMessage() + ".");
					sb.append(System.getProperty("line.separator"));
				}
			}
		} catch (Exception e) {
			log.debug("Error in validating object : " + obj, e);
		}

		return sb.toString();
	}
	
	/**
	 * If Tags is a json tring then use this method to get the name
	 * @param tags
	 * @return
	 */
	public static String getResourceName(String tags, ObjectMapper objectMapper) {
		Map<String, String> tagMap = deserialize(tags, new TypeReference<Map<String, String>>() {}, objectMapper);
		return getResourceName(tagMap);
	}

	public static String getResourceName(Map<String, String> tags) {
		if(tags != null) {
			for(Map.Entry<String,String> entry : tags.entrySet()) {
				String tagName = entry.getKey();
				if ("name".equalsIgnoreCase(tagName) || "user_name".equalsIgnoreCase(tagName)) {
					return tags.get(tagName);
				}
			}
		}
		return null;
	}
    
    public static Map<PermissionType, String> getDefaultAdminPermissions() {
        Map<PermissionType, String> permissions = new HashMap<>();
        permissions.put(PermissionType.DEFAULT, AppConstants.ADMIN_PERMISSION);
        permissions.put(PermissionType.USER_MGMT, AppConstants.ADMIN_PERMISSION);
        permissions.put(PermissionType.K8S_MGMT, AppConstants.ADMIN_PERMISSION);
        permissions.put(PermissionType.SUBSCRIPTION_MGMT, AppConstants.ADMIN_PERMISSION);
        permissions.put(PermissionType.NETWORK_MGMT, AppConstants.ADMIN_PERMISSION);

        permissions.put(PermissionType.SYSTEM_MGMT, AppConstants.ADMIN_PERMISSION);

        return permissions;
    }
    
    public static Map<PermissionType, String> getReadOnlyPermissions() {
        Map<PermissionType, String> permissions = new HashMap<>();
        permissions.put(PermissionType.DEFAULT, AppConstants.READ_PERMISSION);
        permissions.put(PermissionType.USER_MGMT, AppConstants.READ_PERMISSION);
        permissions.put(PermissionType.K8S_MGMT, AppConstants.READ_PERMISSION);             // commented
        permissions.put(PermissionType.SUBSCRIPTION_MGMT, AppConstants.READ_PERMISSION);
        permissions.put(PermissionType.NETWORK_MGMT, AppConstants.READ_PERMISSION);

        permissions.put(PermissionType.SYSTEM_MGMT, AppConstants.READ_PERMISSION);

        return permissions;
    }

    
    public static Map<String, List<String>> mapToKeycloakPermissions(Map<PermissionType, String> permissions) {
    	Map<String, List<String>> keyclockPermissions = new HashMap<>();
    	for(Map.Entry<PermissionType, String>  entry : permissions.entrySet()) {
			PermissionType perm = entry.getKey();
    		keyclockPermissions.put(perm.name(), List.of(permissions.get(perm)));
    	}
    	return keyclockPermissions;
    }
    
    public static String extractResourceGroup(String arn) {
        if (StringUtils.isBlank(arn)) {
            return null;
        }
        String[] parts = arn.split("/");

        // Look for "resourceGroups" in the ARN
        for (int i = 0; i < parts.length; i++) {
            if ("resourceGroups".equalsIgnoreCase(parts[i]) && i + 1 < parts.length) {
                return parts[i + 1]; // The next part is the resource group name
            }
        }
        return null;
    }

	public static String extractVPGatewayId(String iD) {
		if (StringUtils.isBlank(iD)) {
			return null;
		}
		String[] parts = iD.split("/");

		// Look for "resourceGroups" in the ARN
		for (int i = 0; i < parts.length; i++) {
			if ("virtualNetworkGateways".equalsIgnoreCase(parts[i]) && i + 1 < parts.length) {
				return parts[i + 1]; // The next part is VPG id
			}
		}
		return null;
	}

	public static String extractRouteTableId(String routeTableID) {
		if (StringUtils.isBlank(routeTableID)) {
			return null;
		}
		String[] parts = routeTableID.split("/");

		for (int i = 0; i < parts.length; i++) {
			if ("routeTables".equalsIgnoreCase(parts[i]) && i + 1 < parts.length) {
				return parts[i + 1]; // The next part is routeTableId
			}
		}
		return null;
	}

	public static String extractVnetPeeringId(String id) {
		if (StringUtils.isBlank(id)) {
			return null;
		}
		String[] parts = id.split("/");

		for (int i = 0; i < parts.length; i++) {
			if ("virtualNetworkPeerings".equalsIgnoreCase(parts[i]) && i + 1 < parts.length) {
				return parts[i + 1];
			}
		}
		return null;
	}

	public static String extractSubnetName(String id) {
		if (StringUtils.isBlank(id)) {
			return null;
		}
		String[] parts = id.split("/");

		for (int i = 0; i < parts.length; i++) {
			if ("subnets".equalsIgnoreCase(parts[i]) && i + 1 < parts.length) {
				return parts[i + 1]; // The next part is subnet name
			}
		}
		return null;
	}

	public static String extractSecurityGroupId(String securityGroupId) {
		if (StringUtils.isBlank(securityGroupId)) {
			return null;
		}
		String[] parts = securityGroupId.split("/");

		for (int i = 0; i < parts.length; i++) {
			if ("networkSecurityGroups".equalsIgnoreCase(parts[i]) && i + 1 < parts.length) {
				return parts[i + 1]; // The next part is security grp id
			}
		}
		return null;
	}
	
	public static String getFormattedTimeDifference(Instant start, Instant end) {
        Duration duration = Duration.between(start, end);
        long seconds = duration.getSeconds();

        return formatTime(seconds);
    }
	
	public static String formatTime(long seconds) {
        long minutes = seconds / 60;
        seconds %= 60;

        long hours = minutes / 60;
        minutes %= 60;

        long days = hours / 24;
        hours %= 24;

        long months = days / 30;  // Approximation
        days %= 30;

        long years = months / 12;
        months %= 12;

        StringBuilder sb = new StringBuilder();
        if (years > 0) sb.append(years).append("yrs ");
        if (months > 0) sb.append(months).append("mon ");
        if (days > 0) sb.append(days).append("d ");
        if (hours > 0) sb.append(hours).append("h ");
        if (minutes > 0) sb.append(minutes).append("m ");
        if (seconds > 0 || sb.length() == 0) sb.append(seconds).append("s");

        return sb.toString().trim();
    }

	public static String extractMccIdForAzureMcc(String azureExpressRouteId) {
		if (StringUtils.isBlank(azureExpressRouteId)) {
			return null;
		}
		String[] parts = azureExpressRouteId.split("/");

		for (int i = 0; i < parts.length; i++) {
			if ("expressRouteCircuits".equalsIgnoreCase(parts[i]) && i + 1 < parts.length) {
				return parts[i + 1];
			}
		}
		return null;
	}


	public static String extractSubnetId(String completeSubnetId) {
		if (StringUtils.isBlank(completeSubnetId)) {
			return null;
		}
		String[] parts = completeSubnetId.split("/");

		for (int i = 0; i < parts.length; i++) {
			if ("subnets".equalsIgnoreCase(parts[i]) && i + 1 < parts.length) {
				return parts[i + 1];
			}
		}
		return null;
	}
	
	public static String extract(String input, String patternStr) {
		Pattern pattern = Pattern.compile(patternStr);
		Matcher matcher = pattern.matcher(input);
		if (matcher.find()) {
			return matcher.group(1);
		}
		return null;
	}
}
