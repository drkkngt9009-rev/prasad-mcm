package com.revdau.mcm.controller.dto.cloud;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CloudAccountInfoUpdate {

    @NotNull
    private String accountName;

    @NotNull
    private boolean accountDisabled;

    @NotNull
    @Schema(description = "Base entity with common properties", oneOf = {AwsCredential.class, AzureCredential.class})
    private Object credentials;
}
