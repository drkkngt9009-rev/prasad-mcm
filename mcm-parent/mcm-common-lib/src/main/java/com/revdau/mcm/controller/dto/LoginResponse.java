package com.revdau.mcm.controller.dto;

import java.io.Serializable;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class LoginResponse implements Serializable {
    
	private static final long serialVersionUID = 1L;
	
    @Schema(description = "email")
    private String email;
    
    @Schema(description = "JWT token")
    private  String token;
    
    @Schema(description = "JWT Refresh token")
    private  String refreshToken;
    
//    @Schema(description = "User Type e.g. ADMIN|SUB", example = "MSP")
//    private  String userType;
    
//    @Schema(description = "Msp Id")
//    private  String mspId;
    
    @Schema(description = "Session Id")
    private  String sessionId;
    
    @Schema(description = "Subscription Related erros")
    private String error;
}
