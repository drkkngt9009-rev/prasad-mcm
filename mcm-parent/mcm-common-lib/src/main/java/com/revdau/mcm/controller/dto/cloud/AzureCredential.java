package com.revdau.mcm.controller.dto.cloud;

import com.revdau.mcm.controller.constants.AppConstants;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.mongodb.core.mapping.ExplicitEncrypted;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class AzureCredential {

    @ExplicitEncrypted(algorithm = AppConstants.ENCRYPTION_DETERMINISTIC)
    @NotNull
    @NotBlank
    private String clientId;

    @ExplicitEncrypted(algorithm = AppConstants.ENCRYPTION_DETERMINISTIC)
    @NotNull
    @NotBlank
    private String clientSecret;

    @ExplicitEncrypted(algorithm = AppConstants.ENCRYPTION_DETERMINISTIC)
    @NotNull
    @NotBlank
    private String tenantId;

    @ExplicitEncrypted(algorithm = AppConstants.ENCRYPTION_DETERMINISTIC)
    @NotNull
    @NotBlank
    private String subscriptionId;
}
