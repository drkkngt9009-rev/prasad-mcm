package com.revdau.mcm.domain;

import com.revdau.mcm.controller.constants.AppConstants;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import org.springframework.data.mongodb.core.mapping.ExplicitEncrypted;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Azure Crdentials")
public class AzureCredentials extends CloudCredentials {

	private static final long serialVersionUID = 1L;

	@NotBlank
	@Schema(description = "Azure client id", example = "client_id")
	@ExplicitEncrypted(algorithm = AppConstants.ENCRYPTION_DETERMINISTIC)
	private String clientId;
	
	@NotBlank
	@Schema(description = "Azure tenant id", example = "tenant_id")
	@ExplicitEncrypted(algorithm = AppConstants.ENCRYPTION_DETERMINISTIC)
	private String tenantId;
	
	@NotBlank
	@Schema(description = "Azure subscription id", example = "subscription_id")
	@ExplicitEncrypted(algorithm = AppConstants.ENCRYPTION_DETERMINISTIC)
	private String subscriptionId;
	
	@NotBlank
	@Schema(description = "Azure client secret", example = "client_secret")
	@ExplicitEncrypted(algorithm = AppConstants.ENCRYPTION_DETERMINISTIC)
	private String clientSecret;
}
