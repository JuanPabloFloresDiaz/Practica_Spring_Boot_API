package com.zafiro.api.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import com.zafiro.api.security.JwtAuthenticationFilter;

import lombok.RequiredArgsConstructor;

/**
 * Configuración de seguridad de Spring Security.
 * Debera de permitir el acceso a todos los endpoints con autenticación a
 * excepción de los de login y registro.
 * El endpoint de login genera tokens JWT, que se deben de validar en las
 * peticiones.
 */
@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthFilter;

    /**
     * Configura la cadena de filtros de seguridad.
     *
     * @param http Configurador de seguridad HTTP
     * @return La cadena de filtros configurada
     * @throws Exception Si hay error en la configuración
     */
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.disable()) // Deshabilita el CSRF
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(authorize -> authorize // Autoriza las peticiones
                        .requestMatchers("/api/auth/**").permitAll() // Permite el acceso a los endpoints de
                                                                     // autenticación
                        .requestMatchers("/api/health").permitAll() // Permite el acceso a la ruta de health
                        .requestMatchers("/api/info").permitAll() // Permite el acceso a la ruta de info
                        .requestMatchers("/api/swagger-ui.html").permitAll() // Permite el acceso a la ruta de swagger
                        .requestMatchers("/api/swagger-ui/**").permitAll() // Permite el acceso a la ruta de swagger
                        .requestMatchers("/api/v3/api-docs/**").permitAll() // Permite el acceso a la ruta de swagger
                        .anyRequest().authenticated() // Requiere autenticación para todas las demás peticiones
                )
                .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class);
        return http.build();
    }

    /**
     * Provee un bean de BCryptPasswordEncoder para encriptar contraseñas.
     *
     * @return El encoder de contraseñas
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
