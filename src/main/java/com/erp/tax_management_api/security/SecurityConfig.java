package com.erp.tax_management_api.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.crypto.argon2.Argon2PasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration // Le dice a Spring: "Lee esto al arrancar, son configuraciones"
@EnableWebSecurity // Enciende la seguridad web personalizada
public class SecurityConfig {

    // 1. EL ENCRIPTADOR (Argon2)
    @Bean
    public PasswordEncoder passwordEncoder() {
        // Usamos los estándares recomendados por Spring Security para máxima resistencia
        return Argon2PasswordEncoder.defaultsForSpringSecurity_v5_8();
    }

    // 2. EL GUARDAESPALDAS (SecurityFilterChain)
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                // Desactivamos CSRF porque en APIs REST usamos Tokens (JWT), no cookies
                .csrf(AbstractHttpConfigurer::disable)

                // Aquí definimos quién entra y quién no
                .authorizeHttpRequests(auth -> auth
                        // 1. Rutas públicas de la API
                        .requestMatchers("/api/taxpayers/**").permitAll()
                        .requestMatchers("/api/settlements/**").permitAll()
                        .requestMatchers("/api/payments/**").permitAll()
                        .requestMatchers("/api/auth/**").permitAll()
                        .requestMatchers("/api/account-statement/**").permitAll()

                        // 2. DOCUMENTACIÓN (Versión definitiva para evitar bloqueos)
                        .requestMatchers(
                                "/v3/api-docs",
                                "/v3/api-docs/**",
                                "/swagger-ui/**",
                                "/swagger-ui.html",
                                "/swagger-resources/**",
                                "/webjars/**"
                        ).permitAll()

                        // 3. Errores y salud del sistema
                        .requestMatchers("/error").permitAll()

                        // 4. El resto bajo llave
                        .anyRequest().authenticated()
                );

        return http.build();
    }
}