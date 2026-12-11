package ru.university.retail.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.CookieValue;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ru.university.retail.dto.AuthInfo;
import ru.university.retail.dto.LoginRequest;
import ru.university.retail.service.AuthService;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@Tag(name = "Авторизация")
public class AuthController {
  private final AuthService service;

  @Operation(summary = "Вход и выдача токенов")
  @PostMapping("/login")
  public ResponseEntity<AuthInfo> login(@Valid @RequestBody LoginRequest request) {
    return service.login(request);
  }

  @Operation(summary = "Обновление токенов")
  @PostMapping("/refresh")
  public ResponseEntity<AuthInfo> refresh(
      @CookieValue(name = "refresh_token", required = false) String refreshToken) {
    return service.refresh(refreshToken);
  }

  @Operation(summary = "Выход из системы")
  @PostMapping("/logout")
  public ResponseEntity<AuthInfo> logout(
      @CookieValue(name = "refresh_token", required = false) String refreshToken) {
    return service.logout(refreshToken);
  }

  @Operation(summary = "Текущий пользователь")
  @GetMapping("/me")
  public AuthInfo me(Authentication authentication) {
    return service.currentUser(authentication.getName());
  }
}
