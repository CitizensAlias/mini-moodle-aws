package com.example.mini.moodle.aws.config;

import com.example.mini.moodle.aws.jwt.JwtFilter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

/** Configuration class responsible for defining the application's security settings. */
@Configuration
public class SecurityConfig {

  private final JwtFilter jwtFilter;

  public SecurityConfig(JwtFilter jwtFilter) {
    this.jwtFilter = jwtFilter;
  }

  /**
   * Creates and exposes the {@link AuthenticationManager} bean.
   *
   * @return the configured {@link AuthenticationManager} instance
   */
  @Bean
  public AuthenticationManager authenticationManager(AuthenticationConfiguration config) {
    return config.getAuthenticationManager();
  }

  /**
   * Configures and provides the Spring Security filter chain.
   *
   * <p>Defines the security settings for incoming HTTP requests, including authentication,
   * authorization, and other security-related filters.
   *
   * @param http the {@link HttpSecurity} to configure
   * @return the configured {@link SecurityFilterChain}
   */
  @Bean
  public SecurityFilterChain securityFilterChain(HttpSecurity http) {
    http.securityMatcher("/api/**")
        .csrf(AbstractHttpConfigurer::disable)
        .sessionManagement(
            session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
        .authorizeHttpRequests(auth ->
            auth.requestMatchers("/api/auth/login")
                .permitAll()
                .requestMatchers("/api/users/me/password", "/api/materials/me")
                .hasAnyRole("ADMIN", "USER")
                .requestMatchers(HttpMethod.GET, "/api/materials/*")
                .hasAnyRole("ADMIN", "USER")
                .requestMatchers(HttpMethod.GET, "/api/auth/me")
                .hasAnyRole("ADMIN", "USER")
                .anyRequest()
                .hasRole("ADMIN"))
        .addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class);

    return http.build();
  }
}
