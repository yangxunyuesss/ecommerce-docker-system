package com.ecommerce.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.web.filter.CorsFilter;

@Configuration
public class CorsConfig {

    @Value("${cors.allowed-origins}")
    private String allowedOrigins;

    @Value("${cors.allowed-methods}")
    private String allowedMethods;

    @Value("${cors.allowed-headers}")
    private String allowedHeaders;

    @Value("${cors.allow-credentials}")
    private boolean allowCredentials;

    @Bean
    public CorsFilter corsFilter() {
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        CorsConfiguration config = new CorsConfiguration();
        
        // 允许的源
        for (String origin : allowedOrigins.split(",")) {
            config.addAllowedOriginPattern(origin.trim());
        }
        
        // 允许的方法
        if (allowedMethods != null && !allowedMethods.isEmpty()) {
            for (String method : allowedMethods.split(",")) {
                String trimmedMethod = method != null ? method.trim() : "";
                if (!trimmedMethod.isEmpty()) {
                    config.addAllowedMethod(trimmedMethod);
                }
            }
        }
        
        // 允许的请求头
        if (allowedHeaders != null && !allowedHeaders.isEmpty()) {
            if ("*".equals(allowedHeaders)) {
                config.addAllowedHeader("*");
            } else {
                for (String header : allowedHeaders.split(",")) {
                    String trimmedHeader = header != null ? header.trim() : "";
                    if (!trimmedHeader.isEmpty()) {
                        config.addAllowedHeader(trimmedHeader);
                    }
                }
            }
        } else {
            config.addAllowedHeader("*");
        }
        config.setAllowCredentials(allowCredentials);
        
        source.registerCorsConfiguration("/**", config);
        return new CorsFilter(source);
    }
}
