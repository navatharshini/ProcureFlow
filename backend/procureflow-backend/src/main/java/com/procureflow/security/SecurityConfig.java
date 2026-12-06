package com.procureflow.security;

import jakarta.servlet.http.HttpServletResponse;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

/**
 * Who may call which URL. Everything not listed needs a valid login.
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http, JwtService jwtService) throws Exception {
        http
            // Tokens are sent in a header, not a cookie, so CSRF protection is not needed.
            .csrf(csrf -> csrf.disable())
            // The server keeps no login session. Each request carries its own token.
            .sessionManagement(session ->
                    session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            // Missing or bad token: answer 401 instead of 403.
            .exceptionHandling(ex -> ex.authenticationEntryPoint(
                    (request, response, authException) ->
                            response.sendError(HttpServletResponse.SC_UNAUTHORIZED)))
            .authorizeHttpRequests(auth -> auth
                    // "/error" is where Spring sends 403/404 responses. It must be public,
                    // otherwise every error is turned into 401.
                    .requestMatchers("/api/health", "/api/auth/login", "/error").permitAll()
                    .requestMatchers(HttpMethod.POST, "/api/purchase-requests").hasRole("EMPLOYEE")
                    .requestMatchers(HttpMethod.GET, "/api/purchase-requests/mine").hasRole("EMPLOYEE")
                    .requestMatchers(HttpMethod.POST, "/api/purchase-requests/*/submit").hasRole("EMPLOYEE")
                    .requestMatchers(HttpMethod.GET, "/api/purchase-requests/submitted").hasRole("MANAGER")
                    .requestMatchers(HttpMethod.POST, "/api/purchase-requests/*/approve").hasRole("MANAGER")
                    .requestMatchers(HttpMethod.POST, "/api/purchase-requests/*/reject").hasRole("MANAGER")
                    .requestMatchers("/api/admin/**").hasRole("ADMIN")
                    .anyRequest().authenticated())
            // Check the token before Spring's own login check.
            .addFilterBefore(new JwtAuthenticationFilter(jwtService),
                    UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }
}