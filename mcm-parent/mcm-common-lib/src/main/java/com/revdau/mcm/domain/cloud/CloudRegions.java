package com.revdau.mcm.domain.cloud;

import java.util.HashSet;
import java.util.Set;

import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import com.revdau.mcm.domain.BaseEntity;
import com.mongodb.lang.NonNull;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

@Data
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
@EqualsAndHashCode(callSuper = false)

@Document(collection = "regions")
public class CloudRegions extends BaseEntity{

	@Indexed(unique = true)
	@Schema(description = "This is CloudAccountInfo.cloudAccountId")
	@NonNull
	private String accountId; 
	
	@Builder.Default
	private Set<CloudRegion> regions = new HashSet<>();
}