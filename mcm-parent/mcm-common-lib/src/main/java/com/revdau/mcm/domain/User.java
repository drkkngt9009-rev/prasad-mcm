package com.revdau.mcm.domain;

import java.time.Instant;

import org.springframework.data.mongodb.core.index.Indexed;

import com.revdau.mcm.enums.StatusType;
import com.revdau.mcm.enums.UserType;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

@NoArgsConstructor
@Data
@AllArgsConstructor
@SuperBuilder
public class User extends BaseEntity {

	@NotNull
	@Indexed(unique = true)
	private String username;

	@NotNull
	@Indexed(unique = true)
	private String email;

	@NotNull
	private String firstName;

	private String lastName;

	@NotNull
	private String password;

	@NotNull
	private Role role;

	@NotNull
	private UserType userType;

	@NotNull
	@Builder.Default
	private StatusType statusType = StatusType.ACTIVE;

	private boolean changePwdNeeded;

	private Instant pwdExpiryDate;
	
	private Instant lastloggedIn;

	private boolean emailVerified;
}
