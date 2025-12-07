package com.revdau.mcm.controller.dto;

import java.io.Serializable;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class LoginRequest implements Serializable {
    
	private static final long serialVersionUID = 1L;
	
    @Schema(description = "email", example = "test@email.com")
    @NotBlank(message = "Email cannot be blank")
    @Email(message = "Invalid email format")
    private String email;

    @Schema(description = "password", example = "12345678")
    @NotBlank(message = "Password cannot be blank")
    //@Size(min = 6, max = 20, message = "Password must be between 6 and 20 characters")
    private String password;
    
}
