package com.revdau.mcm.domain;

import java.io.Serializable;

import org.springframework.data.mongodb.core.mapping.Document;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

@Document(collection = "billing-plans")
@NoArgsConstructor
@Data
@AllArgsConstructor
@SuperBuilder
public class BillingPlan extends BaseEntity implements Serializable {

	private static final long serialVersionUID = 1L;

	@NotNull
	private String name;

	private int discoveryQty;
	private int provisioningQty;
	private int observabilityQty;
	
	private String orderDate;

	//@ExplicitEncrypted(algorithm = AppConstants.ENCRYPTION_DETERMINISTIC)
	private String billingStartDate;

	//@ExplicitEncrypted(algorithm = AppConstants.ENCRYPTION_DETERMINISTIC)
	private String billingEndDate;
	private String status;
	private String billingMonth;
}
