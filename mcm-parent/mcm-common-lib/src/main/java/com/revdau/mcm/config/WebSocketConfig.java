package com.revdau.mcm.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.messaging.simp.config.MessageBrokerRegistry;
import org.springframework.web.socket.config.annotation.EnableWebSocketMessageBroker;
import org.springframework.web.socket.config.annotation.StompEndpointRegistry;
import org.springframework.web.socket.config.annotation.WebSocketMessageBrokerConfigurer;

import lombok.extern.slf4j.Slf4j;

@Configuration
@EnableWebSocketMessageBroker
@Slf4j
public class WebSocketConfig implements WebSocketMessageBrokerConfigurer {

	public static final String DEST_TOPIC = "/topic";

	public static final String DEST_QUEUE = "/queue";

	public static final String DEST_APP = "/app";

	public static final String DEST_USER = "/user";

	public static final String ENDPOINT = "/ws";

	public static final String PRIVATE_QUEUE = DEST_QUEUE + "/private";

	public static final String EVENT_QUEUE = DEST_QUEUE + "/event";

	public static final String OFM_TOPIC = "/ofm";

	public static final String COST_SMART_TOPIC = "/costSmart";

	@Override
	public void configureMessageBroker(MessageBrokerRegistry config) {
		config.enableSimpleBroker(DEST_TOPIC, DEST_QUEUE, DEST_USER, OFM_TOPIC, COST_SMART_TOPIC);
		config.setApplicationDestinationPrefixes(DEST_APP);
		config.setUserDestinationPrefix(DEST_USER);
	}

	@Override
	public void registerStompEndpoints(StompEndpointRegistry registry) {
		registry.addEndpoint("/ws")
				.setAllowedOriginPatterns("*")
				//.setAllowedOrigins("*")
				//.addInterceptors(jwtHandshakeInterceptor)
				.withSockJS();
	}

}
