package com.revdau.mcm.domain.cloud;

import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.mapping.Document;

import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import com.revdau.mcm.controller.dto.cloud.AwsCredential;
import com.revdau.mcm.controller.dto.cloud.AzureCredential;
import com.revdau.mcm.domain.AwsCurDetail;
import com.revdau.mcm.domain.BaseEntity;
import com.revdau.mcm.enums.AccountType;
import com.revdau.mcm.enums.CSP;
import com.revdau.mcm.enums.CspType;
import com.revdau.mcm.enums.StatusType;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = false)
@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, property = "csp")
@JsonSubTypes({
        @JsonSubTypes.Type(value = AwsCredential.class, name = "AWS"),
        @JsonSubTypes.Type(value = AzureCredential.class, name = "AZURE")
})
@SuperBuilder
@Document(collection = "cloud_account_info")
@CompoundIndex(name = "cloudAccountId_accountType", def = "{'cloudAccountId': 1, 'accountType': 1}")
public class CloudAccountInfo extends BaseEntity {

    @NotNull
    private CSP csp;

    private CspType cspType;

    @NotNull
    private Object credentials;

    @NotNull
    private int clientAccountId;

    @NotNull
    private String accountName;
    
    @NotNull
    @Builder.Default
    private StatusType status = StatusType.ACTIVE;

    @Email
    @NotNull
    private String ownerEmailId;

    @NotNull
    private String cloudAccountId;

	/** Default Account type GENERAL */
	@Builder.Default
	private AccountType accountType = AccountType.GENERAL;

    private AwsCurDetail awsCurDetail;

	@Schema(description = "Status, ex. In Progress, Active, Failed", example = "In progress")
	private String costSmartStatus;

	@Schema(description = "Message Corresponding to the status", example = "Cur setup failed")
	private String costSmartError;

}
