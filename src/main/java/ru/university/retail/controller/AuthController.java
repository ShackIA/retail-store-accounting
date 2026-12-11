package ru.university.retail.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.time.*;
import java.util.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.security.authentication.*;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import ru.university.retail.model.RefreshToken;
import ru.university.retail.model.User;
import ru.university.retail.repository.*;
import ru.university.retail.security.TokenService;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Авторизация")
public class AuthController {
  private final AuthenticationManager authManager;
  private final UserRepository users;
  private final RefreshTokenRepository refresh;
  private final TokenService tokens;
  private final PasswordEncoder encoder;

  @Value("${app.jwt.refresh-days}")
  long days;

  @Value("${app.cookie-secure:false}")
  boolean secureCookie;

  public record Login(@NotBlank String username, @NotBlank String password) {}

  public record AuthInfo(boolean authenticated, String username) {}

  @Operation(summary = "Вход и выдача токенов")
  @PostMapping("/login")
  public ResponseEntity<AuthInfo> login(@Valid @RequestBody Login body) {
    authManager.authenticate(
        new UsernamePasswordAuthenticationToken(body.username(), body.password()));
    User u = users.findByUsername(body.username()).orElseThrow();
    return issue(u, null);
  }

  @Operation(summary = "Обновление токенов")
  @PostMapping("/refresh")
  public ResponseEntity<AuthInfo> renew(
      @CookieValue(name = "refresh_token", required = false) String raw) {
    if (raw == null)
      throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Missing refresh token");
    var t =
        refresh
            .findByTokenHashAndRevokedFalse(tokens.hash(raw))
            .orElseThrow(
                () ->
                    new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid refresh token"));
    if (t.getExpiresAt().isBefore(Instant.now())) {
      t.setRevoked(true);
      refresh.save(t);
      throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Expired refresh token");
    }
    t.setRevoked(true);
    refresh.save(t);
    return issue(t.getUser(), raw);
  }

  private ResponseEntity<AuthInfo> issue(User u, String old) {
    String access = tokens.issue(u), rt = UUID.randomUUID() + "." + UUID.randomUUID();
    RefreshToken row = new RefreshToken();
    row.setTokenHash(tokens.hash(rt));
    row.setUser(u);
    row.setExpiresAt(Instant.now().plus(days, java.time.temporal.ChronoUnit.DAYS));
    refresh.save(row);
    log.info("User {} authenticated", u.getUsername());
    return ResponseEntity.ok()
        .header(HttpHeaders.SET_COOKIE, cookie("access_token", access, 900).toString())
        .header(HttpHeaders.SET_COOKIE, cookie("refresh_token", rt, days * 86400).toString())
        .body(new AuthInfo(true, u.getUsername()));
  }

  private ResponseCookie cookie(String n, String v, long age) {
    return ResponseCookie.from(n, v)
        .httpOnly(true)
        .secure(secureCookie)
        .sameSite("Strict")
        .path("/api")
        .maxAge(age)
        .build();
  }

  @Operation(summary = "Выход из системы")
  @PostMapping("/logout")
  public ResponseEntity<AuthInfo> logout(
      @CookieValue(name = "refresh_token", required = false) String raw) {
    if (raw != null)
      refresh
          .findByTokenHashAndRevokedFalse(tokens.hash(raw))
          .ifPresent(
              t -> {
                t.setRevoked(true);
                refresh.save(t);
              });
    return ResponseEntity.ok()
        .header(HttpHeaders.SET_COOKIE, cookie("access_token", "", 0).toString())
        .header(HttpHeaders.SET_COOKIE, cookie("refresh_token", "", 0).toString())
        .body(new AuthInfo(false, ""));
  }

  @Operation(summary = "Текущий пользователь")
  @GetMapping("/me")
  public AuthInfo me(Authentication a) {
    return new AuthInfo(true, a.getName());
  }
}
