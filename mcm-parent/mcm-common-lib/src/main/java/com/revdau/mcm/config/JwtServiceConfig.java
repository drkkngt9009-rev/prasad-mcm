package com.revdau.mcm.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.revdau.mcm.service.CommonService;
import com.revdau.mcm.service.jwt.JwtService;
import com.revdau.mcm.service.jwt.KeycloakJwtService;
import com.revdau.mcm.service.jwt.KeycloakService;

import jakarta.servlet.http.HttpServletResponse;

@Configuration
public class JwtServiceConfig {

    @Bean
    public JwtService jwtService(KeycloakService keycloakService,
                                 ObjectMapper objectMapper,
                                 CommonService commonService,
                                 HttpServletResponse response) {
    	return new KeycloakJwtService(keycloakService, objectMapper);
    }
}
