package com.govind.tasks_tracker.common.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Cross-Origin Resource Sharing (CORS) configuration.
 *
 * <p>Defaults are safe for local development, while allowing override via
 * application properties or environment variables. Keep production origins
 * narrowly scoped.</p>
 *
 * <p>Property: <code>app.cors.allowed-origins</code> can be a comma-separated list
 * or array; e.g.:
 * <pre>{@code
 * app.cors.allowed-origins=https://yourapp.com,https://staging.yourapp.com
 * }</pre>
 * </p>
 */
@Configuration
public class CorsConfig {

    /**
     * Allowed origins for CORS.
     * <p>Defaults to Vite's localhost if not provided.</p>
     */
    @Value("${app.cors.allowed-origins:http://localhost:5173}")
    private String[] allowedOrigins;

    /**
     * Registers the CORS policy for all endpoints.
     */
    @Bean
    WebMvcConfigurer corsConfigurer() {
        return new WebMvcConfigurer() {
            @Override public void addCorsMappings(CorsRegistry registry) {
                registry.addMapping("/**")
                        // Use patterns so we can pass a list via properties/env.
                        .allowedOriginPatterns(allowedOrigins)
                        .allowedMethods("GET","POST","PUT","DELETE","OPTIONS","PATCH")
                        .allowedHeaders("*")
                        .allowCredentials(true)   // Required if you use cookies/Authorization headers
                        .maxAge(3600);            // Cache preflight response for 1 hour
            }
        };
    }
}
