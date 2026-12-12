package queueless_backend.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import org.springframework.http.HttpStatus;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;

    private final SecurityExceptionHandler securityExceptionHandler;


    public SecurityConfig(
            JwtAuthenticationFilter jwtAuthenticationFilter,
            SecurityExceptionHandler securityExceptionHandler
    ) {
        this.jwtAuthenticationFilter = jwtAuthenticationFilter;
        this.securityExceptionHandler = securityExceptionHandler;
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http
    ) throws Exception {

        http

                // JWT based API
                // CSRF is not required because we are not using
                // browser sessions/cookies for authentication.
                .csrf(csrf -> csrf.disable())

                // JWT authentication is stateless.
                // No HTTP session will be created.
                .sessionManagement(session ->
                        session.sessionCreationPolicy(
                                SessionCreationPolicy.STATELESS
                        )
                )

                // =========================
                // 401 / 403 HANDLING
                // =========================
                .exceptionHandling(exception -> exception

                        // 401 Unauthorized
                        // User is not authenticated.
                        .authenticationEntryPoint(
                                securityExceptionHandler
                        )

                        // 403 Forbidden
                        // User is authenticated but does not
                        // have the required role.
                        .accessDeniedHandler(
                                securityExceptionHandler
                        )
                )

                // =========================
                // AUTHORIZATION
                // =========================
                .authorizeHttpRequests(auth -> auth

                        // =========================
                        // PUBLIC PATIENT APIs
                        // =========================
                        .requestMatchers(
                                "/api/patients/request-otp",
                                "/api/patients/verify-otp",
                                "/api/patients/profile"
                        ).permitAll()

                        // =========================
                        // CLINIC REGISTRATION
                        // =========================
                        .requestMatchers(
                                "/api/register"
                        ).permitAll()

                        // =========================
                        // PUBLIC CLINIC SEARCH
                        // =========================
                        .requestMatchers(
                                "/api/clinics/**"
                        ).permitAll()

                        // =========================
                        // CLINIC OWNER LOGIN
                        // =========================
                        .requestMatchers(
                                "/api/owners/login"
                        ).permitAll()

                        // =========================
                        // PATIENT ONLY APIs
                        // =========================
                        .requestMatchers(
                                "/api/tokens/**",
                                "/api/patients/queue/**"
                        ).hasRole("PATIENT")

                        // =========================
                        // CLINIC OWNER ONLY APIs
                        // =========================
                        .requestMatchers(
                                "/api/owner/**"
                        ).hasRole("CLINIC_OWNER")

                        // =========================
                        // EVERYTHING ELSE
                        // =========================
                        .anyRequest().authenticated()
                )

                // JWT filter runs before Spring Security's
                // username/password authentication filter.
                .addFilterBefore(
                        jwtAuthenticationFilter,
                        UsernamePasswordAuthenticationFilter.class
                );

        return http.build();
    }
}