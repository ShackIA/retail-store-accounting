package ru.university.retail.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import ru.university.retail.dto.RoleRequest;
import ru.university.retail.model.Role;
import ru.university.retail.service.AccessManagementService;

@RestController
@RequestMapping("/api/roles")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
@Tag(name = "Роли")
public class RoleController {
  private final AccessManagementService service;

  @Operation(summary = "Список ролей")
  @GetMapping
  public List<Role> all() {
    return service.roles();
  }

  @Operation(summary = "Роль по ID")
  @GetMapping("/{id}")
  public Role get(@PathVariable Long id) {
    return service.role(id);
  }

  @Operation(summary = "Создать роль")
  @PostMapping
  public Role create(@RequestBody @jakarta.validation.Valid RoleRequest r) {
    return service.createRole(r);
  }

  @Operation(summary = "Изменить роль и её разрешения")
  @PutMapping("/{id}")
  public Role update(@PathVariable Long id, @RequestBody @jakarta.validation.Valid RoleRequest r) {
    return service.updateRole(id, r);
  }

  @Operation(summary = "Удалить роль")
  @DeleteMapping("/{id}")
  public void delete(@PathVariable Long id) {
    service.deleteRole(id);
  }
}
