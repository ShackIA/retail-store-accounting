package ru.university.retail.service;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.university.retail.dto.RoleRequest;
import ru.university.retail.dto.UserRequest;
import ru.university.retail.dto.UserView;
import ru.university.retail.exception.NotFoundException;
import ru.university.retail.model.Permission;
import ru.university.retail.model.Role;
import ru.university.retail.model.User;
import ru.university.retail.repository.PermissionRepository;
import ru.university.retail.repository.RoleRepository;
import ru.university.retail.repository.UserRepository;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AccessManagementService {
  private final PermissionRepository permissions;
  private final RoleRepository roles;
  private final UserRepository users;
  private final PasswordEncoder passwordEncoder;

  public List<Permission> permissions() {
    return permissions.findAll();
  }

  public Permission permission(Long id) {
    return permissions
        .findById(id)
        .orElseThrow(() -> new NotFoundException("Permission not found"));
  }

  @Transactional
  public Permission createPermission(Permission permission) {
    permission.setId(null);
    return permissions.save(permission);
  }

  @Transactional
  public Permission updatePermission(Long id, Permission permission) {
    this.permission(id);
    permission.setId(id);
    return permissions.save(permission);
  }

  @Transactional
  public void deletePermission(Long id) {
    permissions.delete(permission(id));
  }

  public List<Role> roles() {
    return roles.findAll();
  }

  public Role role(Long id) {
    return roles.findById(id).orElseThrow(() -> new NotFoundException("Role not found"));
  }

  @Transactional
  public Role createRole(RoleRequest request) {
    Role role = new Role();
    role.setTitle(request.title());
    role.setPermissions(resolvePermissions(request.permissionIds()));
    return roles.save(role);
  }

  @Transactional
  public Role updateRole(Long id, RoleRequest request) {
    Role role = role(id);
    role.setTitle(request.title());
    role.setPermissions(resolvePermissions(request.permissionIds()));
    return roles.save(role);
  }

  @Transactional
  public void deleteRole(Long id) {
    roles.delete(role(id));
  }

  public List<UserView> users() {
    return users.findAll().stream().map(this::view).toList();
  }

  public UserView user(Long id) {
    return view(findUser(id));
  }

  @Transactional
  public UserView createUser(UserRequest request) {
    User user = new User();
    user.setUsername(request.username());
    user.setPassword(passwordEncoder.encode(request.password()));
    user.setEnabled(request.enabled());
    user.setRoles(resolveRoles(request.roleIds()));
    return view(users.save(user));
  }

  @Transactional
  public UserView updateUser(Long id, UserRequest request) {
    User user = findUser(id);
    user.setUsername(request.username());
    if (request.password() != null && !request.password().isBlank())
      user.setPassword(passwordEncoder.encode(request.password()));
    user.setEnabled(request.enabled());
    user.setRoles(resolveRoles(request.roleIds()));
    return view(users.save(user));
  }

  @Transactional
  public void deleteUser(Long id) {
    users.delete(findUser(id));
  }

  private Set<Permission> resolvePermissions(Set<Long> ids) {
    Set<Permission> resolved = new HashSet<>();
    if (ids == null) return resolved;
    for (Long id : ids)
      resolved.add(
          permissions
              .findById(id)
              .orElseThrow(() -> new NotFoundException("Permission " + id + " not found")));
    return resolved;
  }

  private Set<Role> resolveRoles(Set<Long> ids) {
    Set<Role> resolved = new HashSet<>();
    if (ids == null) return resolved;
    for (Long id : ids)
      resolved.add(roles.findById(id).orElseThrow(() -> new NotFoundException("Role not found")));
    return resolved;
  }

  private User findUser(Long id) {
    return users.findById(id).orElseThrow(() -> new NotFoundException("User not found"));
  }

  private UserView view(User user) {
    return new UserView(user.getId(), user.getUsername(), user.isEnabled(), user.getRoles());
  }
}
