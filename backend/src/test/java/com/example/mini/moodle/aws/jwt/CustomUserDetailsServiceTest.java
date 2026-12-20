package com.example.mini.moodle.aws.jwt;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.example.mini.moodle.aws.config.PasswordConfig;
import com.example.mini.moodle.aws.user.UserRepository;
import com.example.mini.moodle.aws.user.models.User;
import java.time.Instant;
import java.util.Collections;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

@ExtendWith(MockitoExtension.class)
public class CustomUserDetailsServiceTest {

  private final PasswordConfig passwordConfig = new PasswordConfig();
  private final String username = UUID.randomUUID().toString();
  private final String password = UUID.randomUUID().toString();
  private final String hashPassword = passwordConfig.passwordEncoder().encode(password);
  @Mock private UserRepository userRepository;
  @InjectMocks private CustomUserDetailsService customUserDetailsService;
  private User testUser;
  private UserDetails testUserDetails;

  @BeforeEach
  void setup() {
    testUser =
        User.builder()
            .username(username)
            .password(hashPassword)
            .admin(Boolean.TRUE)
            .createdAt(Instant.now())
            .build();

    testUserDetails =
        new org.springframework.security.core.userdetails.User(
            username, hashPassword, Collections.emptyList());
  }

  @Test
  void successLoadUserByUsername() {
    when(userRepository.findByUsername(username)).thenReturn(Optional.of(testUser));
    UserDetails userDetails = customUserDetailsService.loadUserByUsername(username);
    assertEquals(userDetails, testUserDetails);
    verify(userRepository).findByUsername(username);
  }

  @Test
  void wrongUsername() {
    when(userRepository.findByUsername(username)).thenReturn(Optional.empty());
    assertThatThrownBy(() -> customUserDetailsService.loadUserByUsername(username))
        .isInstanceOf(UsernameNotFoundException.class);
    verify(userRepository).findByUsername(username);
  }
}
