package com.revdau.mcm.service.jwt;

import java.text.ParseException;
import java.time.Instant;

import org.keycloak.representations.AccessTokenResponse;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.revdau.mcm.controller.dto.CommonUtils;
import com.revdau.mcm.controller.dto.UserSessionInfo;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Primary
@Service
@Slf4j
@RequiredArgsConstructor
public class  KeycloakJwtService implements JwtService {

	private final KeycloakService keycloakService;
	private final ObjectMapper objectMapper;

	@Override
	public String generateToken(String userId, String pwd) {
		AccessTokenResponse response = keycloakService.getAccessToken(userId, pwd);
		return CommonUtils.convertToJson(response, objectMapper);
	}

	@Override
	public boolean validateToken(String token) {
		return keycloakService.isTokenValid(token);
	}

	@Override
	public String reGenerateToken(String email, String refreshToken) {
		// TODO
		return null;
	}

	@Override
	public String generateRefreshToken(String email, String authorities, UserSessionInfo userSessionInfo) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public UserSessionInfo getSessionInfo(String token) {
		UserSessionInfo userSessionInfo = null;
		SignedJWT signedJWT;
		try {
			signedJWT = SignedJWT.parse(token);
			JWTClaimsSet claims = signedJWT.getJWTClaimsSet();
			
			Instant issuedTime = claims.getIssueTime().toInstant();
			
			userSessionInfo = UserSessionInfo.builder()
					.sessionId(claims.getStringClaim("sid"))
					.tenantId(claims.getStringClaim("tenantId"))
					.userName(claims.getStringClaim("email"))
					.lastLoggedIn(issuedTime.toString())
					.build();
		} catch (ParseException e) {
			log.error("Exception in creating UserSesionInfo from token", e);
		}
		return userSessionInfo;
	}

	@Override
	public String extractUsername(String token) {
		return getNamedToken("email", token);
	}

	@Override
	public String extractTokenType(String token) {
		return null;
	}

	@Override
	public String extractRefreshToken(String token) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public Boolean validateRefreshToken(String token, String email) {
		return true;
	}

	private String getNamedToken(String key, String token) {
		String value = null;
		try {
			SignedJWT signedJWT = SignedJWT.parse(token);
			JWTClaimsSet claims = signedJWT.getJWTClaimsSet();
			value = claims.getStringClaim(key);
		} catch (Exception e) {
			log.error("Exception is parsing key : {} from token.", key, e);
		}
		return value;
	}
}
