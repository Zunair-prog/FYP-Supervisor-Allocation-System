package com.zunair.fyp_supervisor_allocation.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http)
            throws Exception {

        http
            .csrf(csrf -> csrf
                .csrfTokenRepository(
                    org.springframework.security.web.csrf.CookieCsrfTokenRepository
                        .withHttpOnlyFalse()
                )
                .csrfTokenRequestHandler(
                    new org.springframework.security.web.csrf.CsrfTokenRequestAttributeHandler()
                )
                .ignoringRequestMatchers("/api/register")
            )

            .authorizeHttpRequests(auth -> auth

                .requestMatchers(
                    "/",
                    "/login",
                    "/login.html",
                    "/register.html",
                    "/index.html",
                    "/api/register",
                    "/api/csrf",
                    "/error"
                ).permitAll()

                // Student access
                .requestMatchers("/student/**").hasRole("STUDENT")
                .requestMatchers("/api/student/**").hasRole("STUDENT")

                // Supervisor access
                .requestMatchers("/supervisor/**").hasRole("SUPERVISOR")
                .requestMatchers("/api/supervisor/**").hasRole("SUPERVISOR")

                // Coordinator access
                .requestMatchers("/coordinator/**").hasRole("COORDINATOR")
                .requestMatchers("/api/coordinator/**").hasRole("COORDINATOR")

                .anyRequest().authenticated()
            )

            .formLogin(form -> form
                .loginPage("/login.html")
                .loginProcessingUrl("/login")
                .usernameParameter("email")
                .passwordParameter("password")

                // Redirect users according to their database role
                .successHandler((request, response, authentication) -> {

                    boolean coordinator = authentication.getAuthorities()
                        .stream()
                        .anyMatch(a -> a.getAuthority()
                            .equals("ROLE_COORDINATOR"));

                    boolean supervisor = authentication.getAuthorities()
                        .stream()
                        .anyMatch(a -> a.getAuthority()
                            .equals("ROLE_SUPERVISOR"));

                    if (coordinator) {
                        response.sendRedirect("/coordinator/dashboard");
                    } else if (supervisor) {
                        response.sendRedirect("/supervisor/dashboard");
                    } else {
                        response.sendRedirect("/student/dashboard");
                    }
                })

                .failureUrl("/login.html?error=true")
                .permitAll()
            )

            .logout(logout -> logout
                .logoutSuccessUrl("/login.html?logout=true")
                .permitAll()
            );

        return http.build();
    }
}