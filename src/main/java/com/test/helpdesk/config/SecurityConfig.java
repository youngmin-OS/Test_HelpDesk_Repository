package com.test.helpdesk.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

    @Bean
    public SecurityFilterChain adminSecurity(HttpSecurity http) throws Exception {
        return http
                .securityMatcher(
                        "/admin", "/admin/**", "/admin.html",
                        "/api/handler/**", "/login", "/logout"
                )
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/admin.html", "/api/handler/**").denyAll()
                        .anyRequest().authenticated()
                )
                .formLogin(form -> form.permitAll())
                .build();
    }
}
