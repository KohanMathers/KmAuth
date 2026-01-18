package me.kmathers.kmauth.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .csrf(csrf -> csrf.disable())
            .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(auth -> auth
                // Yggdrasil auth endpoints - public
                .requestMatchers("/authserver/**").permitAll()
                .requestMatchers("/auth/**").permitAll()

                // Session server endpoints - public
                .requestMatchers("/sessionserver/**").permitAll()
                .requestMatchers("/session/**").permitAll()

                // Profile endpoints - public
                .requestMatchers("/api/profiles/**").permitAll()
                .requestMatchers("/profiles/**").permitAll()

                // Textures endpoints - public
                .requestMatchers("/textures/**").permitAll()

                // Authlib-injector metadata
                .requestMatchers("/authlib-injector/**").permitAll()
                .requestMatchers("/").permitAll()

                // Microsoft OAuth
                .requestMatchers("/oauth/**").permitAll()

                // Web UI
                .requestMatchers("/web/**").permitAll()
                .requestMatchers("/register/**").permitAll()
                .requestMatchers("/login/**").permitAll()
                .requestMatchers("/css/**", "/js/**", "/images/**").permitAll()

                // Everything else requires authentication
                .anyRequest().authenticated()
            );

        return http.build();
    }
}
