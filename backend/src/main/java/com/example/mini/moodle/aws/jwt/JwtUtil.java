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

@Component
public class JwtUtil {

  private final SecretKey signingKey;
  private final long expirationSeconds;

  public JwtUtil(
      @Value("${jwt.secret}") String base64Secret,
      @Value("${jwt.expiration}") long expirationSeconds) {
    this.signingKey = Keys.hmacShaKeyFor(Decoders.BASE64.decode(base64Secret));
    this.expirationSeconds = expirationSeconds;
  }

  public String generateToken(String username) {
    Instant now = Instant.now();

    return Jwts.builder()
        .subject(username)
        .issuedAt(Date.from(now))
        .expiration(Date.from(now.plusSeconds(expirationSeconds)))
        .signWith(signingKey)
        .compact();
  }

  public String extractUsername(String token) {
    return parseClaims(token).getSubject();
  }

  public boolean validateToken(String token, String expectedUsername) {
    Claims claims = parseClaims(token);
    return expectedUsername.equals(claims.getSubject()) && claims.getExpiration().after(new Date());
  }

  private Claims parseClaims(String token) {
    return Jwts.parser().verifyWith(signingKey).build().parseSignedClaims(token).getPayload();
  }
}
