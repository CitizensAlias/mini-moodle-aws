package com.example.mini.moodle.aws.jwt;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import io.jsonwebtoken.ExpiredJwtException;
import java.util.Base64;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class JwtUtilTest {

  private final String base64Secret = Base64.getEncoder().encodeToString(new byte[32]);
  private JwtUtil jwtUtil;

  @BeforeEach
  void setup() {
    jwtUtil = new JwtUtil(base64Secret, 9000L);
  }

  @Test
  void successfulExtractionOfUsername() {
    String username = "successfulExtractionOfUsername";
    String token = jwtUtil.generateToken(username);
    String extractedUsername = jwtUtil.extractUsername(token);
    assertEquals(username, extractedUsername);
  }

  @Test
  void successfulValidateToken() {
    String username = "successfulExtractionOfUsername";
    String token = jwtUtil.generateToken(username);
    assertThat(jwtUtil.validateToken(token, username)).isTrue();
  }

  @Test
  void failValidateTokenWithRandomUsername() {
    String username = "successfulExtractionOfUsername";
    String token = jwtUtil.generateToken(username);
    assertThat(jwtUtil.validateToken(token, UUID.randomUUID().toString())).isFalse();
  }

  @Test
  void expiredToken() {
    jwtUtil = new JwtUtil(base64Secret, 0L);
    String username = "successfulExtractionOfUsername";
    String token = jwtUtil.generateToken(username);
    assertThrows(ExpiredJwtException.class, () -> jwtUtil.validateToken(token, username));
  }
}
