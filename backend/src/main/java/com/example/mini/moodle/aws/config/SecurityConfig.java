package com.example.mini.moodle.aws.config;

import com.example.mini.moodle.aws.jwt.JwtFilter;
import org.apache.logging.log4j.internal.annotation.SuppressFBWarnings;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

/** Configuration class responsible for defining the application's security settings. */
@Configuration
public class SecurityConfig {

  private final JwtFilter jwtFilter;

  @SuppressFBWarnings(
      value = "EI_EXPOSE_REP2",
      justification =
          "Intentional reference to a Spring-managed collaborator; "
              + "the container owns and manages this bean.")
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
    http.csrf(AbstractHttpConfigurer::disable)
        .authorizeHttpRequests(auth ->
            auth.requestMatchers("/api/auth/**")
                .permitAll()
                .requestMatchers("/api/users/me/password")
                .authenticated()
                .anyRequest()
                .hasRole("ADMIN"))
        .addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class);

    return http.build();
  }
}
