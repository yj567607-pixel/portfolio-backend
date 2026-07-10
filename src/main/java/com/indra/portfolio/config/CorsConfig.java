package com.indra.portfolio.config;

import java.util.Arrays;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * CORS configuration.
 * Allowed origins are read from the FRONTEND_URL environment variable
 * (comma separated if you need more than one, e.g. local + deployed frontend).
 * This is the #1 cause of "frontend can't talk to backend" issues in production,
 * so we keep it explicit and configurable instead of hardcoding.
 */
@Configuration
public class CorsConfig implements WebMvcConfigurer {

    @Value("${app.frontend-urls}")
    private String frontendUrls;

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        String[] origins = Arrays.stream(frontendUrls.split(","))
                .map(String::trim)
                .filter(value -> !value.isBlank())
                .toArray(String[]::new);

        String[] allowedPatterns = origins.length > 0 ? origins : new String[]{"http://localhost:*", "http://127.0.0.1:*"};

        registry.addMapping("/api/**")
                .allowedOriginPatterns(allowedPatterns)
                .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
                .allowedHeaders("*")
                .allowCredentials(true)
                .maxAge(3600);
    }
}
