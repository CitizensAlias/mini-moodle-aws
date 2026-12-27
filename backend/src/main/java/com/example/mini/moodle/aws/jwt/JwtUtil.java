package com.example.mini.moodle.aws.jwt;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import java.time.Instant;
import java.util.Date;
import javax.crypto.SecretKey;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * Provides utilities for generating and validating JSON Web Tokens (JWTs), and for extracting
 * claims from them.
 */
@Component
public final class JwtUtil {

  private final SecretKey signingKey;
  private final long expirationSeconds;

  public JwtUtil(
      @Value("${jwt.secret}") String base64Secret,
      @Value("${jwt.expiration}") long expirationSeconds) {
    this.signingKey = Keys.hmacShaKeyFor(Decoders.BASE64.decode(base64Secret));
    this.expirationSeconds = expirationSeconds;
  }

  /**
   * Generates a signed JWT for the specified user.
   *
   * @param username username that will be stored as the token subject
   * @return the generated signed JWT
   */
  public String generateToken(String username) {
    Instant now = Instant.now();

    return Jwts.builder()
        .subject(username)
        .issuedAt(Date.from(now))
        .expiration(Date.from(now.plusSeconds(expirationSeconds)))
        .signWith(signingKey)
        .compact();
  }

  public String extractToken(String authorization) {
    return authorization.startsWith("Bearer ") ? authorization.substring(7) : authorization;
  }

  /**
   * Extracts the username from the subject of the Jwt token.
   *
   * @param token Jwt token
   * @return Extracted username from token
   */
  public String extractUsername(String token) {
    return parseClaims(token).getSubject();
  }

  /**
   * Compares if the given username belongs to the given token.
   *
   * @param token Jwt token
   * @param expectedUsername The username the token is expected to belong to
   * @return True if the token belongs to the username, otherwise false.
   */
  public boolean validateToken(String token, String expectedUsername) {
    Claims claims = parseClaims(token);
    return expectedUsername.equals(claims.getSubject()) && claims.getExpiration().after(new Date());
  }

  /**
   * Parses a signed JWT and returns its claims after verifying it with the configured signing key.
   *
   * @param token the signed JWT to parse
   * @return the claims contained in the token
   */
  private Claims parseClaims(String token) {
    return Jwts.parser()
        .zip()
        .clear()
        .and()
        .verifyWith(signingKey)
        .build()
        .parseSignedClaims(token)
        .getPayload();
  }
}
