package com.revdau.mcm.domain.cloud;

import java.util.Map;

import com.revdau.mcm.domain.BaseEntity;
import com.mongodb.lang.NonNull;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = false) //Exclude BaseEntity from comparision
public abstract class BaseCloudEntity extends BaseEntity {
	private Map<String, String> tags;
	
	@NotNull
	private String accountId;
	
	@NotNull
	private CloudRegion region;
}
