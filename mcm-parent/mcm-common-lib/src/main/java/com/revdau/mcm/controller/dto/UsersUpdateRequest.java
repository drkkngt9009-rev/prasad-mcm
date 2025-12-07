package com.revdau.mcm.controller.dto;

import java.io.Serializable;
import java.util.Map;

import com.revdau.mcm.enums.StatusType;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@Builder
@NoArgsConstructor
public class UsersUpdateRequest implements Serializable {
    
	private static final long serialVersionUID = 1L;

    @Schema(description = "firstName", example = "Test")
    @NotBlank(message = "firstName cannot be blank")
    private String firstName;

    @Schema(description = "lastName", example = "User")
    private String lastName;

    @Schema(description = "email", example = "Test@gmail.com",format = "email" )
    @Email
    @NotBlank(message = "Email cannot be blank")
    private String email;

    @Schema(description = "role id", example = "Rol123")
    @NotBlank(message = "roleId cannot be blank")
    private String roleId;

    private StatusType statusType;

    @Schema(description = "User Preferences ", example = "")
    private Map<String, String> userPreferences;

}
