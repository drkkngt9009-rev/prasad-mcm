package com.revdau.mcm.enums;

public enum StatusType {
	ACTIVE, INACTIVE, PENDING, DISABLED, DELETED, OUTOFSYNC,
	/**
	 * This is used when discovery failed with error at middleware
	 */
	SYNC_FAILED,
	
	/**
	 * This is used when the account deletion fails at middleware
	 */
	DELETION_FAILED
}
