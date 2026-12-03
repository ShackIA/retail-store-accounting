
package ru.university.equiprent;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ResponseCookie;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.util.ReflectionTestUtils;

import ru.university.equiprent.dto.LoginRequest;
import ru.university.equiprent.dto.LoginResponse;
import ru.university.equiprent.dto.UserLoggedDto;
import ru.university.equiprent.jwt.JwtTokenProviderImpl;
import ru.university.equiprent.model.Permission;
import ru.university.equiprent.model.Role;
import ru.university.equiprent.model.Token;
import ru.university.equiprent.model.TokenType;
import ru.university.equiprent.model.User;
import ru.university.equiprent.repository.TokenRepository;
import ru.university.equiprent.repository.UserRepository;
import ru.university.equiprent.service.AuthService;
import ru.university.equiprent.util.CookieUtil;
import java.util.HexFormat;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserRepository users;

    @Mock
    private TokenRepository tokens;

    @Mock
    private JwtTokenProviderImpl tokenProvider;

    @Mock
    private CookieUtil cookies;

    @Mock
    private AuthenticationManager authenticationManager;

    @InjectMocks
    private AuthService authService;

    private User user;
    private Role role;

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(authService, "accessMinutes", 5L);
        ReflectionTestUtils.setField(authService, "accessSeconds", 300L);
        ReflectionTestUtils.setField(authService, "refreshDays", 7L);
        ReflectionTestUtils.setField(authService, "refreshSeconds", 604800L);

        role = mock(Role.class);
        lenient().when(role.getAuthority()).thenReturn("ROLE_USER");

        user = User.builder()
                .id(1L)
                .username("testuser")
                .password("encodedPassword")
                .roles(Set.of(role))
                .build();
    }

    @AfterEach
    void cleanUp() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void loginSuccessfully() {
        Authentication authentication = mock(Authentication.class);

        Token accessToken = new Token(
                TokenType.ACCESS, "access-token",
                LocalDateTime.now().plusMinutes(5), false, user);

        Token refreshToken = new Token(
                TokenType.REFRESH, "refresh-token",
                LocalDateTime.now().plusDays(7), false, user);

        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenReturn(authentication);
        when(users.findByUsername("testuser")).thenReturn(Optional.of(user));
        when(tokenProvider.generateAccessToken(anyMap(), eq(5L), any(), eq(user)))
                .thenReturn(accessToken);
        when(tokenProvider.generateRefreshToken(eq(7L), any(), eq(user)))
                .thenReturn(refreshToken);

        when(cookies.createAccessTokenCookie("access-token", 300L))
                .thenReturn(ResponseCookie.from("access", "access-token").build());
        when(cookies.createRefreshTokenCookie("refresh-token", 604800L))
                .thenReturn(ResponseCookie.from("refresh", "refresh-token").build());

        var response = authService.login(
                new LoginRequest("testuser", "password"), null, null);

        assertEquals(200, response.getStatusCode().value());
        assertTrue(response.getBody().isLogged());
        assertTrue(response.getBody().roles().contains("ROLE_USER"));

        verify(authenticationManager).authenticate(
                any(UsernamePasswordAuthenticationToken.class));

        verify(tokens).save(argThat(token ->
                token.getType() == TokenType.REFRESH
                        && token.getValue().equals(sha256("refresh-token"))
                        && !token.isDisabled()
                        && token.getUser().equals(user)));

        assertEquals(authentication,
                SecurityContextHolder.getContext().getAuthentication());
    }

    @Test
    void loginWhenUserNotFound() {
        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenReturn(mock(Authentication.class));
        when(users.findByUsername("unknown")).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class,
                () -> authService.login(
                        new LoginRequest("unknown", "password"), null, null));

        verify(tokens, never()).save(any(Token.class));
    }

    @Test
    void loginRevokesOldRefreshTokens() {
        Token oldToken = new Token(
                TokenType.REFRESH, "old-token",
                LocalDateTime.now().plusDays(1), false, user);

        Token accessToken = new Token(
                TokenType.ACCESS, "new-access",
                LocalDateTime.now().plusMinutes(5), false, user);

        Token refreshToken = new Token(
                TokenType.REFRESH, "new-refresh",
                LocalDateTime.now().plusDays(7), false, user);

        user.setTokens(Set.of(oldToken));

        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenReturn(mock(Authentication.class));
        when(users.findByUsername("testuser")).thenReturn(Optional.of(user));
        when(tokenProvider.generateAccessToken(anyMap(), anyLong(), any(), eq(user)))
                .thenReturn(accessToken);
        when(tokenProvider.generateRefreshToken(anyLong(), any(), eq(user)))
                .thenReturn(refreshToken);

        when(cookies.createAccessTokenCookie(anyString(), anyLong()))
                .thenReturn(ResponseCookie.from("access", "value").build());
        when(cookies.createRefreshTokenCookie(anyString(), anyLong()))
                .thenReturn(ResponseCookie.from("refresh", "value").build());

        authService.login(new LoginRequest("testuser", "password"), null, null);

        assertTrue(oldToken.isDisabled());
        verify(tokens, times(2)).save(any(Token.class));
    }

    @Test
    void refreshSuccessfully() {
        String refreshValue = "valid-refresh-token";

        Token storedToken = new Token(
                TokenType.REFRESH, sha256(refreshValue),
                LocalDateTime.now().plusDays(1), false, user);

        Token accessToken = new Token(
                TokenType.ACCESS, "new-access-token",
                LocalDateTime.now().plusMinutes(5), false, user);

        when(tokenProvider.validateToken(refreshValue)).thenReturn(true);
        when(tokenProvider.getUsernameFromToken(refreshValue)).thenReturn("testuser");
        when(users.findByUsername("testuser")).thenReturn(Optional.of(user));
        when(tokens.findByValueAndTypeAndUser_IdAndDisabledFalse(
                sha256(refreshValue), TokenType.REFRESH, 1L))
                .thenReturn(Optional.of(storedToken));
        when(tokenProvider.generateAccessToken(anyMap(), anyLong(), any(), eq(user)))
                .thenReturn(accessToken);
        when(cookies.createAccessTokenCookie("new-access-token", 300L))
                .thenReturn(ResponseCookie.from("access", "new-access-token").build());

        var response = authService.refresh(refreshValue);

        assertEquals(200, response.getStatusCode().value());
        assertTrue(response.getBody().isLogged());

        verify(tokenProvider).generateAccessToken(anyMap(), anyLong(), any(), eq(user));
    }

    @Test
    void refreshWithInvalidToken() {
        when(tokenProvider.validateToken("invalid-token")).thenReturn(false);

        assertThrows(IllegalArgumentException.class,
                () -> authService.refresh("invalid-token"));

        verify(users, never()).findByUsername(anyString());
    }

    @Test
    void refreshWithUnregisteredToken() {
        String refreshValue = "unregistered-token";

        when(tokenProvider.validateToken(refreshValue)).thenReturn(true);
        when(tokenProvider.getUsernameFromToken(refreshValue)).thenReturn("testuser");
        when(users.findByUsername("testuser")).thenReturn(Optional.of(user));
        when(tokens.findByValueAndTypeAndUser_IdAndDisabledFalse(
                sha256(refreshValue), TokenType.REFRESH, 1L))
                .thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class,
                () -> authService.refresh(refreshValue));

        verify(tokenProvider, never()).generateAccessToken(
                anyMap(), anyLong(), any(), any());
    }

    @Test
    void logoutSuccessfully() {
        String refreshValue = "refresh-token";

        Token storedToken = new Token(
                TokenType.REFRESH, sha256(refreshValue),
                LocalDateTime.now().plusDays(1), false, user);

        when(tokenProvider.validateToken(refreshValue)).thenReturn(true);
        when(tokenProvider.getUsernameFromToken(refreshValue)).thenReturn("testuser");
        when(users.findByUsername("testuser")).thenReturn(Optional.of(user));
        when(tokens.findByValueAndTypeAndUser_IdAndDisabledFalse(
                sha256(refreshValue), TokenType.REFRESH, 1L))
                .thenReturn(Optional.of(storedToken));

        when(cookies.deleteAccessTokenCookie())
                .thenReturn(ResponseCookie.from("access", "").maxAge(0).build());
        when(cookies.deleteRefreshTokenCookie())
                .thenReturn(ResponseCookie.from("refresh", "").maxAge(0).build());

        var response = authService.logout("access-token", refreshValue);

        assertEquals(200, response.getStatusCode().value());
        assertFalse(response.getBody().isLogged());
        assertTrue(storedToken.isDisabled());

        verify(tokens).save(storedToken);
        assertNull(SecurityContextHolder.getContext().getAuthentication());
    }

    @Test
    void getUserLoggedInfoSuccessfully() {
        Permission permission = mock(Permission.class);
        when(permission.getAuthority()).thenReturn("PRODUCTS:READ");
        when(role.getPermissions()).thenReturn(Set.of(permission));

        Authentication authentication =
                new UsernamePasswordAuthenticationToken("testuser", null, List.of());

        SecurityContextHolder.getContext().setAuthentication(authentication);
        when(users.findByUsername("testuser")).thenReturn(Optional.of(user));

        UserLoggedDto result = authService.getUserLoggedInfo();

        assertEquals("testuser", result.username());
        assertTrue(result.role().contains("ROLE_USER"));
        assertTrue(result.permissions().contains("PRODUCTS:READ"));
    }

    @Test
    void getUserLoggedInfoWhenNotAuthenticated() {
        SecurityContextHolder.clearContext();

        assertThrows(IllegalArgumentException.class,
                () -> authService.getUserLoggedInfo());

        verify(users, never()).findByUsername(anyString());
    }

    private String sha256(String value) {
        try {
            byte[] hash = MessageDigest.getInstance("SHA-256")
                    .digest(value.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hash);
        } catch (Exception e) {
            throw new IllegalStateException(e);
        }
    }
}
