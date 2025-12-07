package com.revdau.mcm.service;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import com.revdau.mcm.controller.constants.AppConstants;
import com.revdau.mcm.controller.dto.cloud.AwsCredential;
import com.revdau.mcm.domain.AwsCurDetail;
import com.revdau.mcm.domain.cloud.CloudAccountInfo;
import com.revdau.mcm.exceptions.CustomException;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.AwsCredentials;
import software.amazon.awssdk.auth.credentials.AwsSessionCredentials;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.bcmdataexports.BcmDataExportsClient;
import software.amazon.awssdk.services.bcmdataexports.model.CreateExportRequest;
import software.amazon.awssdk.services.bcmdataexports.model.CreateExportResponse;
import software.amazon.awssdk.services.bcmdataexports.model.DataQuery;
import software.amazon.awssdk.services.bcmdataexports.model.DeleteExportRequest;
import software.amazon.awssdk.services.bcmdataexports.model.DeleteExportResponse;
import software.amazon.awssdk.services.bcmdataexports.model.DestinationConfigurations;
import software.amazon.awssdk.services.bcmdataexports.model.Export;
import software.amazon.awssdk.services.bcmdataexports.model.ExportReference;
import software.amazon.awssdk.services.bcmdataexports.model.GetExportRequest;
import software.amazon.awssdk.services.bcmdataexports.model.GetExportResponse;
import software.amazon.awssdk.services.bcmdataexports.model.ListExportsRequest;
import software.amazon.awssdk.services.bcmdataexports.model.ListExportsResponse;
import software.amazon.awssdk.services.bcmdataexports.model.RefreshCadence;
import software.amazon.awssdk.services.bcmdataexports.model.S3Destination;
import software.amazon.awssdk.services.bcmdataexports.model.S3OutputConfigurations;
import software.amazon.awssdk.services.costexplorer.CostExplorerClient;
import software.amazon.awssdk.services.costexplorer.model.CostAllocationTag;
import software.amazon.awssdk.services.costexplorer.model.CostAllocationTagStatus;
import software.amazon.awssdk.services.costexplorer.model.CostAllocationTagStatusEntry;
import software.amazon.awssdk.services.costexplorer.model.ListCostAllocationTagsRequest;
import software.amazon.awssdk.services.costexplorer.model.ListCostAllocationTagsResponse;
import software.amazon.awssdk.services.costexplorer.model.UpdateCostAllocationTagsStatusRequest;
import software.amazon.awssdk.services.costexplorer.model.UpdateCostAllocationTagsStatusResponse;
import software.amazon.awssdk.services.organizations.OrganizationsClient;
import software.amazon.awssdk.services.organizations.model.DescribeOrganizationRequest;
import software.amazon.awssdk.services.organizations.model.DescribeOrganizationResponse;
import software.amazon.awssdk.services.organizations.model.OrganizationsException;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.CreateBucketRequest;
import software.amazon.awssdk.services.s3.model.DeleteBucketRequest;
import software.amazon.awssdk.services.s3.model.DeleteObjectRequest;
import software.amazon.awssdk.services.s3.model.HeadBucketRequest;
import software.amazon.awssdk.services.s3.model.ListObjectsV2Request;
import software.amazon.awssdk.services.s3.model.ListObjectsV2Response;
import software.amazon.awssdk.services.s3.model.PutBucketPolicyRequest;
import software.amazon.awssdk.services.s3.model.PutBucketTaggingRequest;
import software.amazon.awssdk.services.s3.model.S3Exception;
import software.amazon.awssdk.services.s3.model.S3Object;
import software.amazon.awssdk.services.s3.model.Tag;
import software.amazon.awssdk.services.s3.model.Tagging;

@Slf4j
@Service
@RequiredArgsConstructor
public class AwsCommonService {

	public static final List<String> COST_ALLOCATION_TAGS = List.of(AppConstants.MCN_NAME,
		AppConstants.PROJECT_KEY, AppConstants.MCN_TAG_ID, AppConstants.MCN_TAG_NAME);

    /**
     * This method returns s3Client for the AWS cur's s3 bucket region
     * @param acc
     * @return
     */
    public S3Client s3Client(CloudAccountInfo acc) {
        return S3Client.builder()
                .region(Region.of(acc.getAwsCurDetail().getRegion())) // e.g., "ap-south-1"
                .credentialsProvider(StaticCredentialsProvider.create(awsBasicCredentials(acc)))
                .build();
    }
    
    /**
     * This method returns s3Client for given region
     * @param acc
     * @param region
     * @return
     */
    public S3Client s3Client(CloudAccountInfo acc, Region region) {
        return S3Client.builder()
                .region(region) // e.g., "ap-south-1"
                .credentialsProvider(StaticCredentialsProvider.create(awsBasicCredentials(acc)))
                .build();
    }
    
    /**
	 * This method will return AwsBasicCredentials from AWS sdk
	 * 
	 * @param acc
	 * @return
	 */
	public AwsCredentials awsBasicCredentials(CloudAccountInfo acc) {
    	AwsCredential awsCredentials = (AwsCredential) acc.getCredentials();

		if (StringUtils.isNotBlank(awsCredentials.getSessionToken())) {
			return AwsSessionCredentials.create(awsCredentials.getAccessKey(),
				awsCredentials.getSecretKey(), awsCredentials.getSessionToken());
		} else {
			return AwsBasicCredentials.create(awsCredentials.getAccessKey(),
				awsCredentials.getSecretKey());
		}
    }
    
    /**
     * This method sets up the cur export
     * @param acc
     * @param bucketName
     * @param s3Prefix
     * @param reportName
     * @param s3Region
     * @param curRegion
     */
    public void setupCUR(CloudAccountInfo acc, String bucketName, String s3Prefix, String reportName, String s3Region, String curRegion) {
		AwsCurDetail awsCurDetail = new AwsCurDetail();

    	try {
			createBucketIfMissing(acc, bucketName, s3Prefix, s3Region);

            BcmDataExportsClient client = BcmDataExportsClient.builder()
                    .region(Region.of(curRegion))
                    .credentialsProvider(StaticCredentialsProvider.create(awsBasicCredentials(acc)))
                    .build();
            
			awsCurDetail = isCurAlreadyConfigured(client, acc, bucketName, s3Prefix, reportName);
            
            if (awsCurDetail != null) {
                log.debug("CUR already configured with export name : {}", reportName);
            } else {
            	log.debug("CUR doesn't exist, new one will be created.");
            	
            	awsCurDetail = createCur(client, bucketName, s3Prefix, reportName, s3Region);
				log.debug(
					"CUR report definition created for bucket : {}, s3Prefix : {}, export name : {}",
					bucketName, s3Prefix, reportName);
            }
            
		} catch (Exception e) {
			String message = String.format("Some exception occurred in setting up cur for account : %s, error : %s", acc.getCloudAccountId(), e.getMessage());
			log.error(message, e);

			if (awsCurDetail == null) {
				awsCurDetail = new AwsCurDetail();
			}
			acc.setCostSmartStatus(AppConstants.TAG_ALLOCATION_FAILED);
			acc.setCostSmartError("Cur setup failed : " + e.getMessage());
		}
		acc.setAwsCurDetail(awsCurDetail);
    }

    
   /**
    * This method check if the cur export already exists
    * @param client
    * @param acc
    * @param bucketName
    * @param s3Prefix
    * @param reportName
    * @return
    */
    private AwsCurDetail isCurAlreadyConfigured(BcmDataExportsClient client, CloudAccountInfo acc, String bucketName, String s3Prefix, 
    		String reportName) {
    	
		try {
			// List all exports in the account
			ListExportsResponse listResponse = client.listExports(ListExportsRequest.builder().build());

			if (listResponse.exports().isEmpty()) {
				return null;
			}
			for (ExportReference summary : listResponse.exports()) {
				log.debug("Export name: " + summary.exportName());

				if (reportName.equals(summary.exportName())) {
					// Get full export details
					GetExportResponse exportResponse = client
							.getExport(GetExportRequest.builder().exportArn(summary.exportArn()).build());

					Export export = exportResponse.export();

					if (export.destinationConfigurations() != null
							&& export.destinationConfigurations().s3Destination() != null) {

						S3Destination s3 = export.destinationConfigurations().s3Destination();

						AwsCurDetail curDetail = AwsCurDetail.builder()
								.bucketName(s3.s3Bucket())
								.prefix(s3.s3Prefix())
								.region(s3.s3Region())
								.exportName(reportName)
								.build();
						log.debug("AWS cur object : {}", curDetail);
						return curDetail;
					} 
				}
			}
		} catch (Exception e) {
            log.error("Failed to list CUR definitions", e);
        }
        return null;
    }
    

    /**
     * This method will export cur setup
     * @param client
     * @param bucket
     * @param prefix
     * @param reportName
     * @param s3Region
     * @return
     */
	private AwsCurDetail createCur(BcmDataExportsClient client, String bucket, String prefix,
			String reportName, String s3Region) {
		Map<String, String> configs = new HashMap<>();
		configs.put("TIME_GRANULARITY", "DAILY");
		configs.put("INCLUDE_RESOURCES", "TRUE");

		DataQuery dataQuery = DataQuery.builder()
			.queryStatement(
				"SELECT product_region_code, identity_line_item_id, line_item_resource_id, line_item_product_code, identity_time_interval,"
					+ " line_item_unblended_cost, pricing_currency, pricing_unit, line_item_usage_amount, line_item_usage_type, "
					+ " product_product_family, resource_tags, product"
					+ " FROM COST_AND_USAGE_REPORT")
			.tableConfigurations(Map.of("COST_AND_USAGE_REPORT", configs))
			.build();

		S3OutputConfigurations outputConfig = S3OutputConfigurations.builder().compression("GZIP").format("TEXT_OR_CSV")
				.outputType("CUSTOM").overwrite("OVERWRITE_REPORT").build();

		S3Destination s3 = S3Destination.builder()
			.s3Bucket(bucket)
			.s3Prefix(prefix)
			.s3Region(s3Region)
			.s3OutputConfigurations(outputConfig)
			.build();

		DestinationConfigurations destConfigs = DestinationConfigurations.builder().s3Destination(s3).build();

		Export export = Export.builder()
			.dataQuery(dataQuery)
			.description("CUR export example")
			.destinationConfigurations(destConfigs)
			.name(reportName)
			.refreshCadence(RefreshCadence.builder().frequency("SYNCHRONOUS").build())
			.build();

		CreateExportRequest request = CreateExportRequest.builder().export(export).build();

		CreateExportResponse response = client.createExport(request);
		
		log.debug("Cur Export successfull with ARN : {}", response.exportArn());
		
		if(response.exportArn() == null) {
			return null;
		}
		
		return AwsCurDetail.builder()
				.bucketName(bucket)
				.prefix(prefix)
				.region(s3.s3Region())
				.exportName(reportName)
				.build();
	}

	/**
	 * This method with check if the bucket exists, if not then create new one
	 * @param acc
	 * @param bucketName
	 * @param s3Prefix
	 * @param s3Region
	 */
    private void createBucketIfMissing(CloudAccountInfo acc, String bucketName, String s3Prefix, String s3Region) {
    	Region bucketRegion = Region.of(s3Region);
    	S3Client s3Client = s3Client(acc, bucketRegion);
        try {
        	s3Client.headBucket(HeadBucketRequest.builder().bucket(bucketName).build());
            log.debug("Bucket {} already exists.", bucketName);

			applyTagsToBucket(s3Client, bucketName);

        } catch (S3Exception e) {
            log.debug("Creating S3 bucket : {}", bucketName);
            CreateBucketRequest createBucketRequest = null;
            
            if (bucketRegion.equals(Region.US_EAST_1)) {
                // us-east-1 does not accept a location constraint
				createBucketRequest = CreateBucketRequest.builder()
					.bucket(bucketName)
					.build();

            } else {
				createBucketRequest = CreateBucketRequest.builder()
					.bucket(bucketName)
					.createBucketConfiguration(cfg -> cfg.locationConstraint(bucketRegion.id())
						.build())
					.build();
            }
            
            s3Client.createBucket(createBucketRequest);
            log.debug("Bucket : {} created in region : {}.", bucketName, bucketRegion.id());
            
			applyTagsToBucket(s3Client, bucketName);

            setCurBucketPolicy(s3Client, bucketName, s3Prefix);
        }
    }
    
    /**
     * This will set bucket permissions to allow CUR export
     * @param s3Client
     * @param bucketName
     * @param prefix
     */
    public void setCurBucketPolicy(S3Client s3Client, String bucketName, String prefix) {
    	log.debug("Start setting Bucket {} policy for cur", bucketName);
        String policy = 
        		"{\r\n"
        		+ "  \"Version\": \"2012-10-17\",\r\n"
        		+ "  \"Statement\": [\r\n"
        		+ "    {\r\n"
        		+ "      \"Sid\": \"Allow BCM Data Exports service to write\",\r\n"
        		+ "      \"Effect\": \"Allow\",\r\n"
        		+ "      \"Principal\": {\r\n"
        		+ "        \"Service\": \"bcm-data-exports.amazonaws.com\"\r\n"
        		+ "      },\r\n"
        		+ "      \"Action\": [\r\n"
        		+ "        \"s3:PutObject\",\r\n"
        		+ "        \"s3:GetBucketLocation\",\r\n"
        		+ "        \"s3:ListBucket\"\r\n"
        		+ "      ],\r\n"
        		+ "      \"Resource\": [\r\n"
        		+ "        \"arn:aws:s3:::" + bucketName + "\",\r\n"
        		+ "        \"arn:aws:s3:::" + bucketName + "/*\"\r\n"
        		+ "      ]\r\n"
        		+ "    }\r\n"
        		+ "  ]\r\n"
        		+ "}";
        		
        s3Client.putBucketPolicy(PutBucketPolicyRequest.builder()
            .bucket(bucketName)
            .policy(policy)
            .build());
        log.debug("Bucket {} policy for cur completed.", bucketName);
    }
    
    /**
	 * TO Apply tags on bucket
	 * 
	 * @param s3Client
	 * @param bucketName
	 */
	private void applyTagsToBucket(S3Client s3Client, String bucketName) {
		log.debug("Bucket : {} applying tags start.", bucketName);
		Collection<Tag> tags = populateProjectTags(bucketName);

		PutBucketTaggingRequest taggingRequest = PutBucketTaggingRequest.builder()
			.bucket(bucketName)
			.tagging(Tagging.builder().tagSet(tags).build())
			.build();

		s3Client.putBucketTagging(taggingRequest);
		log.debug("Bucket : {} Tags applied successfully.", bucketName);
	}

	/**
	 * This will return project tag for s3 and cur setup
	 * 
	 * @return
	 */
	private Collection<Tag> populateProjectTags(String resourceName) {
    	Collection<Tag> tags = new ArrayList<>();
        tags.add(creatAwsTag(AppConstants.PROJECT_KEY, AppConstants.PROJECT_IZOMCN_INFRA));
		tags.add(creatAwsTag(AppConstants.MCN_NAME, resourceName));
		tags.add(creatAwsTag(AppConstants.MCN_TAG_ID, AppConstants.PROJECT_IZOMCN_INFRA_TAG_ID));
        tags.add(creatAwsTag(AppConstants.MCN_TAG_NAME, AppConstants.IZOMCN_INFRA_TAG_NAME));
        return tags;
    }
    
    /**
	 * Creates AWS tag key value pair
	 * 
	 * @param key
	 * @param value
	 * @return
	 */
	private Tag creatAwsTag(String key, String value) {
		return Tag.builder().key(key).value(value).build();
	}

	/**
	 * This method deleted the CUR setup and the cur bucket
	 * 
	 * @param acc
	 */
    public void deleteCur(CloudAccountInfo acc) {
    	log.debug("deleteCur :: Start.");
    	
    	try {
    		AwsCurDetail curDetail = acc.getAwsCurDetail();
        	
    		if(curDetail == null) {
    			log.debug("Cur details not found for account, skipping the cur deletion.");
    			return;
    		}
    		
        	BcmDataExportsClient client = BcmDataExportsClient.builder()
                    .region(Region.of(curDetail.getRegion()))
                    .credentialsProvider(StaticCredentialsProvider.create(awsBasicCredentials(acc)))
                    .build();
        	
        	// List exports and find the matching one
            ListExportsResponse listResponse = client.listExports(
                    ListExportsRequest.builder().build()
            );
            
            boolean curFound = false;
            
    		for (ExportReference summary : listResponse.exports()) {
    			log.debug("Cur report : {}", summary.exportName());
    			if (summary.exportName().equals(curDetail.getExportName())) {
    				// Delete export by ARN
    				DeleteExportResponse deleteResponse = client
    						.deleteExport(DeleteExportRequest.builder().exportArn(summary.exportArn()).build());
    				
    				curFound = true;
    				log.debug("Deleted CUR export, response : {}", deleteResponse);
    				
    				// Now delete the bucket and objects
    		        deleteS3BucketWithObjects(acc);
    				break;
    			}
    		}
            if(!curFound) {
            	log.debug("No CUR export found with name: {}", curDetail.getExportName());
            }
		} catch (Exception e) {
			log.error("Some exception occurred in deleting cur export.", e);
		}
    	
        log.debug("deleteCur :: End.");
    }
    
    /**
     * This method will delete the S3 bucket
     * @param acc
     */
    private void deleteS3BucketWithObjects(CloudAccountInfo acc) {
    	log.debug("deleteS3BucketWithObjects :: Start.");
    	
    	AwsCurDetail curDetail = acc.getAwsCurDetail();
    	
        S3Client s3Client = S3Client.builder()
                .region(Region.of(curDetail.getRegion()))
                .credentialsProvider(StaticCredentialsProvider.create(awsBasicCredentials(acc)))
                .build();

        String bucketName = curDetail.getBucketName();

        try {
            // 1. List and delete all objects under the prefix
            ListObjectsV2Response listResponse;
            String continuationToken = null;
            do {
                ListObjectsV2Request.Builder listReqBuilder = ListObjectsV2Request.builder()
                        .bucket(bucketName);

                if (continuationToken != null) {
                    listReqBuilder.continuationToken(continuationToken);
                }

                listResponse = s3Client.listObjectsV2(listReqBuilder.build());

                if (!listResponse.contents().isEmpty()) {
                    for (S3Object obj : listResponse.contents()) {
                        s3Client.deleteObject(DeleteObjectRequest.builder()
                                .bucket(bucketName)
                                .key(obj.key())
                                .build());
                        log.debug("Deleted S3 object: {}", obj.key());
                    }
                }

                continuationToken = listResponse.nextContinuationToken();
            } while (listResponse.isTruncated());

            // 2. Delete the bucket itself
            s3Client.deleteBucket(DeleteBucketRequest.builder().bucket(bucketName).build());
            log.debug("Deleted S3 bucket : {}", bucketName);

        } catch (Exception e) {
            log.debug("Error while deleting CUR bucket : {}", bucketName, e);
        }
        log.debug("deleteS3BucketWithObjects :: End.");
    }


	/*public void fetchSubscriptionCost(Subscription sub) {
		log.debug("fetchSubscriptionCost :: Entering");
		try {
			OfmSubscriptionResponse ofmSubResponse = getSubscriptionFromOfm(sub);
			if (ofmSubResponse == null) {
				log.error("Couldn't fetch subscription from OFM, skipping the job.");
				return;
			}

			Instant currentDate = Instant.now()
				.atZone(ZoneOffset.UTC)
				.toLocalDate()
				.atStartOfDay(ZoneOffset.UTC)
				.toInstant();


			YearMonth currentMonth = YearMonth.now();

			// Start of current month (1st day at 00:00 UTC)
			Instant start = currentMonth.atDay(1).atStartOfDay().toInstant(ZoneOffset.UTC);

			// End of current month (last day at 23:59:59.999999999 UTC)
			Instant end = currentMonth.atEndOfMonth().atTime(LocalTime.MAX).toInstant(ZoneOffset.UTC);

			log.debug("subscriptionCostRespository index size before job : {}",
				subscriptionCostRespository.count());

			List<SubscriptionCostRecordIndex> records = new ArrayList<>();
			for (SkuDetails sku : ofmSubResponse.getData().getSkus()) {

				// If sku is expired then skip the sku and do not add the cost
				if (currentDate.isAfter(Instant.parse(sku.getSubscriptionEndDate()))) {
					log.error("Sku {} is expired on {}, skipping the record.", sku.getSku(),
						sku.getSubscriptionEndDate());
					continue;
				}

				try {
					Double cost = 0.0;

					if (sku.getTotalMRC() != null && sku.getTotalMRC() > 0.0) {
						cost = sku.getTotalMRC().doubleValue();
					} else if (sku.getTotalNRC() != null) {
						cost = (double) (sku.getTotalNRC() / 12);
					}

					Double costInUsd = convertCost(cost, sku.getPaymentCurrency(),
						AppConstants.USD);

					SubscriptionCostRecordIndex index = SubscriptionCostRecordIndex.builder()
						.skuName(sku.getSku())
						.planType(sku.getSubscriptionType())
						.quantity(sku.getQuantity())
						.cost(costInUsd)
						.costUnit(AppConstants.USD)
						.startDate(start)
						.endDate(end)
						.build();

					index.setId(generateId(index)); // generate Unique id
					records.add(index);
				} catch (Exception e) {
					log.error("Some Exception occurred in parsing sku : {}", sku.getSku(), e);
				}
			}

			log.debug("Total Records from batch : {}", records.size());

			if (!records.isEmpty()) {
				subscriptionCostRespository.saveAll(records);
				log.debug("subscriptionCostRespository index size after job : {}",
					subscriptionCostRespository.count());
			}

		} catch (Exception e) {
			log.error("Some exception occurred in fetching subscription cost.", e);
			NotificationMessage errorMessage = NotificationMessage.errorMessage(
				"SUBSCRIPTION_JOB_ERROR", null, "Some error occurred in Subscription job.");

			this.webSocketService.broadcastMsgToTenant(sub.getId(),
				commonService.serialize(errorMessage));
		}
		log.debug("fetchSubscriptionCost :: Exit");
	}*/

	/**
	 * This method will convert price from one currency to another
	 * 
	 * @param price
	 * @param fromUnit
	 * @param toUnit
	 * @return
	 * @throws CustomException
	 */
	public Double convertCost(Double price, String fromUnit, String toUnit) throws CustomException {
		Double convertedValue = price;

		/*if (price == 0.0 || fromUnit.equalsIgnoreCase(toUnit)) {
			return price;
		}
		if (StringUtils.isBlank(fromUnit)) {
			throw new CustomException("Current fromUnit is blank.");
		}

		String error = String.format("Exchange rate not found, can't convert %s to %s", fromUnit,
			toUnit);
		if (exchangeRates == null || exchangeRates.isEmpty()) {
			throw new CustomException(error);
		}
		for (OfmExchangeRateResponse er : exchangeRates) {
			if (er.getFromCurrency().equalsIgnoreCase(fromUnit)
				&& er.getToCurrency().equalsIgnoreCase(toUnit)) {
				convertedValue = price * er.getRate();
				break;
			} else if (er.getToCurrency().equalsIgnoreCase(fromUnit)
				&& er.getFromCurrency().equalsIgnoreCase(toUnit)) {
				convertedValue = price / er.getRate();
				break;
			}
		}
		if (convertedValue == null) {
			throw new CustomException(error);
		}*/
		return convertedValue;
	}

	/**
	 * This method will convert the cost to USD
	 * 
	 * @param price
	 * @param priceUnit
	 * @return
	 */
	public Double convertToUsd(Double price, String priceUnit) throws CustomException {
		return convertCost(price, priceUnit, AppConstants.USD);
	}
	
	/**
	 * Activates cost allocation tags
	 * 
	 * @param acc
	 * @param curRegion
	 * @param bucketName
	 * @return
	 */
	public boolean activateCostAlloctionTags(CloudAccountInfo acc, String curRegion) {
		log.debug("activateCostAlloctionTags :: start");
		boolean success = false;
		try {
			boolean isMgmtAcct = isMgmtAccount(acc);

			// If it is not management account then set error and skip
			if (!isMgmtAcct) {
				log.debug(
					"Account {} is not management/payer account, can't apply costAllocationTags",
					acc.getCloudAccountId());

				acc.setCostSmartStatus(AppConstants.TAG_ALLOCATION_ACTION_REQUIRED);
				acc.setCostSmartError(
					"Please enable Cost Tag Allocation for mentioned Tags in Management Account "
							+ " to enable MCN cost tracking: Name, TagName, TagId, Project");

				return success;
			}

			// Reset the errors:
			acc.setCostSmartStatus(null);
			acc.setCostSmartError(null);

			CostExplorerClient ceClient = CostExplorerClient.builder()
				.region(Region.of(curRegion)) // Cost Explorer requires a region
	            .credentialsProvider(StaticCredentialsProvider.create(awsBasicCredentials(acc)))
	            .build();
			
			Map<String, CostAllocationTagStatus> availableTags = getAvailableTagsForActivation(
				ceClient,
				COST_ALLOCATION_TAGS);

			if (availableTags.size() < COST_ALLOCATION_TAGS.size()) {
				List<String> requiredTags = new ArrayList<>(COST_ALLOCATION_TAGS);
				requiredTags.removeAll(availableTags.keySet());

				log.debug("These required tags are missing in AWS: {}", requiredTags);

				acc.setCostSmartStatus(AppConstants.TAG_ALLOCATION_FAILED);
				return false;
			}

			Set<String> tagsToActivate = availableTags.entrySet()
				.stream()
				.filter(e -> CostAllocationTagStatus.INACTIVE.equals(e.getValue())) // condition on
																					// value
				.map(Map.Entry::getKey)
				.collect(Collectors.toSet());

			if (tagsToActivate.isEmpty()) {
				log.debug("tagsToActivate is empty");
				return true;
			}
			success = activateCostAllocationTags(ceClient, tagsToActivate);
		} catch (Exception e) {
			log.debug("Error in activativation cost allocation tags.", e);

			acc.setCostSmartStatus(AppConstants.TAG_ALLOCATION_FAILED);
			acc.setCostSmartError(
				"Cost allocation Tagging is not setup for account : " + e.getMessage());
		}
		log.debug("activateCostAlloctionTags :: end, success : {}", success);
		return success;
	}

	/**
	 * Get all cost allocation tags (ACTIVE + INACTIVE).
	 */
	public Map<String, CostAllocationTagStatus> getAllCostAllocationTags(
		CostExplorerClient ceClient) {
		log.debug("getAllCostAllocationTags :: start");

		Map<String, CostAllocationTagStatus> tagMap = new HashMap<>();
		String nextToken = null;

		do {
			ListCostAllocationTagsResponse response = ceClient
				.listCostAllocationTags(ListCostAllocationTagsRequest.builder()
					.maxResults(100)
					.nextToken(nextToken)
					.build());

			for (CostAllocationTag tag : response.costAllocationTags()) {
				tagMap.put(tag.tagKey(), tag.status());
			}

			nextToken = response.nextToken();
		} while (nextToken != null);

		log.debug("getAllCostAllocationTags :: end, Found tags: {}", tagMap);
		return tagMap;
	}

	/**
	 * Check which required tags are available for allocation (present in AWS).
	 */
	public Map<String, CostAllocationTagStatus> getAvailableTagsForActivation(
		CostExplorerClient ceClient, List<String> requiredTags) {

		log.debug("getAvailableTagsForActivation :: start");

		Map<String, CostAllocationTagStatus> tagMap = getAllCostAllocationTags(ceClient);

		Map<String, CostAllocationTagStatus> availableTags = new HashMap<>();

		for (String tag : requiredTags) {
			if (tagMap.containsKey(tag)) {
				availableTags.put(tag, tagMap.get(tag));
			}
		}

		log.debug("getAvailableTagsForActivation :: end, Available tags: {}", availableTags);
		return availableTags;
	}


	/**
	 * Activate missing tags from the required list.
	 */
	public boolean activateCostAllocationTags(CostExplorerClient ceClient,
		Set<String> tagsToActivate) {

		boolean success = false;
		log.debug("activateCostAllocationTags :: start, tagsToActivate : {}", tagsToActivate);


		if (!tagsToActivate.isEmpty()) {
			log.debug("Activating missing tags: {}", tagsToActivate);

			List<CostAllocationTagStatusEntry> entries = new ArrayList<>();
			tagsToActivate.forEach(k -> entries.add(CostAllocationTagStatusEntry.builder()
				.tagKey(k)
				.status(CostAllocationTagStatus.ACTIVE)
				.build()));

			UpdateCostAllocationTagsStatusRequest updateRequest = UpdateCostAllocationTagsStatusRequest
				.builder()
				.costAllocationTagsStatus(entries)
				.build();

			UpdateCostAllocationTagsStatusResponse updateResponse = ceClient
				.updateCostAllocationTagsStatus(updateRequest);

			log.debug("Tag activation response: {}", updateResponse);
			success = true;
		} else {
			log.debug("tagsToActivate is empty");
			success = true;
		}
		log.debug("activateCostAllocationTags :: end");
		return success;
	}

	/**
	 * Returns true if given account is management/payer account
	 * 
	 * @param acc
	 * @return
	 */
	private boolean isMgmtAccount(CloudAccountInfo acc) {

		log.debug("isMgmtAccount :: start");

		boolean isMgmtAcct = false;
		
		try (OrganizationsClient orgClient = OrganizationsClient.builder()
			.region(Region.US_EAST_1)
			.credentialsProvider(StaticCredentialsProvider.create(awsBasicCredentials(acc)))
			.build()) {

			DescribeOrganizationRequest req = DescribeOrganizationRequest.builder().build();

			DescribeOrganizationResponse resp = orgClient.describeOrganization(req);

			log.debug("DescribeOrganizationResponse : {}", resp.organization());

			if (acc.getCloudAccountId().equals(resp.organization().masterAccountId())) {
				isMgmtAcct = true;
			}
		} catch (OrganizationsException e) {
			log.debug("Error calling describeOrganization: {}", e.awsErrorDetails().errorMessage(),
				e);
		}
		log.debug("isMgmtAccount :: end, isMgmtAcct : {}", isMgmtAcct);
		return isMgmtAcct;
	}
}

