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
                .authorizeHttpRequests(authorize -> authorize // Autoriza las peticiones// Endpoints públicos de Auth y
                                                              // salud
                        .requestMatchers("/api/auth/**").permitAll()
                        .requestMatchers("/api/health", "/api/info").permitAll()

                        // Permitir Swagger y OpenAPI (Rutas estándar de SpringDoc)
                        .requestMatchers("/swagger-ui/**",
                                "/v3/api-docs/**",
                                "/swagger-ui.html",
                                "/api/swagger-ui/**",
                                "/api/v3/api-docs/**",
                                "/api/swagger-ui.html")
                        .permitAll()

                        // Rutas de Vistas Thymeleaf (Frontend API-Driven)
                        .requestMatchers("/", "/login", "/registro", "/dashboard", "/usuarios", "/ordenes",
                                "/ordenes/**", "/productos", "/productos/**", "/clientes", "/clientes/**")
                        .permitAll()

                        // Recursos estáticos para Thymeleaf (opcional si usas CSS/JS)
                        .requestMatchers("/css/**", "/js/**", "/images/**", "/favicon.ico").permitAll()
                        .anyRequest().authenticated())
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
