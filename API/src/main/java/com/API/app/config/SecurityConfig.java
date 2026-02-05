package com.API.app.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        
        http
            .csrf(csrf -> csrf.disable()) // Deshabilitamos CSRF porque es una API REST
            .cors(cors -> {}) // Esto activará la configuración definida en AppConfig
            // CONFIGURACIÓN STATELESS:
            // Al ser una API, no queremos que Spring cree sesiones de usuario en el servidor.
            .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            
            .authorizeHttpRequests(auth -> auth
                // 1. Permitir pre-flight requests de CORS (OPTIONS)
                .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                
                // 2. Permitir explícitamente el login y registro
                .requestMatchers("/api/v1/usuarios/login", "/api/v1/usuarios/register", "/api/v1/usuarios/confirm").permitAll()
                
                // 3. Si decides usar /api/auth/** en el futuro:
                .requestMatchers("/api/auth/**").permitAll() 

                // 4. Tus rutas actuales de la API (estamos permitiendo todo para pruebas)
                .requestMatchers("/api/v1/**").permitAll()
                
                // 5. Cualquier otra ruta (ej. /error, /favicon.ico) debe estar permitida para evitar 401s raros
                .anyRequest().permitAll() 
            );

        return http.build();
    }
}