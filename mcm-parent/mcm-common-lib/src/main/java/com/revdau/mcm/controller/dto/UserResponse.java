package com.revdau.mcm.controller.dto;

import java.io.Serializable;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class UserResponse implements Serializable {
    
	private static final long serialVersionUID = 1L;

    @Schema(description = "id", example = "user")
    private String id;

//    @Schema(description = "mspsId", example = "msps123")
//    private String mspsId;

    @Schema(description = "subscriptionId", example = "Org123")
    private String subscriptionId;

    @Schema(description = "username", example = "username1234")
    private String username;

    @Schema(description = "password", example = "Pass@123")
    private String password;

    @Schema(description = "userType", example = "ADMIN")
    private String userType;

    @Schema(description = "firstName", example = "firstname")
    private String firstName;

    @Schema(description = "lastName", example = "lastname")
    private String lastName;

    @Schema(description = "email", example = "user@mail.com")
    private String email;

}
