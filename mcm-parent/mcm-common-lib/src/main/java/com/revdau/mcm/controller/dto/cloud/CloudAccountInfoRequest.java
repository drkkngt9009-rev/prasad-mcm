package com.revdau.mcm.controller.dto.cloud;

import com.revdau.mcm.enums.CSP;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CloudAccountInfoRequest {

    @NotNull
    private CSP csp;

    @NotNull
    private String accountName;

    @NotNull
    @Schema(description = "Base entity with common properties", oneOf = {AwsCredential.class, AzureCredential.class})
    private Object credentials;

}
