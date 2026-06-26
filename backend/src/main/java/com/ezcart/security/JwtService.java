package com.ezcart.security;

import com.ezcart.domain.User;
import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import java.nio.charset.StandardCharsets;
import java.util.*;

@Service
public class JwtService {
  @Value("${app.jwt-secret}")
  private String secret;

  public String createToken(User user) {
    return Jwts.builder().subject(user.getUsername()).claim("id", user.getId()).claim("role", user.getRole().name())
        .issuedAt(new Date()).expiration(new Date(System.currentTimeMillis() + 259200000))
        .signWith(Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8))).compact();
  }

  public Claims parse(String token) {
    return Jwts.parser().verifyWith(Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8))).build()
        .parseSignedClaims(token).getPayload();
  }
}
