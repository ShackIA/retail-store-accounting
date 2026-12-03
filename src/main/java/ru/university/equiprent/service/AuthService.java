package ru.university.equiprent.service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.HexFormat;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;
import ru.university.equiprent.dto.LoginRequest;
import ru.university.equiprent.dto.LoginResponse;
import ru.university.equiprent.dto.UserLoggedDto;
import ru.university.equiprent.jwt.JwtTokenProviderImpl;
import ru.university.equiprent.mapper.UserMapper;
import ru.university.equiprent.model.Role;
import ru.university.equiprent.model.Token;
import ru.university.equiprent.model.TokenType;
import ru.university.equiprent.model.User;
import ru.university.equiprent.repository.TokenRepository;
import ru.university.equiprent.repository.UserRepository;
import ru.university.equiprent.util.CookieUtil;

@Service @RequiredArgsConstructor
public class AuthService {
    @Value("${app.jwt.access_token.duration.minute}") private long accessMinutes;
    @Value("${app.jwt.access_token.duration.second}") private long accessSeconds;
    @Value("${app.jwt.refresh_token.duration.day}") private long refreshDays;
    @Value("${app.jwt.refresh_token.duration.second}") private long refreshSeconds;
    private final UserRepository users;
    private final TokenRepository tokens;
    private final JwtTokenProviderImpl tokenProvider;
    private final CookieUtil cookies;
    private final AuthenticationManager authenticationManager;

    @Transactional
    public ResponseEntity<LoginResponse> login(LoginRequest request, String oldAccess, String oldRefresh) {
        Authentication auth = authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(request.username(), request.password()));
        User user = users.findByUsername(request.username()).orElseThrow(() -> new IllegalArgumentException("Пользователь не найден"));
        revokeRefreshTokens(user);
        Token access = tokenProvider.generateAccessToken(Map.of("roles", roleNames(user)), accessMinutes, ChronoUnit.MINUTES, user);
        Token refresh = tokenProvider.generateRefreshToken(refreshDays, ChronoUnit.DAYS, user);
        // В БД хранится только SHA-256 хэш refresh-токена. Access-токен на сервере не сохраняется.
        tokens.save(Token.builder().type(TokenType.REFRESH).value(hash(refresh.getValue())).expiryDate(refresh.getExpiryDate()).disabled(false).user(user).build());
        HttpHeaders headers = new HttpHeaders();
        headers.add(HttpHeaders.SET_COOKIE, cookies.createAccessTokenCookie(access.getValue(), accessSeconds).toString());
        headers.add(HttpHeaders.SET_COOKIE, cookies.createRefreshTokenCookie(refresh.getValue(), refreshSeconds).toString());
        SecurityContextHolder.getContext().setAuthentication(auth);
        return ResponseEntity.ok().headers(headers).body(new LoginResponse(true, roleNames(user).toString()));
    }

    @Transactional(readOnly = true)
    public ResponseEntity<LoginResponse> refresh(String refreshToken) {
        if (!tokenProvider.validateToken(refreshToken)) throw new IllegalArgumentException("Refresh-токен недействителен");
        String username = tokenProvider.getUsernameFromToken(refreshToken);
        User user = users.findByUsername(username).orElseThrow(() -> new IllegalArgumentException("Пользователь не найден"));
        tokens.findByValueAndTypeAndUser_IdAndDisabledFalse(hash(refreshToken), TokenType.REFRESH, user.getId())
                .filter(t -> t.getExpiryDate().isAfter(LocalDateTime.now()))
                .orElseThrow(() -> new IllegalArgumentException("Refresh-токен отозван или не зарегистрирован"));
        Token access = tokenProvider.generateAccessToken(Map.of("roles", roleNames(user)), accessMinutes, ChronoUnit.MINUTES, user);
        HttpHeaders headers = new HttpHeaders();
        headers.add(HttpHeaders.SET_COOKIE, cookies.createAccessTokenCookie(access.getValue(), accessSeconds).toString());
        return ResponseEntity.ok().headers(headers).body(new LoginResponse(true, roleNames(user).toString()));
    }

    @Transactional
    public ResponseEntity<LoginResponse> logout(String accessToken, String refreshToken) {
        SecurityContextHolder.clearContext();
        if (refreshToken != null && tokenProvider.validateToken(refreshToken)) {
            String username = tokenProvider.getUsernameFromToken(refreshToken);
            users.findByUsername(username).ifPresent(user -> tokens.findByValueAndTypeAndUser_IdAndDisabledFalse(hash(refreshToken), TokenType.REFRESH, user.getId()).ifPresent(t -> { t.setDisabled(true); tokens.save(t); }));
        }
        HttpHeaders headers = new HttpHeaders();
        headers.add(HttpHeaders.SET_COOKIE, cookies.deleteAccessTokenCookie().toString());
        headers.add(HttpHeaders.SET_COOKIE, cookies.deleteRefreshTokenCookie().toString());
        return ResponseEntity.ok().headers(headers).body(new LoginResponse(false, "Logged out successfully"));
    }

    @Transactional(readOnly = true)
    public UserLoggedDto getUserLoggedInfo() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || authentication instanceof AnonymousAuthenticationToken) throw new IllegalArgumentException("Пользователь не авторизован");
        User user = users.findByUsername(authentication.getName()).orElseThrow(() -> new IllegalArgumentException("Пользователь не найден"));
        return UserMapper.userToUserLoggedDto(user);
    }

    private Set<String> roleNames(User user) { return user.getRoles().stream().map(Role::getAuthority).collect(Collectors.toSet()); }
    private void revokeRefreshTokens(User user) { if (user.getTokens() == null) return; user.getTokens().stream().filter(t -> t.getType() == TokenType.REFRESH && !t.isDisabled()).forEach(t -> { t.setDisabled(true); tokens.save(t); }); }
    private String hash(String token) { try { return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(token.getBytes(StandardCharsets.UTF_8))); } catch (Exception e) { throw new IllegalStateException("Не удалось обработать токен", e); } }
}
