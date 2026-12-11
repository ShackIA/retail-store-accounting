package ru.university.retail.service;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import ru.university.retail.dto.AuthInfo;
import ru.university.retail.dto.LoginRequest;
import ru.university.retail.model.RefreshToken;
import ru.university.retail.model.User;
import ru.university.retail.repository.RefreshTokenRepository;
import ru.university.retail.repository.UserRepository;
import ru.university.retail.security.TokenService;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuthService {
  private final AuthenticationManager authenticationManager;
  private final UserRepository users;
  private final RefreshTokenRepository refreshTokens;
  private final TokenService tokens;

  @Value("${app.jwt.refresh-days}")
  private long refreshDays;

  @Value("${app.cookie-secure:false}")
  private boolean secureCookie;

  @Transactional
  public ResponseEntity<AuthInfo> login(LoginRequest request) {
    authenticationManager.authenticate(
        new UsernamePasswordAuthenticationToken(request.username(), request.password()));
    User user = users.findByUsername(request.username()).orElseThrow();
    return issue(user);
  }

  @Transactional
  public ResponseEntity<AuthInfo> refresh(String rawToken) {
    if (rawToken == null)
      throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Missing refresh token");
    RefreshToken token =
        refreshTokens
            .findByTokenHashAndRevokedFalse(tokens.hash(rawToken))
            .orElseThrow(
                () ->
                    new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid refresh token"));
    if (token.getExpiresAt().isBefore(Instant.now())) {
      token.setRevoked(true);
      refreshTokens.save(token);
      throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Expired refresh token");
    }
    token.setRevoked(true);
    refreshTokens.save(token);
    return issue(token.getUser());
  }

  @Transactional
  public ResponseEntity<AuthInfo> logout(String rawToken) {
    if (rawToken != null)
      refreshTokens
          .findByTokenHashAndRevokedFalse(tokens.hash(rawToken))
          .ifPresent(
              token -> {
                token.setRevoked(true);
                refreshTokens.save(token);
              });
    return ResponseEntity.ok()
        .header(HttpHeaders.SET_COOKIE, cookie("access_token", "", 0).toString())
        .header(HttpHeaders.SET_COOKIE, cookie("refresh_token", "", 0).toString())
        .body(new AuthInfo(false, ""));
  }

  public AuthInfo currentUser(String username) {
    return new AuthInfo(true, username);
  }

  private ResponseEntity<AuthInfo> issue(User user) {
    String accessToken = tokens.issue(user);
    String refreshToken = UUID.randomUUID() + "." + UUID.randomUUID();
    RefreshToken row = new RefreshToken();
    row.setTokenHash(tokens.hash(refreshToken));
    row.setUser(user);
    row.setExpiresAt(Instant.now().plus(refreshDays, ChronoUnit.DAYS));
    refreshTokens.save(row);
    log.info("User {} authenticated", user.getUsername());
    return ResponseEntity.ok()
        .header(HttpHeaders.SET_COOKIE, cookie("access_token", accessToken, 900).toString())
        .header(
            HttpHeaders.SET_COOKIE,
            cookie("refresh_token", refreshToken, refreshDays * 86400).toString())
        .body(new AuthInfo(true, user.getUsername()));
  }

  private ResponseCookie cookie(String name, String value, long maxAge) {
    return ResponseCookie.from(name, value)
        .httpOnly(true)
        .secure(secureCookie)
        .sameSite("Strict")
        .path("/api")
        .maxAge(maxAge)
        .build();
  }
}
