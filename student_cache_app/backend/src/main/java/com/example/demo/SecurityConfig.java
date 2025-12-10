package com.example.demo;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.Arrays;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                // Désactiver CSRF pour simplifier l'intégration avec Angular/Varnish
                .csrf(AbstractHttpConfigurer::disable)
                // Activer CORS
                .cors(cors -> cors.configurationSource(corsConfigurationSource()))
                // Autoriser toutes les requêtes pour cette démo
                .authorizeHttpRequests(authorize -> authorize
                        .anyRequest().permitAll()
                );
        return http.build();
    }

    // Configuration CORS pour permettre au frontend Angular d'accéder au backend
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();

        // Autoriser les origines du frontend Angular
        configuration.setAllowedOrigins(Arrays.asList(
                "http://localhost:4200",    // Angular dev server
                "http://192.168.56.1:80",      // Varnish
                "http://localhost:6081",    // Varnish alternative port
                "http://127.0.0.1:4200",
                "http://127.0.0.1:80",
                "http://127.0.0.1:6081"
        ));

        // Autoriser tous les headers
        configuration.setAllowedHeaders(Arrays.asList("*"));

        // Autoriser toutes les méthodes HTTP
        configuration.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "DELETE", "OPTIONS", "HEAD"));

        // Autoriser les credentials
        configuration.setAllowCredentials(true);

        // Exposer les headers personnalisés au frontend
        configuration.setExposedHeaders(Arrays.asList(
                "X-Cache",
                "X-Total-Count",
                "Cache-Control"
        ));

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);

        return source;
    }
}
