package com.revdau.mcm.domain;

import java.io.Serializable;
import java.util.Set;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@EqualsAndHashCode(callSuper = false)
/**
 * Used for AWS only
 */
public class AwsCurDetail implements Serializable {
	
	@Schema(description = "S3 Region")
	private String region;
	
	@Schema(description = "S3 bucket name", example = "mcn-cost-bucket")
	private String bucketName;
	
	@Schema(description = "S3 prefix where the cur export is srtup", example = "MCNCost/MCNCostReport")
	private String prefix;
	
	@Schema(description = "cur export name", example = "mcn-cur")
	private String exportName;
	
	/**
	 * Used to store regions for Infra accounts for forecasting job
	 */
	private Set<String> regions;
	
}
