
package ru.university.equiprent;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import ru.university.equiprent.dto.UserDto;
import ru.university.equiprent.exception.ResourceNotFoundException;
import ru.university.equiprent.model.Role;
import ru.university.equiprent.model.User;
import ru.university.equiprent.repository.RoleRepository;
import ru.university.equiprent.repository.UserRepository;
import ru.university.equiprent.service.UserService;

import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private RoleRepository roleRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UserService userService;

    @Test
    void getUsersSuccessfully() {
        User user = mock(User.class);
        when(userRepository.findAll()).thenReturn(List.of(user));

        List<UserDto> result = userService.getUsers();

        assertEquals(1, result.size());
        verify(userRepository).findAll();
    }

    @Test
    void getUserByIdSuccessfully() {
        User user = mock(User.class);
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));

        UserDto result = userService.getUser(1L);

        assertNotNull(result);
        verify(userRepository).findById(1L);
    }

    @Test
    void getUserByUsernameSuccessfully() {
        User user = mock(User.class);
        when(userRepository.findByUsername("test"))
                .thenReturn(Optional.of(user));

        UserDto result = userService.getUser("test");

        assertNotNull(result);
        verify(userRepository).findByUsername("test");
    }

    @Test
    void createUserSuccessfully() {
        Role role = mock(Role.class);
        User savedUser = mock(User.class);

        UserDto request = new UserDto(
                null,
                "test",
                "password",
                Set.of("USER"),
                Set.of()
        );

        when(roleRepository.findByTitle("USER"))
                .thenReturn(Optional.of(role));
        when(passwordEncoder.encode("password")).thenReturn("encodedPassword");
        when(userRepository.save(any(User.class))).thenReturn(savedUser);

        UserDto result = userService.create(request);

        assertNotNull(result);
        verify(passwordEncoder).encode("password");
        verify(userRepository).save(any(User.class));
    }

    @Test
    void createUserWhenRoleNotFound() {
        UserDto request = new UserDto(
                null,
                "test",
                "password",
                Set.of("UNKNOWN"),
                Set.of()
        );

        when(roleRepository.findByTitle("UNKNOWN"))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> userService.create(request)
        );

        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void updateUserSuccessfully() {
        User user = mock(User.class);
        Role role = mock(Role.class);

        UserDto request = new UserDto(
                1L,
                "updated",
                "password",
                Set.of("USER"),
                Set.of()
        );

        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(roleRepository.findByTitle("USER")).thenReturn(Optional.of(role));
        when(passwordEncoder.encode("password")).thenReturn("encodedPassword");
        when(userRepository.save(user)).thenReturn(user);

        UserDto result = userService.updateUser(1L, request);

        assertNotNull(result);
        verify(user).setUsername("updated");
        verify(user).setPassword("encodedPassword");
        verify(userRepository).save(user);
    }

    @Test
    void updateUserWhenNotFound() {
        UserDto request = new UserDto(
                999L,
                "test",
                "password",
                Set.of(),
                Set.of()
        );

        when(userRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> userService.updateUser(999L, request)
        );

        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void deleteUserSuccessfully() {
        User user = mock(User.class);
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));

        String result = userService.deleteUser(1L);

        assertEquals("User with 1 deleted successfully", result);
        verify(userRepository).delete(user);
    }
}
