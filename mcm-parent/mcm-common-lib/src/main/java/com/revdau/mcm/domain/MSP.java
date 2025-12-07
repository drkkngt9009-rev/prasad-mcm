package com.revdau.mcm.domain;

import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import com.revdau.mcm.enums.StatusType;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

@Document(collection = "msp")
@NoArgsConstructor
@Data
@AllArgsConstructor
@SuperBuilder
public class MSP extends BaseEntity {

	@NotNull
	@Indexed(unique = true)
	private String name;

	@NotNull
	@Indexed(unique = true)
	private String email;

	@NotNull
	@Builder.Default
	private StatusType statusType = StatusType.ACTIVE;
}
