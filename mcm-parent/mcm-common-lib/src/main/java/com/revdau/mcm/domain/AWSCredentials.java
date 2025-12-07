package com.revdau.mcm.domain;

import com.revdau.mcm.controller.constants.AppConstants;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.mongodb.core.mapping.ExplicitEncrypted;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Schema(description = "AWS Crdentials")
public class AWSCredentials extends CloudCredentials {
	
	private static final long serialVersionUID = 1L;

	@NotBlank
	@Schema(description = "AWS secret key", example = "secret_key")
	@ExplicitEncrypted(algorithm = AppConstants.ENCRYPTION_DETERMINISTIC)
	private String secretKey;
	
	@NotBlank
	@Schema(description = "AWS access key", example = "access_key")
	@ExplicitEncrypted(algorithm = AppConstants.ENCRYPTION_DETERMINISTIC)
	private String accessKey;
	
	@NotBlank
	@Schema(description = "AWS account id", example = "account_id")
	@ExplicitEncrypted(algorithm = AppConstants.ENCRYPTION_DETERMINISTIC)
	private String accountId;
}
