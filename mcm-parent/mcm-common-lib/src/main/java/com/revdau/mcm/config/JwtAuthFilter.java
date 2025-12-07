package com.revdau.mcm.config;

import java.io.IOException;
import java.time.Instant;

import org.apache.commons.lang3.StringUtils;
import org.keycloak.admin.client.Keycloak;
import org.keycloak.representations.idm.UserRepresentation;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import com.revdau.mcm.controller.constants.AppConstants;
import com.revdau.mcm.controller.dto.ErrorResponseWrapper;
import com.revdau.mcm.controller.dto.UserSessionInfo;
import com.revdau.mcm.domain.User;
import com.revdau.mcm.enums.StatusType;
import com.revdau.mcm.service.CommonService;
import com.revdau.mcm.service.jwt.JwtService;
import com.revdau.mcm.service.jwt.KeycloakService;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Component
@Slf4j
@RequiredArgsConstructor
public class JwtAuthFilter extends OncePerRequestFilter {

	private final CommonService commonService;


	@Autowired
	private JwtService jwtService;

	@Value("${keycloak.realm}")
	private String realm;

	@Value("${keycloak.auth-server-url}")
	private String authServerUrl;

	@Value("${keycloak.client-id}")
	private String clientId;

	private final KeycloakService keycloakService;
	
	@Override
	protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
			throws ServletException, IOException {

		try {
			String authHeader = request.getHeader("Authorization");
			String token = null;
			
			if(isPublicPath(request)) {
				filterChain.doFilter(request, response);
				return;
			}
			if (authHeader != null && authHeader.startsWith("Bearer ")) {
				token = authHeader.substring(7);
			} else if (StringUtils.isNotBlank(request.getParameter("token"))) {
				token = request.getParameter("token");
			}

			// If the accessToken is null. It will pass the request to next filter in the  chain.
			// Any login and signup requests will not have jwt token in their header, therefore they will be passed to next filter chain.
			if (token == null) {
				filterChain.doFilter(request, response);
				return;
			}

			if (authHeader != null && authHeader.startsWith("Bearer ")) {
				String validateToken = authHeader.substring(7);

				if (validateToken == null || validateToken.isBlank() || "null".equals(validateToken)) {
					log.error("Access token is not valid, Token : {}", validateToken);
					commonService.sendErrorResponse(response, HttpServletResponse.SC_BAD_REQUEST,
							"ERROR_TOKEN_VALIDATION", "Access token is not valid");
					return;
				}

				String[] parts = validateToken.split("\\.");
				if (parts.length != 3) {
					log.error("Invalid JWT token format: {}", validateToken);
					commonService.sendErrorResponse(response, HttpServletResponse.SC_BAD_REQUEST,
							"ERROR_TOKEN_VALIDATION", "Invalid token format");
					return;
				}
			}

			boolean valid = validateKeycloakToken(request, response, token);
			if (!valid){
				return;
			}
			
			UserSessionInfo sessionInfo = jwtService.getSessionInfo(token);

			if (sessionInfo == null){
				log.error("Session info found null, SessionInfo : {},  Request : {}, Token : {}",sessionInfo, request, token);
				commonService.sendErrorResponse(response, HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
						"ERROR_SESSIONINFO_NULL", "Session info is null");
				return;
			}

			if (sessionInfo.getLastLoggedIn() != null && (!sessionInfo.getLastLoggedIn().isBlank())) {
				Instant lastLoggedIn = Instant.parse(sessionInfo.getLastLoggedIn());
				
				if (!commonService.isValidLastLoggedInTime(lastLoggedIn)) {
					commonService.sendErrorResponse(response, HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
							"ERROR_SYSTEM_DATETIME_INCORRECT", "System date and time is incorrect!");
					return;
				}
			}

			/*if (!sessionInfo.getUserName().equalsIgnoreCase(COST_SMART_KEYCLOAK_USER)) {
				Subscription sub =  subscriptionRepository.findById(sessionInfo.getSubscriptionId())
						.orElseThrow(() -> new NotFoundException("Subscription not found with id : " + sessionInfo.getSubscriptionId()));

				boolean subscriptionExpired = commonService.isSubscriptionExpired(sub);
				if (subscriptionExpired) {
					commonService.sendErrorResponse(response, HttpServletResponse.SC_FORBIDDEN,
							AppConstants.ERROR_SUBSCRIPTION_EXPIRED,"Subscription is expired!");
					return;
				}
			}*/

			/*String path = request.getRequestURI();

			//cost-smart-api this will be cost-smart servlet path
			if (path.contains("cost-smart-api")){
				String error = commonService.validateCostSmartSubscription();
				if (!error.isBlank()){
					log.error("Error found while validating cost smart subscription, Error : {}", error);
					commonService.sendErrorResponse(response, HttpServletResponse.SC_FORBIDDEN,
							AppConstants.ERROR_COST_SMART_SUBSCRIPTION,error);
					return;
				}
			}*/


			MDC.put(AppConstants.SESSION_ID, sessionInfo.getSessionId());
			filterChain.doFilter(request, response);
			
		} catch (Exception e) {
			ErrorResponseWrapper errorResponse = ErrorResponseWrapper.populateErrorResponse(
					HttpServletResponse.SC_INTERNAL_SERVER_ERROR + StringUtils.EMPTY, e.getMessage());
			response.setStatus(HttpServletResponse.SC_FORBIDDEN);
			response.getWriter().write(commonService.serialize(errorResponse));
		}
	}

	private boolean validateKeycloakToken(HttpServletRequest request, HttpServletResponse response, String token)
			throws IOException {
		try {
			UserSessionInfo sessionInfo = jwtService.getSessionInfo(token);
			if (sessionInfo == null){
				log.error("Session info found null, SessionInfo : {},  Request : {}, Token : {}",sessionInfo, request, token);
				commonService.sendErrorResponse(response, HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
						"ERROR_SESSIONINFO_NULL", "Session info is null");
				return false;
			}
			Keycloak keycloak = keycloakService.keyCloakInstance();

			UserRepresentation uRepresentation = keycloakService.getUserByEmail(keycloak, sessionInfo.getUserName());

			if (uRepresentation == null) {
				commonService.sendErrorResponse(response, HttpServletResponse.SC_NOT_FOUND, "USER_NOT_FOUND",
						"User not exist! Email : " + sessionInfo.getUserName());
				return false;
			}

			User user = commonService.convertKeyCloakUser(keycloak,uRepresentation, sessionInfo.getTenantId(), keycloakService);
			if (user == null){
				log.error("Error while converting UserRepresentation to User. UserName : {}",sessionInfo.getUserName());
				return false;
			}

			StatusType userStatusType = user.getStatusType();

			if ((userStatusType.equals(StatusType.DISABLED))){
				String statusMessage = "Your application access has been disabled! Please contact the administrator for further assistance";
				commonService.sendErrorResponse(response, HttpServletResponse.SC_FORBIDDEN, "USER_NOT_ACTIVE",
						(statusMessage));
				return false;
			}

			if (userStatusType.equals(StatusType.DELETED) ||
					(userStatusType.equals(StatusType.INACTIVE))) {
				String statusMessage = userStatusType.toString().toLowerCase();
				commonService.sendErrorResponse(response, HttpServletResponse.SC_FORBIDDEN, "USER_NOT_ACTIVE",
						("User is " + statusMessage));
				return false;
			}

			if(jwtService.validateToken(token)) {
				UsernamePasswordAuthenticationToken authenticationToken = new UsernamePasswordAuthenticationToken(
						sessionInfo.getUserName(), null, null);
		        authenticationToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
		        SecurityContextHolder.getContext().setAuthentication(authenticationToken);
			} else {
				commonService.sendErrorResponse(response, HttpServletResponse.SC_UNAUTHORIZED, "INVALID_TOKEN",
						"Access token is invalid");
				return false;
			}
		} catch (Exception e) {
			ErrorResponseWrapper errorResponse = ErrorResponseWrapper.populateErrorResponse(
					HttpServletResponse.SC_UNAUTHORIZED + StringUtils.EMPTY, e.getMessage());
			response.setStatus(HttpServletResponse.SC_FORBIDDEN);
			response.getWriter().write(commonService.serialize(errorResponse));
		}
		return true;
	}
	
	private boolean isPublicPath(HttpServletRequest request) {
		boolean isPublicPath = false;
		try {
			for(String path : AppConstants.PUBLIC_PATHS) {
				if(request.getServletPath().contains(path.replace("/**", StringUtils.EMPTY))) {
					return true;
				}
			}
		} catch (Exception e) {
			log.error("Exception in checking the servelet path", e);
		}
		return isPublicPath;
	}

}
