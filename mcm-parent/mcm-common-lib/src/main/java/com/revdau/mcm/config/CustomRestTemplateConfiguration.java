package com.revdau.mcm.config;

import java.io.IOException;
import java.net.MalformedURLException;
import java.net.URISyntaxException;
import java.nio.file.Path;
import java.security.KeyManagementException;
import java.security.KeyStoreException;
import java.security.NoSuchAlgorithmException;
import java.security.cert.CertificateException;

import javax.net.ssl.SSLContext;

import org.apache.hc.client5.http.classic.HttpClient;
import org.apache.hc.client5.http.config.ConnectionConfig;
import org.apache.hc.client5.http.config.RequestConfig;
import org.apache.hc.client5.http.impl.classic.CloseableHttpClient;
import org.apache.hc.client5.http.impl.classic.HttpClients;
import org.apache.hc.client5.http.impl.io.PoolingHttpClientConnectionManagerBuilder;
import org.apache.hc.client5.http.io.HttpClientConnectionManager;
import org.apache.hc.client5.http.ssl.NoopHostnameVerifier;
import org.apache.hc.client5.http.ssl.SSLConnectionSocketFactory;
import org.apache.hc.core5.ssl.SSLContextBuilder;
import org.apache.hc.core5.util.TimeValue;
import org.apache.hc.core5.util.Timeout;
import org.jboss.resteasy.client.jaxrs.ResteasyClient;
import org.jboss.resteasy.client.jaxrs.ResteasyClientBuilder;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.ClientHttpRequestFactory;
import org.springframework.http.client.HttpComponentsClientHttpRequestFactory;
import org.springframework.web.client.RestTemplate;

import com.revdau.mcm.controller.dto.CommonUtils;

import lombok.extern.log4j.Log4j2;

@Configuration
@Log4j2
public class CustomRestTemplateConfiguration {

    @Value("${trust.store}")
    private String trustStorePath;

    @Value("${trust.store.password}")
    private String trustStorePassword;
    
    @Value("${http.socketTimeout}")
    private long socketTimeout;
    
    @Value("${http.connectTimeout}")
    private long connectTimeout;
    
    @Value("${http.timeToLive}")
    private long timeToLive;
    
    HttpClient httpClient;

    @Bean
    public RestTemplate restTemplate() throws KeyManagementException, NoSuchAlgorithmException, KeyStoreException,
      CertificateException, IOException {
        ClientHttpRequestFactory requestFactory = new HttpComponentsClientHttpRequestFactory(getHttpClient());
        return new RestTemplate(requestFactory);
    }
    
    private HttpClient getHttpClient() throws KeyManagementException, NoSuchAlgorithmException, KeyStoreException, CertificateException, IOException {
    	if(httpClient == null) {
    		httpClient = httpClient();
    	}
    	return httpClient;
    }
    
    private SSLContext getSSLContext() throws KeyManagementException, NoSuchAlgorithmException, KeyStoreException, CertificateException, IOException {
    	log.info("trustStore path is : {}", trustStorePath);
    	Path path = null;
		try {
			path = CommonUtils.getFilePath(trustStorePath);
		} catch (IOException | URISyntaxException e) {
			log.error("Error getting truststore file : {}", trustStorePath, e);
		}
    	return new SSLContextBuilder()
    	         .loadTrustMaterial(path, trustStorePassword.toCharArray()).build();
    }
    
    @Bean
    public ResteasyClient restEasyClient() throws KeyManagementException, NoSuchAlgorithmException, KeyStoreException, CertificateException, IOException {
    	return (ResteasyClient) ResteasyClientBuilder.newBuilder()
    			.sslContext(getSSLContext())
    			.hostnameVerifier(NoopHostnameVerifier.INSTANCE)
    			.build();
    }
    
    @Bean
    public HttpClient  httpClient() throws KeyManagementException, NoSuchAlgorithmException, KeyStoreException, CertificateException, IOException {
    
        SSLContext sslContext = getSSLContext();
        SSLConnectionSocketFactory sslConFactory = new SSLConnectionSocketFactory(sslContext, NoopHostnameVerifier.INSTANCE);

        log.debug("socketTimeout : {}, connectTimeout : {}, timeToLive : {}", socketTimeout, connectTimeout, timeToLive);
        final HttpClientConnectionManager cm = PoolingHttpClientConnectionManagerBuilder.create()
                .setSSLSocketFactory(sslConFactory)
                .setDefaultConnectionConfig(
                		ConnectionConfig.custom()
                        .setSocketTimeout(Timeout.ofSeconds(socketTimeout))
                        .setConnectTimeout(Timeout.ofSeconds(connectTimeout))
                        .setTimeToLive(TimeValue.ofSeconds(timeToLive))
                        .build()
                       )
                .build();

        return HttpClients.custom().setConnectionManager(cm).build();

    }
}