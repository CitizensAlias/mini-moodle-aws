package com.example.mini.moodle.aws.jwt;

import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

@SpringBootTest
public class PasswordConfigTest {

  private final PasswordConfig config = new PasswordConfig();

  @Test
  void passwordEncoderReturnsBCryptPasswordEncoder() {
    PasswordEncoder encoder = config.passwordEncoder();
    assertInstanceOf(BCryptPasswordEncoder.class, encoder);

    String password = UUID.randomUUID().toString();
    String encoded = encoder.encode(password);

    assertTrue(encoder.matches(password, encoded));
  }
}
