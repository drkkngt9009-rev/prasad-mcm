package com.revdau.mcm.enums;

/**
 * Enums for different permission types in Role->rbacContext table
 */
public enum PermissionType {
	DEFAULT, USER_MGMT, NETWORK_MGMT, K8S_MGMT, SUBSCRIPTION_MGMT, SYSTEM_MGMT;
	
	public static PermissionType convertToEnum(String val) {
		for(PermissionType value : values()) {
			if(value.name().equals(val)) {
				return value;
			}
		}
		return null;
	}
	
}