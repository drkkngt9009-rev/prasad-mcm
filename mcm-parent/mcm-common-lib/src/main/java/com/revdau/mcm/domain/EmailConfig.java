package com.revdau.mcm.domain;

import com.revdau.mcm.controller.constants.AppConstants;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.ExplicitEncrypted;

@Data
@AllArgsConstructor
@NoArgsConstructor
@SuperBuilder
@Document(collection = "email_config")
public class EmailConfig extends BaseEntity{

    @ExplicitEncrypted(algorithm = AppConstants.ENCRYPTION_DETERMINISTIC)
    private String accessKey;

    @ExplicitEncrypted(algorithm = AppConstants.ENCRYPTION_DETERMINISTIC)
    private String secretKey;

    @NotNull
    private String region;

    @NotNull
    private String senderEmail;

}
