package ru.university.retail.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import java.util.*;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.password.PasswordEncoder;
import ru.university.retail.dto.RoleRequest;
import ru.university.retail.model.*;
import ru.university.retail.repository.*;
import ru.university.retail.service.AccessManagementService;

class RoleControllerTest {
  @Test
  void supportsCrudAndPermissionAssignment() {
    RoleRepository roles = mock(RoleRepository.class);
    PermissionRepository permissions = mock(PermissionRepository.class);
    RoleController controller =
        new RoleController(
            new AccessManagementService(
                permissions, roles, mock(UserRepository.class), mock(PasswordEncoder.class)));
    Role existing = new Role();
    existing.setId(1L);
    existing.setTitle("USER");
    Permission read = new Permission();
    read.setId(1L);
    read.setPermission("products");
    read.setOperation("read");
    when(roles.findAll()).thenReturn(List.of(existing));
    when(roles.findById(1L)).thenReturn(Optional.of(existing));
    when(permissions.findById(1L)).thenReturn(Optional.of(read));
    when(roles.save(any(Role.class))).thenAnswer(call -> call.getArgument(0));
    assertThat(controller.all()).containsExactly(existing);
    assertThat(controller.get(1L)).isSameAs(existing);
    Role created = controller.create(new RoleRequest("TEST", Set.of(1L)));
    assertThat(created.getPermissions()).contains(read);
    assertThat(controller.update(1L, new RoleRequest("UPDATED", Set.of(1L))).getTitle())
        .isEqualTo("UPDATED");
    controller.delete(1L);
    verify(roles).delete(existing);
  }
}
