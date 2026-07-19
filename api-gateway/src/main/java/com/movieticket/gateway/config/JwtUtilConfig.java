package com.movieticket.gateway.config;

import com.movieticket.common.security.JwtUtil;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableConfigurationProperties(JwtProperties.class)
public class JwtUtilConfig {

    @Bean
    public JwtUtil jwtUtil(JwtProperties properties) {
        // expiry value is irrelevant here since the gateway only ever validates tokens, never issues them
        return new JwtUtil(properties.getSecret(), 0);
    }
}
