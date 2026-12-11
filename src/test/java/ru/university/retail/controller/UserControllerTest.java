package ru.university.retail.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import java.util.*;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.security.crypto.password.PasswordEncoder;
import ru.university.retail.dto.UserRequest;
import ru.university.retail.dto.UserView;
import ru.university.retail.model.*;
import ru.university.retail.repository.*;
import ru.university.retail.service.AccessManagementService;

class UserControllerTest {
  @Test
  void supportsCrudAndEncodesPasswords() {
    UserRepository users = mock(UserRepository.class);
    RoleRepository roles = mock(RoleRepository.class);
    PasswordEncoder encoder = mock(PasswordEncoder.class);
    UserController controller =
        new UserController(
            new AccessManagementService(mock(PermissionRepository.class), roles, users, encoder));
    User existing = new User();
    existing.setId(1L);
    existing.setUsername("admin");
    existing.setEnabled(true);
    Role role = new Role();
    role.setId(1L);
    role.setTitle("USER");
    when(users.findAll()).thenReturn(List.of(existing));
    when(users.findById(1L)).thenReturn(Optional.of(existing));
    when(roles.findById(1L)).thenReturn(Optional.of(role));
    when(encoder.encode("plain")).thenReturn("encoded");
    when(users.save(any(User.class))).thenAnswer(call -> call.getArgument(0));
    assertThat(controller.all()).extracting(UserView::username).containsExactly("admin");
    assertThat(controller.get(1L).username()).isEqualTo("admin");
    UserRequest request = new UserRequest("new-user", "plain", true, Set.of(1L));
    assertThat(controller.create(request).roles()).contains(role);
    ArgumentCaptor<User> saved = ArgumentCaptor.forClass(User.class);
    verify(users).save(saved.capture());
    assertThat(saved.getValue().getPassword()).isEqualTo("encoded");
    assertThat(
            controller.update(1L, new UserRequest("renamed", "plain", true, Set.of(1L))).username())
        .isEqualTo("renamed");
    controller.delete(1L);
    verify(users).delete(existing);
  }
}
