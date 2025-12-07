package com.revdau.mcm.controller.dto;

import com.revdau.mcm.enums.PermissionType;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.Map;

@Data
@AllArgsConstructor
@Builder
@NoArgsConstructor
public class RoleRequest implements Serializable {
    
	private static final long serialVersionUID = 1L;

    @Schema(description = "name", example = "Test name")
    @NotBlank(message = "name cannot be blank")
    private String name;

    @Schema(description = "description", example = "Description")
    private String description;

    /**
     * example {"DEFAULT": "R-W-U-D", 	"USER_MGMT":"R-W-U-D"}
     */
    @Schema(description = "Permissions json", example = "{\"DEFAULT\": \"R-W-U-D\", \"USER_MGMT\":\"R-W-U-D\"}")
    @NotNull(message = "permissions cannot be null")
    private Map<PermissionType, String> permissions;

}
