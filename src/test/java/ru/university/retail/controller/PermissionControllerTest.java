package ru.university.retail.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import java.util.*;
import org.junit.jupiter.api.Test;
import ru.university.retail.model.Permission;
import ru.university.retail.repository.PermissionRepository;

class PermissionControllerTest {
  @Test
  void supportsListGetCreateUpdateAndDelete() {
    PermissionRepository repo = mock(PermissionRepository.class);
    PermissionController controller = new PermissionController(repo);
    Permission existing = new Permission();
    existing.setId(1L);
    existing.setPermission("products");
    existing.setOperation("read");
    when(repo.findAll()).thenReturn(List.of(existing));
    when(repo.findById(1L)).thenReturn(Optional.of(existing));
    when(repo.save(any(Permission.class))).thenAnswer(call -> call.getArgument(0));
    assertThat(controller.all()).containsExactly(existing);
    assertThat(controller.get(1L)).isSameAs(existing);
    Permission created = new Permission();
    created.setPermission("sales");
    created.setOperation("read");
    assertThat(controller.create(created).getPermission()).isEqualTo("sales");
    Permission updated = new Permission();
    updated.setPermission("products");
    updated.setOperation("write");
    assertThat(controller.update(1L, updated).getOperation()).isEqualTo("write");
    controller.delete(1L);
    verify(repo).delete(existing);
  }
}
