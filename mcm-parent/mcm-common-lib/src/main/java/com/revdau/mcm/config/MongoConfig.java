package com.revdau.mcm.config;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.Base64;
import java.util.Map;

import org.bson.BsonBinary;
import org.bson.Document;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.convert.PropertyValueConverterFactory;
import org.springframework.data.mongodb.MongoDatabaseFactory;
import org.springframework.data.mongodb.config.AbstractMongoClientConfiguration;
import org.springframework.data.mongodb.core.convert.MappingMongoConverter;
import org.springframework.data.mongodb.core.convert.MongoCustomConversions;
import org.springframework.data.mongodb.core.convert.MongoCustomConversions.MongoConverterConfigurationAdapter;
import org.springframework.data.mongodb.core.convert.encryption.MongoEncryptionConverter;
import org.springframework.data.mongodb.core.encryption.EncryptionKey;
import org.springframework.data.mongodb.core.encryption.EncryptionKeyResolver;
import org.springframework.data.mongodb.core.encryption.MongoClientEncryption;
import org.springframework.data.mongodb.core.mapping.MongoMappingContext;

import com.mongodb.ClientEncryptionSettings;
import com.mongodb.MongoClientSettings;
import com.mongodb.MongoCredential;
import com.mongodb.MongoNamespace;
import com.mongodb.ServerAddress;
import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.IndexOptions;
import com.mongodb.client.model.Indexes;
import com.mongodb.client.model.vault.DataKeyOptions;
import com.mongodb.client.vault.ClientEncryption;
import com.mongodb.client.vault.ClientEncryptions;
import com.revdau.mcm.controller.constants.AppConstants;
import com.revdau.mcm.controller.dto.CommonUtils;

import lombok.extern.slf4j.Slf4j;

@Configuration
@Slf4j
public class MongoConfig extends AbstractMongoClientConfiguration {

	@Value("${master.key.file}")
	private String keyFilePath;

	@Value("${spring.mongodb.host}")
	private String mongoHost;

	@Value("${spring.mongodb.port}")
	private int mongoPort;

	@Value("${spring.mongodb.database}")
	private String database;

	@Value("${spring.mongodb.keyVault}")
	private String keyVaultName;

	@Value("${spring.mongodb.username}")
	private String userName;

	@Value("${spring.mongodb.password}")
	private String passowrd;

	private static final String LOCAL = "local";

	@Autowired
	ApplicationContext appContext;

	@Bean
	public MongoClient mongoClient() {
		return getMongoClient();
	}

	@Bean
	ClientEncryption clientEncryptionToDelete(ClientEncryptionSettings clientEncryptionSettings) {
		return ClientEncryptions.create(clientEncryptionSettings);
	}

	@Bean
	ClientEncryptionSettings encryptionSettings(MongoClient mongoClient) {

		MongoNamespace keyVaultNamespace = new MongoNamespace(keyVaultName);
		MongoCollection<Document> keyVaultCollection = mongoClient.getDatabase(keyVaultNamespace.getDatabaseName())
				.getCollection(keyVaultNamespace.getCollectionName());

		// Ensure that two data keys cannot share the same keyAltName.
		keyVaultCollection.createIndex(Indexes.ascending(AppConstants.ALTKEY_SECRET_DATA), new IndexOptions()
				.unique(true).partialFilterExpression(Filters.exists(AppConstants.ALTKEY_SECRET_DATA)));

		byte[] localMasterKey = Base64.getDecoder().decode(getMasterKey());

		Map<String, Map<String, Object>> kmsProviders = Map.of(LOCAL, Map.of("key", localMasterKey));

		// Create the ClientEncryption instance
		return ClientEncryptionSettings.builder()
				.keyVaultMongoClientSettings(getClientSettings())
				.keyVaultNamespace(keyVaultNamespace.getFullName()).kmsProviders(kmsProviders).build();

	}

	@Bean
	MongoEncryptionConverter encryptingConverter(ClientEncryption clientEncryption) {
		MongoClientEncryption mongoClientEncryption = MongoClientEncryption.just(clientEncryption);

		final BsonBinary dataKey;
		if (mongoClientEncryption.getClientEncryption().getKeys() != null
				&& mongoClientEncryption.getClientEncryption().getKeys().first() != null) {
			dataKey = mongoClientEncryption.getClientEncryption().getKeys().first().getBinary("_id");
		} else {

			byte[] localMasterKey = Base64.getDecoder().decode(getMasterKey());
			DataKeyOptions dataKeyOptions = new DataKeyOptions().keyMaterial(localMasterKey);

			// dataKeyOptions.keyAltNames(Arrays.asList(AppConstants.ALTKEY_SECRET_DATA ));
			dataKey = mongoClientEncryption.getClientEncryption().createDataKey(LOCAL, dataKeyOptions);
		}
		return new MongoEncryptionConverter(mongoClientEncryption,
				EncryptionKeyResolver.annotated((ctx) -> EncryptionKey.keyId(dataKey)));
	}


	@Override
	protected void configureConverters(MongoConverterConfigurationAdapter adapter) {

		adapter.registerPropertyValueConverterFactory(PropertyValueConverterFactory.beanFactoryAware(appContext));
		
	}

	@Override
	protected String getDatabaseName() {
		return database;
	}

	private byte[] getMasterKey() {
		byte[] masterKey = null;
		try {
			Path path = CommonUtils.getFilePath(keyFilePath);
			masterKey = Files.readAllBytes(path);
		} catch (Exception e) {
			log.error("Exception in getting master key file from path : {} ", keyFilePath, e);
		}
		return masterKey;
	}

	private MongoClient getMongoClient() {
		return MongoClients.create(getClientSettings());
	}
	private MongoClientSettings getClientSettings() {
		 MongoCredential credential = MongoCredential.createCredential(userName, database, passowrd.toCharArray());

		return MongoClientSettings.builder()
		            .applyToClusterSettings(builder ->
//		                builder.hosts(Arrays.asList(new ServerAddress(mongoHost, mongoPort))).requiredReplicaSetName(replicaSetName))
							builder.hosts(Arrays.asList(new ServerAddress(mongoHost, mongoPort))))
				 .credential(credential)
		            .build();
	}

	@Override
	public boolean autoIndexCreation(){
		return true;
	}
	
	@Bean
    public MappingMongoConverter mappingMongoConverter(MongoDatabaseFactory mongoDatabaseFactory, MongoCustomConversions conversions, MongoMappingContext mappingContext) {
        // Configure mapKeyDotReplacement in MongoMappingContext
        mappingContext.setAutoIndexCreation(true);

        // Create the MappingMongoConverter
        MappingMongoConverter converter = new MappingMongoConverter(mongoDatabaseFactory, mappingContext);
        // Set the character for replacing dots in field names, purposely kept 3 underscores to avoid existing keys in application
        converter.setMapKeyDotReplacement("___");
        converter.setCustomConversions(conversions);
        converter.afterPropertiesSet();
        return converter;
    }
	
	@Bean
    public MongoMappingContext mongoMappingContext() {
        MongoMappingContext context = new MongoMappingContext();
        context.setAutoIndexCreation(true);
        return context;
    }

}
