package com.revdau.mcm.controller.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.Map;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class RoleResponse implements Serializable {
    
	private static final long serialVersionUID = 1L;
	

    @Schema(description = "id", example = "id")
    private String id;

    @Schema(description = "name", example = "Test")
    private String name;

    @Schema(description = "description", example = "description")
    private String description;

    @Schema(description = "permissions", example = "permissions")
    private Map<String, Object> permissions;

}
