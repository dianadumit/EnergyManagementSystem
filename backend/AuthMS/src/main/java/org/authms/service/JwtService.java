package org.authms.service;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import java.security.Key;
import java.util.Date;
import java.util.Map;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Service;

@Service
public class JwtService {

  private final Key key;
  private final long expiresSeconds;

  public JwtService(
      @Value("${security.jwt.secret}") String secret,
      @Value("${security.jwt.expires-seconds}") long expiresSeconds) {

    if (secret == null || secret.isBlank()) {
      throw new IllegalStateException("Missing property security.jwt.secret");
    }
    if (secret.length() < 32) {
      throw new IllegalStateException("security.jwt.secret must be at least 32 characters");
    }

    this.key = io.jsonwebtoken.security.Keys.hmacShaKeyFor(
        secret.getBytes(java.nio.charset.StandardCharsets.UTF_8));
    this.expiresSeconds = expiresSeconds;
  }

  public String generate(String subject, Map<String, Object> claims) {
    var now = java.time.Instant.now();
    return io.jsonwebtoken.Jwts.builder()
        .setSubject(subject)
        .addClaims(claims)
        .setIssuedAt(java.util.Date.from(now))
        .setExpiration(java.util.Date.from(now.plusSeconds(expiresSeconds)))
        .signWith(key, io.jsonwebtoken.SignatureAlgorithm.HS256)
        .compact();
  }

  public long getExpiresSeconds() {
    return expiresSeconds;
  }

  public Claims extractAllClaims(String token) {
    return Jwts.parser()
        .setSigningKey(key)
        .parseClaimsJws(token)
        .getBody();
  }

  public String extractUsername(String token) {
    return extractAllClaims(token).getSubject();
  }

  public String extractRole(String token) {
    return (String) extractAllClaims(token).get("role");
  }

  public Date extractExpiration(String token) {
    return extractAllClaims(token).getExpiration();
  }

  public Boolean isTokenExpired(String token) {
    return extractExpiration(token).before(new Date());
  }

  public Boolean validateToken(String token) {
    try {
      extractAllClaims(token);
      return !isTokenExpired(token);
    } catch (Exception e) {
      return false;
    }
  }
}
