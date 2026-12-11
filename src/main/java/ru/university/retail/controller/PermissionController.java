package ru.university.retail.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.*;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import ru.university.retail.exception.NotFoundException;
import ru.university.retail.model.Permission;
import ru.university.retail.repository.PermissionRepository;

@RestController
@RequestMapping("/api/permissions")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
@Tag(name = "Разрешения")
public class PermissionController {
  private final PermissionRepository repo;

  @Operation(summary = "Список разрешений")
  @GetMapping
  public List<Permission> all() {
    return repo.findAll();
  }

  @Operation(summary = "Разрешение по ID")
  @GetMapping("/{id}")
  public Permission get(@PathVariable Long id) {
    return repo.findById(id).orElseThrow(() -> new NotFoundException("Permission not found"));
  }

  @Operation(summary = "Создать разрешение")
  @PostMapping
  public Permission create(@Valid @RequestBody Permission p) {
    p.setId(null);
    return repo.save(p);
  }

  @Operation(summary = "Изменить разрешение")
  @PutMapping("/{id}")
  public Permission update(@PathVariable Long id, @Valid @RequestBody Permission p) {
    get(id);
    p.setId(id);
    return repo.save(p);
  }

  @Operation(summary = "Удалить разрешение")
  @DeleteMapping("/{id}")
  public void delete(@PathVariable Long id) {
    repo.delete(get(id));
  }
}
