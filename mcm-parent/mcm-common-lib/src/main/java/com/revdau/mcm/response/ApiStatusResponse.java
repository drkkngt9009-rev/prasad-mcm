package com.revdau.mcm.response;

import java.io.Serializable;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
/**
 * This class will be used for common API response containing message string and boolean status
 */
public class ApiStatusResponse implements Serializable {

	private static final long serialVersionUID = 1L;

	private String message;
	private boolean status;

}
