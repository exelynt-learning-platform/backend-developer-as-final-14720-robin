package com.exelynt.booking.config;

import com.exelynt.booking.security.JwtAuthenticationFilter;
import com.exelynt.booking.service.CustomUserDetailsService;

import jakarta.servlet.http.HttpServletResponse;

import lombok.RequiredArgsConstructor;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;

import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;

import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableMethodSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final CustomUserDetailsService customUserDetailsService;

    private final JwtAuthenticationFilter jwtAuthenticationFilter;


    // ============================================================
    // PASSWORD ENCODER
    // ============================================================

    @Bean
    public PasswordEncoder passwordEncoder() {

        return new BCryptPasswordEncoder();
    }


    // ============================================================
    // AUTHENTICATION PROVIDER
    // ============================================================

    @Bean
    public AuthenticationProvider authenticationProvider() {

        DaoAuthenticationProvider provider =
                new DaoAuthenticationProvider(
                        customUserDetailsService
                );

        provider.setPasswordEncoder(
                passwordEncoder()
        );

        return provider;
    }


    // ============================================================
    // AUTHENTICATION MANAGER
    // ============================================================

    @Bean
    public AuthenticationManager authenticationManager(
            AuthenticationConfiguration configuration
    ) throws Exception {

        return configuration.getAuthenticationManager();
    }


    // ============================================================
    // SECURITY FILTER CHAIN
    // ============================================================

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http
    ) throws Exception {

        http

                // -------------------------------------------------
                // CSRF
                // -------------------------------------------------

                .csrf(csrf -> csrf.disable())


                // -------------------------------------------------
                // STATELESS JWT SESSION
                // -------------------------------------------------

                .sessionManagement(session ->
                        session.sessionCreationPolicy(
                                SessionCreationPolicy.STATELESS
                        )
                )


                // -------------------------------------------------
                // AUTHENTICATION PROVIDER
                // -------------------------------------------------

                .authenticationProvider(
                        authenticationProvider()
                )


                // -------------------------------------------------
                // AUTHORIZATION
                // -------------------------------------------------

                .authorizeHttpRequests(auth -> auth

                        // =================================================
                        // AUTHENTICATION
                        // =================================================

                        .requestMatchers(
                                "/auth/login"
                        ).permitAll()


                        // =================================================
                        // SWAGGER / OPENAPI
                        // =================================================

                        .requestMatchers(
                                "/swagger-ui.html",
                                "/swagger-ui/**",
                                "/v3/api-docs/**"
                        ).permitAll()


                        // =================================================
                        // RESOURCES
                        // =================================================

                        // USER + ADMIN → READ
                        .requestMatchers(
                                HttpMethod.GET,
                                "/api/resources",
                                "/api/resources/**"
                        ).hasAnyRole(
                                "USER",
                                "ADMIN"
                        )


                        // ADMIN → CREATE
                        .requestMatchers(
                                HttpMethod.POST,
                                "/api/resources",
                                "/api/resources/**"
                        ).hasRole("ADMIN")


                        // ADMIN → UPDATE
                        .requestMatchers(
                                HttpMethod.PUT,
                                "/api/resources",
                                "/api/resources/**"
                        ).hasRole("ADMIN")


                        // ADMIN → DELETE
                        .requestMatchers(
                                HttpMethod.DELETE,
                                "/api/resources",
                                "/api/resources/**"
                        ).hasRole("ADMIN")


                        // =================================================
                        // RESERVATIONS
                        // =================================================

                        // USER → CREATE RESERVATION
                        // ADMIN → CREATE RESERVATION
                        .requestMatchers(
                                HttpMethod.POST,
                                "/api/reservations"
                        ).hasAnyRole(
                                "USER",
                                "ADMIN"
                        )


                        // USER → OWN RESERVATIONS
                        .requestMatchers(
                                HttpMethod.GET,
                                "/api/reservations/my",
                                "/api/reservations/my/**"
                        ).hasRole("USER")


                        // ADMIN → ALL RESERVATIONS
                        .requestMatchers(
                                HttpMethod.GET,
                                "/api/reservations",
                                "/api/reservations/**"
                        ).hasRole("ADMIN")


                        // ADMIN → UPDATE RESERVATION
                        .requestMatchers(
                                HttpMethod.PUT,
                                "/api/reservations/**"
                        ).hasRole("ADMIN")


                        // ADMIN → DELETE RESERVATION
                        .requestMatchers(
                                HttpMethod.DELETE,
                                "/api/reservations/**"
                        ).hasRole("ADMIN")


                        // =================================================
                        // EVERYTHING ELSE
                        // =================================================

                        .anyRequest().authenticated()
                )


                // -------------------------------------------------
                // EXCEPTION HANDLING
                // -------------------------------------------------

                .exceptionHandling(exception -> exception

                        // =================================================
                        // 401 UNAUTHORIZED
                        // =================================================

                        .authenticationEntryPoint(
                                (request, response, authException) -> {

                                    response.setStatus(
                                            HttpServletResponse.SC_UNAUTHORIZED
                                    );

                                    response.setContentType(
                                            MediaType.APPLICATION_JSON_VALUE
                                    );

                                    response.getWriter().write("""
                                            {
                                              "status": 401,
                                              "error": "Unauthorized",
                                              "message": "Authentication is required"
                                            }
                                            """);
                                }
                        )


                        // =================================================
                        // 403 FORBIDDEN
                        // =================================================

                        .accessDeniedHandler(
                                (request, response, accessDeniedException) -> {

                                    response.setStatus(
                                            HttpServletResponse.SC_FORBIDDEN
                                    );

                                    response.setContentType(
                                            MediaType.APPLICATION_JSON_VALUE
                                    );

                                    response.getWriter().write("""
                                            {
                                              "status": 403,
                                              "error": "Forbidden",
                                              "message": "You do not have permission to access this resource"
                                            }
                                            """);
                                }
                        )
                )


                // -------------------------------------------------
                // JWT FILTER
                // -------------------------------------------------

                .addFilterBefore(
                        jwtAuthenticationFilter,
                        UsernamePasswordAuthenticationFilter.class
                );

        return http.build();
    }
}