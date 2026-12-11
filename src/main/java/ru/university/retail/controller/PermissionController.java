package ru.university.retail.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.*;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import ru.university.retail.model.Permission;
import ru.university.retail.service.AccessManagementService;

@RestController
@RequestMapping("/api/permissions")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
@Tag(name = "Разрешения")
public class PermissionController {
  private final AccessManagementService service;

  @Operation(summary = "Список разрешений")
  @GetMapping
  public List<Permission> all() {
    return service.permissions();
  }

  @Operation(summary = "Разрешение по ID")
  @GetMapping("/{id}")
  public Permission get(@PathVariable Long id) {
    return service.permission(id);
  }

  @Operation(summary = "Создать разрешение")
  @PostMapping
  public Permission create(@Valid @RequestBody Permission p) {
    return service.createPermission(p);
  }

  @Operation(summary = "Изменить разрешение")
  @PutMapping("/{id}")
  public Permission update(@PathVariable Long id, @Valid @RequestBody Permission p) {
    return service.updatePermission(id, p);
  }

  @Operation(summary = "Удалить разрешение")
  @DeleteMapping("/{id}")
  public void delete(@PathVariable Long id) {
    service.deletePermission(id);
  }
}
