package com.revdau.mcm.controller.dto;

import java.io.Serializable;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class RefreshTokenResponse implements Serializable {
    
	private static final long serialVersionUID = 1L;
	
    
    @Schema(description = "JWT token")
    private  String token;
    
    @Schema(description = "JWT token")
    private  String refreshToken;
    
}
