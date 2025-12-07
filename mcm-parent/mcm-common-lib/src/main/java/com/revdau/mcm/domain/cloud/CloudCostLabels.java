package com.revdau.mcm.domain.cloud;

import java.io.Serializable;
import java.util.Map;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.FieldType;
import org.springframework.data.mongodb.core.mapping.MongoId;

import com.mongodb.lang.NonNull;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

@Data
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
@EqualsAndHashCode(callSuper = false)

@Document(collection = "cost-labels")
@CompoundIndex(name = "cloudAccountId_resourceId", def = "{'cloudAccountId': 1, 'resourceId': 1}")
public class CloudCostLabels implements Serializable{

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;

	@MongoId(targetType = FieldType.OBJECT_ID)
	@Id
	private String id;
	
	@Schema(description = "Cloud resource id")
	@NonNull
	private String resourceId; 
	
	@NotNull
	private String cloudAccountId; 
	
	private Map<String, String> labels;
}