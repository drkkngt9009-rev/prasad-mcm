package com.revdau.mcm.service.jwt;

import com.revdau.mcm.controller.dto.UserSessionInfo;

public interface JwtService {
    String generateToken(String userId, String pwd);
    boolean validateToken(String token);
    // Add other methods as required
	String reGenerateToken(String email, String refreshToken);
	String generateRefreshToken(String email, String authorities, UserSessionInfo userSessionInfo);
	UserSessionInfo getSessionInfo(String token);
	String extractUsername(String token);
	/**
	 * Token type to know if this is refreshToken or not
	 * @param token
	 * @return
	 */
	String extractTokenType(String token);
	String extractRefreshToken(String token);
	Boolean validateRefreshToken(String token, String email);
}
