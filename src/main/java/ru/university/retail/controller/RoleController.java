package ru.university.retail.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.*;
import java.util.*;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import ru.university.retail.exception.NotFoundException;
import ru.university.retail.model.*;
import ru.university.retail.repository.*;

@RestController
@RequestMapping("/api/roles")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
@Tag(name = "Роли")
public class RoleController {
  private final RoleRepository roles;
  private final PermissionRepository permissions;

  public record RoleRequest(@NotBlank String title, Set<Long> permissionIds) {}

  @Operation(summary = "Список ролей")
  @GetMapping
  public List<Role> all() {
    return roles.findAll();
  }

  @Operation(summary = "Роль по ID")
  @GetMapping("/{id}")
  public Role get(@PathVariable Long id) {
    return roles.findById(id).orElseThrow(() -> new NotFoundException("Role not found"));
  }

  @Operation(summary = "Создать роль")
  @PostMapping
  public Role create(@RequestBody @jakarta.validation.Valid RoleRequest r) {
    Role x = new Role();
    x.setTitle(r.title());
    x.setPermissions(resolve(r.permissionIds()));
    return roles.save(x);
  }

  @Operation(summary = "Изменить роль и её разрешения")
  @PutMapping("/{id}")
  public Role update(@PathVariable Long id, @RequestBody @jakarta.validation.Valid RoleRequest r) {
    Role x = get(id);
    x.setTitle(r.title());
    x.setPermissions(resolve(r.permissionIds()));
    return roles.save(x);
  }

  @Operation(summary = "Удалить роль")
  @DeleteMapping("/{id}")
  public void delete(@PathVariable Long id) {
    roles.delete(get(id));
  }

  private Set<Permission> resolve(Set<Long> ids) {
    if (ids == null) return new HashSet<>();
    Set<Permission> out = new HashSet<>();
    for (Long id : ids)
      out.add(
          permissions
              .findById(id)
              .orElseThrow(() -> new NotFoundException("Permission " + id + " not found")));
    return out;
  }
}
