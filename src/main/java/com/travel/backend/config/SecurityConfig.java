package com.travel.backend.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.web.filter.CorsFilter;

import java.util.Arrays;
import java.util.Collections;

/**
 * Configures Spring Security for OAuth2 Resource Server (JWTs) and sets access rules.
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    /**
     * Defines the security filter chain (the rules for which requests are protected).
     */
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                // 1. Disable CSRF for Stateless REST API
                .csrf(AbstractHttpConfigurer::disable)

                // 2. Configure session management to be stateless
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))

                // 3. Define authorization rules
                .authorizeHttpRequests(auth -> auth

                        // PRIORITY: Allow unauthenticated OPTIONS requests (CORS pre-flight)
                        .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()

                        // SECOND PRIORITY: Allow access to all public endpoints without a JWT
                        .requestMatchers("/api/public/**").permitAll()

                        // All other /api/ trips endpoints MUST be authenticated (protected)
                        .requestMatchers("/api/trips/**").authenticated()

                        // Any request not matched above should be authenticated
                        .anyRequest().authenticated()
                )

                // 4. Configure the OAuth2 Resource Server to handle JWT Bearer tokens
                .oauth2ResourceServer(oauth2 -> oauth2.jwt(jwt -> {
                    // Uses application.properties configuration for JWT validation
                }));

        return http.build();
    }

    /**
     * Defines a permissive CORS policy, explicitly listing the deployed frontend domains.
     * * FIX: The wildcard * often fails in production/cloud environments.
     * We explicitly add the Netlify domain and localhost for development.
     */
    @Bean
    public CorsFilter corsFilter() {
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        CorsConfiguration config = new CorsConfiguration();

        // Allow cookies/credentials (necessary for some auth flows, though JWT is primary)
        config.setAllowCredentials(true);

        // CRITICAL FIX: Explicitly allow the Netlify domain and localhost for development
        config.setAllowedOriginPatterns(Arrays.asList(
                "http://localhost:8080",
                "http://localhost:5173", // Standard Vite development port
                "https://traveltrip-frontend.netlify.app" // <-- YOUR PUBLIC NETLIFY DOMAIN
        ));

        config.setAllowedHeaders(Collections.singletonList("*"));
        config.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "DELETE", "OPTIONS"));

        source.registerCorsConfiguration("/**", config);
        return new CorsFilter(source);
    }
}