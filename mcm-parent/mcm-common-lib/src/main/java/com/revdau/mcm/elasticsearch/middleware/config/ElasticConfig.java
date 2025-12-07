package com.revdau.mcm.elasticsearch.middleware.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.elasticsearch.client.ClientConfiguration;
import org.springframework.data.elasticsearch.client.elc.ElasticsearchConfiguration;
import org.springframework.data.elasticsearch.repository.config.EnableElasticsearchRepositories;
import java.time.Duration;

@Configuration
@EnableElasticsearchRepositories(basePackages = "com.revdau.mcm.*")
public class ElasticConfig extends ElasticsearchConfiguration {

    @Value("${spring.elasticsearch.host}")
    private String serverUrl;

    @Value("${spring.elasticsearch.port}")
    private String serverPort;

    @Value("${spring.elasticsearch.username}")
    private String username;

    @Value("${spring.elasticsearch.password}")
    private String password;

    @Value("${spring.elasticsearch.timeout.connect}")
    private int connectTimeout;

    @Value("${spring.elasticsearch.timeout.socket}")
    private int socketTimeout;


    @Override
    public ClientConfiguration clientConfiguration() {
        return ClientConfiguration.builder()
                .connectedTo(serverUrl, serverPort)
                .withBasicAuth(username, password)
                .withConnectTimeout(Duration.ofSeconds(connectTimeout))
                .withSocketTimeout(Duration.ofSeconds(socketTimeout))
                .build();
    }
}