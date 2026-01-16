package com.gramola.backend.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {

        http
            .cors(Customizer.withDefaults())
            .csrf(csrf -> csrf.disable())
            .authorizeHttpRequests(auth -> auth

                .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()

                // Auth públicos
                .requestMatchers(HttpMethod.POST, "/api/auth/register").permitAll()
                .requestMatchers(HttpMethod.GET,  "/api/auth/confirm").permitAll()
                .requestMatchers(HttpMethod.POST, "/api/auth/forgot-password").permitAll()
                .requestMatchers(HttpMethod.POST, "/api/auth/reset-password").permitAll()

                // Payments públicos
                .requestMatchers(HttpMethod.GET,  "/api/payments/plans").permitAll()
                .requestMatchers(HttpMethod.POST, "/api/payments/checkout").permitAll()
                .requestMatchers(HttpMethod.POST, "/api/payments/webhook").permitAll()

                // ✅ Spotify callback público (vuelve Spotify sin Basic auth)
                .requestMatchers(HttpMethod.GET, "/api/spotify/callback").permitAll()

                // resto autenticado por Basic
                .anyRequest().authenticated()
            )
            .httpBasic(Customizer.withDefaults());

        return http.build();
    }
}
