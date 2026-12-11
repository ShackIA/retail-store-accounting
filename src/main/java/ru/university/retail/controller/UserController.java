package ru.university.retail.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.util.*;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import ru.university.retail.exception.NotFoundException;
import ru.university.retail.model.*;
import ru.university.retail.repository.*;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
@Tag(name = "Пользователи")
public class UserController {
  private final UserRepository users;
  private final RoleRepository roles;
  private final PasswordEncoder encoder;

  public record UserRequest(
      @NotBlank String username, @NotBlank String password, boolean enabled, Set<Long> roleIds) {}

  public record UserView(Long id, String username, boolean enabled, Set<Role> roles) {}

  @Operation(summary = "Список пользователей")
  @GetMapping
  public List<UserView> all() {
    return users.findAll().stream().map(this::view).toList();
  }

  @Operation(summary = "Пользователь по ID")
  @GetMapping("/{id}")
  public UserView get(@PathVariable Long id) {
    return view(find(id));
  }

  @Operation(summary = "Создать пользователя")
  @PostMapping
  public UserView create(@Valid @RequestBody UserRequest r) {
    User u = new User();
    u.setUsername(r.username());
    u.setPassword(encoder.encode(r.password()));
    u.setEnabled(r.enabled());
    u.setRoles(resolve(r.roleIds()));
    return view(users.save(u));
  }

  @Operation(summary = "Изменить пользователя")
  @PutMapping("/{id}")
  public UserView update(@PathVariable Long id, @Valid @RequestBody UserRequest r) {
    User u = find(id);
    u.setUsername(r.username());
    if (r.password() != null && !r.password().isBlank())
      u.setPassword(encoder.encode(r.password()));
    u.setEnabled(r.enabled());
    u.setRoles(resolve(r.roleIds()));
    return view(users.save(u));
  }

  @Operation(summary = "Удалить пользователя")
  @DeleteMapping("/{id}")
  public void delete(@PathVariable Long id) {
    users.delete(find(id));
  }

  private User find(Long id) {
    return users.findById(id).orElseThrow(() -> new NotFoundException("User not found"));
  }

  private Set<Role> resolve(Set<Long> ids) {
    if (ids == null) return new HashSet<>();
    Set<Role> out = new HashSet<>();
    for (Long id : ids)
      out.add(roles.findById(id).orElseThrow(() -> new NotFoundException("Role not found")));
    return out;
  }

  private UserView view(User u) {
    return new UserView(u.getId(), u.getUsername(), u.isEnabled(), u.getRoles());
  }
}
