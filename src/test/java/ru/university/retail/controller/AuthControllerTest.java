package ru.university.retail.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import java.time.Instant;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.server.ResponseStatusException;
import ru.university.retail.model.RefreshToken;
import ru.university.retail.model.User;
import ru.university.retail.repository.RefreshTokenRepository;
import ru.university.retail.repository.UserRepository;
import ru.university.retail.security.TokenService;

class AuthControllerTest {
  private final AuthenticationManager authManager = mock(AuthenticationManager.class);
  private final UserRepository users = mock(UserRepository.class);
  private final RefreshTokenRepository refresh = mock(RefreshTokenRepository.class);
  private final TokenService tokens = mock(TokenService.class);
  private final PasswordEncoder encoder = mock(PasswordEncoder.class);
  private final AuthController controller =
      new AuthController(authManager, users, refresh, tokens, encoder);

  @BeforeEach
  void configureCookieLifetime() {
    ReflectionTestUtils.setField(controller, "days", 30L);
    ReflectionTestUtils.setField(controller, "secureCookie", false);
  }

  @Test
  void loginAuthenticatesAndIssuesHttpOnlyCookies() {
    User user = user("admin");
    when(authManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
        .thenReturn(mock(Authentication.class));
    when(users.findByUsername("admin")).thenReturn(Optional.of(user));
    when(tokens.issue(user)).thenReturn("access-token");
    when(tokens.hash(anyString())).thenReturn("hashed-token");

    var response = controller.login(new AuthController.Login("admin", "password"));

    assertThat(response.getStatusCode().value()).isEqualTo(200);
    assertThat(response.getBody()).isEqualTo(new AuthController.AuthInfo(true, "admin"));
    assertThat(response.getHeaders().get(HttpHeaders.SET_COOKIE)).hasSize(2);
    assertThat(response.getHeaders().get(HttpHeaders.SET_COOKIE).toString())
        .contains("access_token", "refresh_token", "HttpOnly");
    verify(refresh, times(1)).save(any(RefreshToken.class));
  }

  @Test
  void refreshRotatesTokenAndRevokesPreviousToken() {
    User user = user("admin");
    RefreshToken oldToken = new RefreshToken();
    oldToken.setUser(user);
    oldToken.setExpiresAt(Instant.now().plusSeconds(600));
    when(tokens.hash(anyString()))
        .thenAnswer(call -> "raw-refresh".equals(call.getArgument(0)) ? "token-hash" : "new-hash");
    when(refresh.findByTokenHashAndRevokedFalse("token-hash")).thenReturn(Optional.of(oldToken));
    when(tokens.issue(user)).thenReturn("new-access");

    var response = controller.renew("raw-refresh");

    assertThat(response.getStatusCode().value()).isEqualTo(200);
    assertThat(response.getBody()).isEqualTo(new AuthController.AuthInfo(true, "admin"));
    assertThat(oldToken.isRevoked()).isTrue();
    verify(refresh, times(2)).save(any(RefreshToken.class));
  }

  @Test
  void refreshRejectsMissingCookie() {
    assertThatThrownBy(() -> controller.renew(null)).isInstanceOf(ResponseStatusException.class);
    verifyNoInteractions(refresh);
  }

  @Test
  void logoutClearsCookiesAndMeReturnsAuthenticatedUser() {
    var response = controller.logout(null);
    assertThat(response.getStatusCode().value()).isEqualTo(200);
    assertThat(response.getBody()).isEqualTo(new AuthController.AuthInfo(false, ""));
    assertThat(response.getHeaders().get(HttpHeaders.SET_COOKIE)).hasSize(2);

    Authentication authentication = mock(Authentication.class);
    when(authentication.getName()).thenReturn("admin");
    assertThat(controller.me(authentication)).isEqualTo(new AuthController.AuthInfo(true, "admin"));
  }

  private static User user(String username) {
    User user = new User();
    user.setId(1L);
    user.setUsername(username);
    user.setEnabled(true);
    return user;
  }
}
