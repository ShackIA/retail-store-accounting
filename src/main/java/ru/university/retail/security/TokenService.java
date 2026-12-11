package ru.university.retail.security;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import java.nio.charset.StandardCharsets;
import java.security.Key;
import java.time.*;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import javax.crypto.SecretKey;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import ru.university.retail.model.User;

@Service
public class TokenService {
  @Value("${app.jwt.secret}")
  String secret;

  @Value("${app.jwt.access-minutes}")
  long minutes;

  private Key key() {
    return Keys.hmacShaKeyFor(java.util.Base64.getDecoder().decode(secret));
  }

  public String issue(User user) {
    return Jwts.builder()
        .subject(user.getUsername())
        .issuedAt(new Date())
        .expiration(Date.from(Instant.now().plus(minutes, ChronoUnit.MINUTES)))
        .signWith(key())
        .compact();
  }

  public String subject(String token) {
    return Jwts.parser()
        .verifyWith((SecretKey) key())
        .build()
        .parseSignedClaims(token)
        .getPayload()
        .getSubject();
  }

  public Instant expiry(String token) {
    return Jwts.parser()
        .verifyWith((SecretKey) key())
        .build()
        .parseSignedClaims(token)
        .getPayload()
        .getExpiration()
        .toInstant();
  }

  public String hash(String raw) {
    try {
      return java.util.HexFormat.of()
          .formatHex(
              java.security.MessageDigest.getInstance("SHA-256")
                  .digest(raw.getBytes(StandardCharsets.UTF_8)));
    } catch (Exception e) {
      throw new IllegalStateException(e);
    }
  }
}
