package ru.university.retail.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import ru.university.retail.dto.UserRequest;
import ru.university.retail.dto.UserView;
import ru.university.retail.service.AccessManagementService;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
@Tag(name = "Пользователи")
public class UserController {
  private final AccessManagementService service;

  @Operation(summary = "Список пользователей")
  @GetMapping
  public List<UserView> all() {
    return service.users();
  }

  @Operation(summary = "Пользователь по ID")
  @GetMapping("/{id}")
  public UserView get(@PathVariable Long id) {
    return service.user(id);
  }

  @Operation(summary = "Создать пользователя")
  @PostMapping
  public UserView create(@Valid @RequestBody UserRequest r) {
    return service.createUser(r);
  }

  @Operation(summary = "Изменить пользователя")
  @PutMapping("/{id}")
  public UserView update(@PathVariable Long id, @Valid @RequestBody UserRequest r) {
    return service.updateUser(id, r);
  }

  @Operation(summary = "Удалить пользователя")
  @DeleteMapping("/{id}")
  public void delete(@PathVariable Long id) {
    service.deleteUser(id);
  }
}
