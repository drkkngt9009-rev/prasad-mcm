package com.revdau.mcm.controller.dto.cloud;

import org.springframework.data.mongodb.core.mapping.ExplicitEncrypted;

import com.revdau.mcm.controller.constants.AppConstants;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class AwsCredential {

    @ExplicitEncrypted(algorithm = AppConstants.ENCRYPTION_DETERMINISTIC)
    @NotNull
    @NotBlank
    private String accessKey;

    @ExplicitEncrypted(algorithm = AppConstants.ENCRYPTION_DETERMINISTIC)
    @NotNull
    @NotBlank
    private String secretKey;

	@ExplicitEncrypted(algorithm = AppConstants.ENCRYPTION_DETERMINISTIC)
	private String sessionToken;
}
