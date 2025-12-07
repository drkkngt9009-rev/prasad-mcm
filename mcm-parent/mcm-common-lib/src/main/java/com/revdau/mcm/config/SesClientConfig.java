package com.revdau.mcm.config;

import java.util.List;
import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.revdau.mcm.domain.EmailConfig;
import com.revdau.mcm.repository.EmailConfigRepository;

import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.sesv2.SesV2Client;

//@Configuration
public class SesClientConfig {

    private static final Logger log = LoggerFactory.getLogger(SesClientConfig.class);
    private final EmailConfigRepository emailConfigRepository;

    @Value("${ses.senderEmail}")
    private String senderEmail;

    @Value("${ses.region}")
    private String propertyRegion;

    @Value("${ses.accessKey}")
    private String propertyAccessKey;

    @Value("${ses.secretKey}")
    private String propertySecretKey;
    
    public SesClientConfig(EmailConfigRepository emailConfigRepository) {
        this.emailConfigRepository = emailConfigRepository;
    }

    @Bean
	public SesV2Client sesClient() {
		EmailConfig emailConfig = null;
		List<EmailConfig> emailConfigs = emailConfigRepository.findAll();
		if (emailConfigs.isEmpty()) {
			log.info("Email config not found while creating SES client, Creating one.");

			emailConfig = EmailConfig.builder()
				.accessKey(propertyAccessKey)
				.region(propertyRegion)
				.secretKey(propertySecretKey)
				.senderEmail(senderEmail)
				.tenantId(UUID.randomUUID().toString())
				.build();
			emailConfig = emailConfigRepository.insert(emailConfig);
		} else {
			emailConfig = emailConfigs.get(0);
			log.info("Email config found with region : {}", emailConfig.getRegion());
		}
		String region = emailConfig.getRegion();
		String accessKey = emailConfig.getAccessKey();
		String secretKey = emailConfig.getSecretKey();

		return SesV2Client.builder()
			.region(Region.of(region))
			.credentialsProvider(
				StaticCredentialsProvider.create(AwsBasicCredentials.create(accessKey, secretKey)))
			.build();
	}
}

