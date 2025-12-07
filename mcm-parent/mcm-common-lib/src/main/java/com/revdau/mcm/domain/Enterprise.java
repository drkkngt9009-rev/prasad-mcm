package com.revdau.mcm.domain;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

import org.springframework.data.mongodb.core.mapping.Document;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

@Document(collection = "enterprise")
@NoArgsConstructor
@Data
@AllArgsConstructor
@SuperBuilder
public class Enterprise extends BaseEntity implements Serializable {

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;

	@NotNull
	private String name;

	@Email
	private  String email;

	private String enterpriseId;

	@Builder.Default
	private List<String> billingPlans = new ArrayList<>();
	
	
}
