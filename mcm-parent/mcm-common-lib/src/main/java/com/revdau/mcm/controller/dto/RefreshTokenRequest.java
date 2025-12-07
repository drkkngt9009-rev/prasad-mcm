package com.revdau.mcm.controller.dto;

import java.io.Serializable;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class RefreshTokenRequest implements Serializable {
    
	private static final long serialVersionUID = 1L;
	
    @Schema(description = "email", example = "Test@gmail.com")
    @NotBlank(message = "Email cannot be blank")
    @Email(message = "Invalid email format")
    private String email;

    @Schema(description = "Refresh Token", example = "dfsefwebrjbfjdnfdjkfkdjwfn")
    @NotBlank(message = "Refresh token cannot be blank")
    private String refreshToken;
    
}
