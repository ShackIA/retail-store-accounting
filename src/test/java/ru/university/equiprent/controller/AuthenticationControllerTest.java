
package ru.university.equiprent.controller;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import java.util.Set;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;

import ru.university.equiprent.dto.*;
import ru.university.equiprent.service.AuthService;
import ru.university.equiprent.service.UserService;

@ExtendWith(MockitoExtension.class)
class AuthenticationControllerTest {

    @Mock
    private AuthService authService;

    @Mock
    private UserService userService;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private AuthenticationController controller;

    private MockMvc mockMvc;
    private LocalValidatorFactoryBean validator;

    @BeforeEach
    void setUp() {
        validator = new LocalValidatorFactoryBean();
        validator.afterPropertiesSet();

        mockMvc = MockMvcBuilders.standaloneSetup(controller)
                .setValidator(validator)
                .build();
    }

    @Test
    void loginSuccessfully() throws Exception {
        when(authService.login(any(LoginRequest.class), isNull(), isNull()))
                .thenReturn(ResponseEntity.<LoginResponse>ok().build());

        mockMvc.perform(post("/api/auth/login")
                        .contentType("application/json")
                        .content("""
                                {
                                    "username": "test",
                                    "password": "password"
                                }
                                """))
                .andExpect(status().isOk());

        verify(authService).login(any(LoginRequest.class), isNull(), isNull());
    }

    @Test
    void refreshTokenSuccessfully() throws Exception {
        when(authService.refresh("refresh-token"))
                .thenReturn(ResponseEntity.<LoginResponse>ok().build());

        mockMvc.perform(post("/api/auth/refresh")
                        .cookie(new jakarta.servlet.http.Cookie(
                                "refresh_token", "refresh-token")))
                .andExpect(status().isOk());

        verify(authService).refresh("refresh-token");
    }

    @Test
    void refreshTokenWhenCookieIsMissing() throws Exception {
        mockMvc.perform(post("/api/auth/refresh"))
                .andExpect(status().isNotFound());

        verify(authService, never()).refresh(anyString());
    }

    @Test
    void logoutSuccessfully() throws Exception {
        when(authService.logout("access-token", "refresh-token"))
                .thenReturn(ResponseEntity.<LoginResponse>ok().build());

        mockMvc.perform(post("/api/auth/logout")
                        .cookie(new jakarta.servlet.http.Cookie(
                                "access_token", "access-token"))
                        .cookie(new jakarta.servlet.http.Cookie(
                                "refresh_token", "refresh-token")))
                .andExpect(status().isOk());

        verify(authService).logout("access-token", "refresh-token");
    }

    @Test
    void userLoggedInfoSuccessfully() throws Exception {
        UserLoggedDto user = new UserLoggedDto(
                "test",
                Set.of("USER"),
                Set.of("PRODUCTS:READ"));

        when(authService.getUserLoggedInfo()).thenReturn(user);

        mockMvc.perform(get("/api/auth/info"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value("test"))
                .andExpect(jsonPath("$.role[0]").value("USER"))
                .andExpect(jsonPath("$.permissions[0]").value("PRODUCTS:READ"));

        verify(authService).getUserLoggedInfo();
    }

    @Test
    void changePasswordSuccessfully() throws Exception {
        UserDto user = new UserDto(
                1L,
                "test",
                "old-password",
                Set.of("USER"),
                Set.of("PRODUCTS:READ"));

        when(authService.getUserLoggedInfo())
                .thenReturn(new UserLoggedDto(
                        "test", Set.of("USER"), Set.of("PRODUCTS:READ")));

        when(userService.getUser("test")).thenReturn(user);
        when(passwordEncoder.matches("old-password", "old-password"))
                .thenReturn(true);

        mockMvc.perform(put("/api/auth/change_password")
                        .contentType("application/json")
                        .content("""
                                {
                                    "currentPassword": "old-password",
                                    "newPassword": "new-password123",
                                    "confirmPassword": "new-password123"
                                }
                                """))
                .andExpect(status().isOk());

        verify(userService).updateUser(
                eq(1L),
                argThat(updated -> updated.password().equals("new-password123")));
    }

    @Test
    void changePasswordWhenConfirmationDoesNotMatch() throws Exception {
        mockMvc.perform(put("/api/auth/change_password")
                        .contentType("application/json")
                        .content("""
                                {
                                    "currentPassword": "old-password",
                                    "newPassword": "new-password123",
                                    "confirmPassword": "another-password"
                                }
                                """))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(userService);
        verifyNoInteractions(passwordEncoder);
    }

    @Test
    void changePasswordWhenCurrentPasswordIsIncorrect() throws Exception {
        UserDto user = new UserDto(
                1L,
                "test",
                "old-password",
                Set.of("USER"),
                Set.of("PRODUCTS:READ"));

        when(authService.getUserLoggedInfo())
                .thenReturn(new UserLoggedDto(
                        "test", Set.of("USER"), Set.of("PRODUCTS:READ")));

        when(userService.getUser("test")).thenReturn(user);
        when(passwordEncoder.matches("wrong-password", "old-password"))
                .thenReturn(false);

        mockMvc.perform(put("/api/auth/change_password")
                        .contentType("application/json")
                        .content("""
                                {
                                    "currentPassword": "wrong-password",
                                    "newPassword": "new-password123",
                                    "confirmPassword": "new-password123"
                                }
                                """))
                .andExpect(status().isNotFound());

        verify(userService, never()).updateUser(anyLong(), any(UserDto.class));
    }

    @Test
    void changePasswordWhenNewPasswordIsTooShort() throws Exception {
        mockMvc.perform(put("/api/auth/change_password")
                        .contentType("application/json")
                        .content("""
                                {
                                    "currentPassword": "old-password",
                                    "newPassword": "short",
                                    "confirmPassword": "short"
                                }
                                """))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(userService);
        verifyNoInteractions(passwordEncoder);
    }
}
