package com.revdau.mcm.domain;

import java.util.List;
import java.util.Map;

import org.springframework.data.annotation.Transient;

import com.revdau.mcm.enums.PermissionType;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

@NoArgsConstructor
@Data
@AllArgsConstructor
@SuperBuilder
public class Role extends BaseEntity {

    @NotNull
    private String name;

    private String description;
    
    /**
     * example {"DEFAULT": "R-W-U-D", 	"USER_MGMT":"R-W-U-D", .....}
     */
    @NotNull
    private Map<PermissionType, String> permissions;

    @Transient
    private List<User> users;
}
