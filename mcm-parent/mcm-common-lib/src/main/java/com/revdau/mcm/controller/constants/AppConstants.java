package com.revdau.mcm.controller.constants;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

import com.revdau.mcm.enums.CSP;
import com.revdau.mcm.enums.PermissionType;


public class AppConstants {

	private AppConstants() {
	}

	public static final String BEARER_STRING = "Bearer " ;
	public static final String CUSTOM_AUTH_HEADER = "X-Auth-Token";
	public static final String AUTH_HEADER = "Authorization";
	
	public static final String[] PUBLIC_PATHS = {
		    "/auth/**",
		    "/mcn-docs/**",
		    "/mcn-costsmart-docs/**",
		    "/mcn/**",
		    "/broker-info/**",
		    "/elastic-search/**",
		    "hello/**",
			/*
			 * "cloud-cost/**", "cloud-forecast/**", "mcn-subscription-cost/**"
			 */
		};
	public static final Map<String, PermissionType> PERMISSIONS_MAPPING;
	public static final String SUBSCRIPTION_ALL = "ALL";
	public static final String REFRESH_TOKEN_STRING = "refreshToken";
	public static final String TOKEN_TYPE = "tokenType";
	public static final String SESSION_ID = "SESSION_ID";
	public static final String TAG_ID = "TAG_ID";
	public static final String LOG_PREFIX = "PREFIX";
	public static final String JOB_NAME = "JOB_NAME";
	public static final String SYSTEM_USER = "System";
	public static final String ADMIN_PERMISSION = "R-W-U-D";
	public static final String ENCRYPTION_DETERMINISTIC = "AEAD_AES_256_CBC_HMAC_SHA_512-Deterministic";
	public static final String ALTKEY_SECRET_DATA = "secret";
	public static final int TEMP_PWD_EXP_DAYS = 1;
	public static final int PASSWORD_MAX_SIZE = 15;
	public static final String KEYCLOAK_AUTH_PROVIDER = "keycloak";
	
	public static final String TENANT_ID_KEY = "tenantId";
	public static final String USER_TYPE_KEY = "userType";
	public static final String USER_PREFRENCES_KEY = "userPreferences";
	public static final String LAST_LOGGED_IN_KEY = "lastLoggedIn";
	public static final String UPDATE_PASSWORD_KEY = "UPDATE_PASSWORD";
	public static final String CREATED_AT_KEY = "createdAt";
	public static final String CREATED_BY_KEY = "createdBy";
	public static final String UPDATED_AT_KEY = "updatedAtTime";
	public static final String UPDATED_BY_KEY = "updatedBy";
	public static final String RECORD_TYPE_KEY = "_type";
	public static final String PWD_EXP_DATE_KEY = "pwdExpiryDate";

	public static final String STATUS_TYPE_KEY = "statusType";
	public static final String SEPARATOR_PIPE = "|";
	public static final String SEPARATOR_COLON = ":";
	public static final String COMMA = ",";
	public static final String FULL_STOP = ".";
	
	
	public static final String ROLE_MCN_ADMIN = "mcn-Admin";
	public static final String ROLE_MCN_VIEWER = "mcn-Viewer";
	public static final List<String> DEFAULT_MCN_ROLES = List.of(ROLE_MCN_ADMIN, ROLE_MCN_VIEWER); 
	public static final List<String> ROLES_KK_ADMIN = List.of("manage-users", "view-users", "query-users", "view-clients", "query-clients", "view-realm", "manage-realm");
	public static final List<String> ROLES_KK_VIEWERS = List.of("view-users", "query-users", "view-clients", "query-clients", "view-realm");
	
	public static final String ROLE_PREFIX_MCN = "mcm-";

	public static final String READ_PERMISSION = "R";
	
	public static final String AZURE_AMI_REGION = "AZURE";

	/**Codes for Controller Error/INFO/Warning response*/
	public static final String ERROR_DATA_NOT_FOUND = "ERROR_DATA_NOT_FOUND";
	public static final String ERROR_DATA_ALREADY_EXISTS = "ERROR_DATA_ALREADY_EXISTS";
	public static final String ERROR_BAD_REQUEST = "ERROR_BAD_REQUEST";
	public static final String ERROR_INTERNAL_SERVER = "INTERNAL_SERVER_ERROR";
	public static final String ERROR_NOT_SUPPORTED = "ERROR_NOT_SUPPORTED";
	public static final String ERROR_TUNNEL_PROVISION = "ERROR_TUNNEL_PROVISION";
	public static final String ERROR_SUBSCRIPTION_EXPIRED = "SUBSCRIPTION_EXPIRED";
	public static final String ERROR_COST_SMART_SUBSCRIPTION = "ERROR_COST_SMART_SUBSCRIPTION";
	public static final String ERROR_SUBSCRIPTION_NOT_INITIALIZED = "SUBSCRIPTION_NOT_INITIALIZED";
	public static final String ERROR_SUBSCRIPTION_NOT_FOUND = "Subscription not found.";
	public static final String ERROR_VPC_LIMIT_REACHED = "VPC limit reached.";
	public static final String ERR_SUBSCRIPTION_ACTIVATION_FAILED = "ERR_SUBSCRIPTION_ACTIVATION_FAILED";
	public static final String ERROR_LOGIN = "ERROR_LOGIN";
	
	public static final String MESSAGE_SUBSCRIPTION_EXPIRED = "Subscription is expired";
	
	public static final String ERROR_RECORD_NOT_UPDATABLE = "Record does not have update permission";
	public static final String ERROR_RECORD_NOT_DELETABLE = "Record does not have delete permission";

	public static final long HEART_BEAT_MISS_COUNT = 500;
	
	public static final String ROOT_USER_EMAIL = "root_mcn_user@izo.mcn.com";
	
	public static final String HEADER_TENANT_ID = "X-TenantId";
	public static final String HEADER_CLIENT = "client";

	public static final int NTP_PORT = 123;
	public static final String NTP_SERVER = "time.google.com";

	public static final String TIME_API_URL= "https://timeapi.io/api/Time/current/zone?timeZone=UTC";

	public static final String ERROR_CODE_UNAUTHORIZED = "UNAUTHORIZED";
	public static final String ERROR_CODE_CHANGE_PWD = "ERROR_CHANGE_PWD";

	public static final String ERROR_MSG_OLD_NEW_PWD_SAME = "Old and new password is same";

	public static final String IN_PROGRESS = "IN_PROGRESS";
	public static final String COMPLETED = "COMPLETED";
	public static final String OUTOFSYNC = "OUTOFSYNC";
	public static final String SYNC_FAILED = "SYNC_FAILED";
	public static final String FAILED = "FAILED";
	public static final String SUCCESS = "SUCCESS";
	public static final String DELETION_FAILED = "DELETION_FAILED";
	
	public static final  String GATEWAY_SUBNET = "GATEWAY_SUBNET";
	public static final String MCC_GATEWAY_SUBNET = "MCC_GATEWAY_SUBNET";

	//Middleware errors
	public static final String MW_ACCOUNT_EXISTS_MSG = "Cloud account already exists";
			
	public static final List<CSP> SUPPORTED_CSP_LIST = List.of(CSP.AWS, CSP.Azure);
	
	public static final  String DISCOVERY_FAILURE_TAG_PROVISION = "Last Discovery failed/skipped for 'Provision Creation Inventory Update', Please reinitiate the discovery";
	public static final String DISCOVERY_FAILURE_TAG_EDIT = "Last Discovery failed/skipped for 'Provision Edit Inventory Update', Please reinitiate the discovery";
	public static final  String DISCOVERY_FAILURE_TAG_DELETE = "Last Discovery failed/skipped for 'Provision Delete Inventory Update' , Please reinitiate the discovery";
	public static final String DISCOVERY_FAILURE = "Last discovery failed, Please reinitiate the discovery";
	
	
	//Billing batch related constants
	public static final String PROJECT_IZOMCN = "IZOMCN";
	public static final String PROJECT_IZOMCN_INFRA = "IZOMCN-INFRA";

	public static final String IZOMCN_INFRA_ACCOUNT_NAME = "IZO MCN Orchestrator Account";

	public static final String PROJECT_IZOMCN_INFRA_TAG_ID = "68dba187d7411e4a3b465203";
	public static final String MCN_NAME = "Name";
	public static final String MCN_TAG_ID = "TagId";
	public static final String MCN_TAG_NAME = "TagName";
	public static final String IZOMCN_INFRA_TAG_NAME = "IZO MCN Orchestrator Account";

	public static final String PROJECT_KEY_AWS = "user_project";
	public static final String PROJECT_KEY_AZURE = "Project";
	public static final String PROJECT_KEY = "Project";

	public static final String DIRECT_COST = "DIRECT_COST";
	public static final String TRANSFER_COST = "TRANSFER_COST";
	public static final String OTHER = "Other";
	
	static {
		PERMISSIONS_MAPPING = new HashMap<>();
		PERMISSIONS_MAPPING.put("/user", PermissionType.USER_MGMT);
		PERMISSIONS_MAPPING.put("/role", PermissionType.USER_MGMT);
		PERMISSIONS_MAPPING.put("/userrole", PermissionType.USER_MGMT);
		PERMISSIONS_MAPPING.put("/subscription", PermissionType.USER_MGMT);
		PERMISSIONS_MAPPING.put("/cloud-account", PermissionType.USER_MGMT);
		PERMISSIONS_MAPPING.put("/cloud-account/v2", PermissionType.USER_MGMT);
		PERMISSIONS_MAPPING.put("/scheduler",PermissionType.SYSTEM_MGMT);
		PERMISSIONS_MAPPING.put("/smtp",PermissionType.SYSTEM_MGMT);
		PERMISSIONS_MAPPING.put("/network-discovery",PermissionType.NETWORK_MGMT);

		PERMISSIONS_MAPPING.put("/clusterInfo", PermissionType.K8S_MGMT);
		PERMISSIONS_MAPPING.put("/cloud-asset", PermissionType.NETWORK_MGMT);
		PERMISSIONS_MAPPING.put("/tag", PermissionType.NETWORK_MGMT);
		PERMISSIONS_MAPPING.put("/topology", PermissionType.NETWORK_MGMT);
		PERMISSIONS_MAPPING.put("/cloud-image", PermissionType.NETWORK_MGMT);
		PERMISSIONS_MAPPING.put("/email-config",PermissionType.SYSTEM_MGMT);

		PERMISSIONS_MAPPING.put("/cluster-asset",PermissionType.K8S_MGMT);
		PERMISSIONS_MAPPING.put("/k8s-discovery",PermissionType.K8S_MGMT);
	}
	
	public static final Map<String, Pattern> AWS_RESOURCE_PATTERNS = new HashMap<>();
	static {
		//AWS resource patterns
		AWS_RESOURCE_PATTERNS.put("EC2", Pattern.compile("^i-[0-9a-f]{8,17}$", Pattern.CASE_INSENSITIVE)); //EC2
        AWS_RESOURCE_PATTERNS.put("EBS Volume", Pattern.compile("^vol-[0-9a-f]{8,17}$", Pattern.CASE_INSENSITIVE)); //EBS volume
        AWS_RESOURCE_PATTERNS.put("Elastic IP", Pattern.compile("^(arn:aws:ec2:[a-z0-9-]+:\\d+:elastic-ip/)?eipalloc-[0-9a-f]{8,17}$", Pattern.CASE_INSENSITIVE));
        AWS_RESOURCE_PATTERNS.put("Direct Connect", Pattern.compile("^arn:aws:directconnect:.*", Pattern.CASE_INSENSITIVE)); //Direct connect

		AWS_RESOURCE_PATTERNS.put("Network Interface",
			Pattern.compile("^(arn:aws:ec2:[a-z0-9-]+:\\d+:network-interface/)?eni-[0-9a-f]{8,17}$",
				Pattern.CASE_INSENSITIVE));

		/*
		 * AWS_RESOURCE_PATTERNS.put("Snapshot",
		 * Pattern.compile("^(arn:aws:ec2:[a-z0-9-]+:\\d+:snapshot/)?snap-[0-9a-f]{8,17}$",
		 * Pattern.CASE_INSENSITIVE)); AWS_RESOURCE_PATTERNS.put("Network Interface",
		 * Pattern.compile("^(arn:aws:ec2:[a-z0-9-]+:\\d+:network-interface/)?eni-[0-9a-f]{8,17}$",
		 * Pattern.CASE_INSENSITIVE)); AWS_RESOURCE_PATTERNS.put("Elastic Load Balancer",
		 * Pattern.compile("^arn:aws:elasticloadbalancing:[a-z0-9-]+:\\d+:loadbalancer/.*$",
		 * Pattern.CASE_INSENSITIVE));
		 */
	}
	
	public static final Map<String, Pattern> AZURE_RESOURCE_PATTERNS = new HashMap<>();
	static {
	    AZURE_RESOURCE_PATTERNS.put("VM",
	            Pattern.compile(".*/providers/microsoft\\.compute/virtualmachines/[^/]+$", Pattern.CASE_INSENSITIVE)); //VM
	    AZURE_RESOURCE_PATTERNS.put("Disk",
			Pattern.compile(".*/providers/microsoft\\.compute/disks/[^/]+$",
				Pattern.CASE_INSENSITIVE)); // storage
	    AZURE_RESOURCE_PATTERNS.put("Public IP",
	            Pattern.compile(".*/providers/microsoft\\.network/publicipaddresses/[^/]+$", Pattern.CASE_INSENSITIVE)); //Public IP
	    AZURE_RESOURCE_PATTERNS.put("Express Route",
	    	    Pattern.compile(".*/providers/microsoft\\.network/expressroutecircuits/[^/]+$", Pattern.CASE_INSENSITIVE)); //ExpressRoute
	    
	    //AZURE_RESOURCE_PATTERNS.put("Virtual Network", Pattern.compile(".*/providers/microsoft\\.network/virtualnetworks/[^/]+$", Pattern.CASE_INSENSITIVE)); // Virtual n/w
	    //AZURE_RESOURCE_PATTERNS.put("AKS Cluster", Pattern.compile(".*/providers/microsoft\\.containerservice/managedclusters/[^/]+$", Pattern.CASE_INSENSITIVE)); //AKS
	}
	
	public static final String AMAZON_S3 = "AmazonS3";
	public static final String COMPUTE = "Compute";
	public static final String STORAGE = "Storage";
	public static final String NETWORK = "Network";

	public static final Map<String, String> SERVICE_MAP = new HashMap<>();
	static {
		SERVICE_MAP.put("VM", COMPUTE);
		SERVICE_MAP.put("Disk", STORAGE);
		SERVICE_MAP.put("Public IP", NETWORK);
		SERVICE_MAP.put("Express Route", NETWORK);
		
		SERVICE_MAP.put("EC2", COMPUTE);
		SERVICE_MAP.put("EBS Volume", STORAGE);
		SERVICE_MAP.put("Elastic IP", NETWORK);
		SERVICE_MAP.put("Direct Connect", NETWORK);
		SERVICE_MAP.put("Network Interface", NETWORK);
		SERVICE_MAP.put(AMAZON_S3, STORAGE);
	}

	public static final String INR = "INR";
	public static final String USD = "USD";

	public static final String COST_SMART_SKU_NAME = "Costsmart";

	public static final String TAG_ALLOCATION_ACTION_REQUIRED = "Action Required";
	public static final String TAG_ALLOCATION_FAILED = "Failed";
	public static final String TAG_ALLOCATION_SUCCESS = "Success";
	public static final String COST_SMART_KEYCLOAK_USER = "user@costsmart.com";
}
