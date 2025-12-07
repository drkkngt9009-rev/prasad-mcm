package com.revdau.mcm.domain;

import java.io.Serializable;
import java.time.Instant;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotNull;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.FieldType;
import org.springframework.data.mongodb.core.mapping.MongoId;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;
import com.revdau.mcm.enums.RecordPermission;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

@Data @NoArgsConstructor @AllArgsConstructor @SuperBuilder
@JsonInclude(Include.NON_NULL)
@JsonIgnoreProperties(value = { "target", "source", "password" })
public abstract class BaseEntity implements Serializable {

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;

	@MongoId(targetType = FieldType.OBJECT_ID)
	@Id
	private String id;
	
	private Instant createdAt;

	private String createdBy;

	private Instant updatedAt;

	private String updatedBy;
	
	/**
	 * tenantId is enterpriseId for Enterprise data, it is msp_mspId for MSP data
	 */
	@NotNull
	private String tenantId;

	@JsonProperty("_type")
	@Builder.Default
	private RecordPermission _type = RecordPermission.UPDATABLE_DELETABLE;
	
}
