package ru.university.retail.config;

import java.util.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import ru.university.retail.model.*;
import ru.university.retail.repository.*;

@Configuration
@RequiredArgsConstructor
@Slf4j
public class DataInitializer {
  private final UserRepository users;
  private final RoleRepository roles;
  private final PermissionRepository permissions;
  private final StoreRepository stores;

  @Bean
  CommandLineRunner seed(
      PasswordEncoder encoder, @Value("${app.admin.password:admin}") String adminPassword) {
    return args -> {
      Permission read =
          permissions.findAll().stream()
              .filter(p -> p.getPermission().equals("API") && p.getOperation().equals("READ"))
              .findFirst()
              .orElseGet(
                  () -> {
                    Permission p = new Permission();
                    p.setPermission("API");
                    p.setOperation("READ");
                    return permissions.save(p);
                  });
      Permission write =
          permissions.findAll().stream()
              .filter(p -> p.getPermission().equals("API") && p.getOperation().equals("WRITE"))
              .findFirst()
              .orElseGet(
                  () -> {
                    Permission p = new Permission();
                    p.setPermission("API");
                    p.setOperation("WRITE");
                    return permissions.save(p);
                  });
      Role admin =
          roles.findAll().stream()
              .filter(r -> r.getTitle().equals("ADMIN"))
              .findFirst()
              .orElseGet(
                  () -> {
                    Role r = new Role();
                    r.setTitle("ADMIN");
                    return r;
                  });
      admin.setPermissions(new HashSet<>(List.of(read, write)));
      roles.save(admin);
      var existingAdmin = users.findByUsername("admin");
      if (existingAdmin.isEmpty()) {
        User u = new User();
        u.setUsername("admin");
        u.setPassword(encoder.encode(adminPassword));
        u.setEnabled(true);
        u.setRoles(new HashSet<>(List.of(admin)));
        users.save(u);
        log.warn("Seeded development account 'admin'. Configure app.admin.password for deployments.");
      } else if (encoder.matches("admin123", existingAdmin.get().getPassword())) {
        User u = existingAdmin.get();
        u.setPassword(encoder.encode(adminPassword));
        users.save(u);
        log.info("Updated the legacy seeded admin password using app.admin.password.");
      }
      if (stores.count() == 0)
        for (String address : List.of("Магазин 1", "Магазин 2", "Магазин 3")) {
          Store s = new Store();
          s.setAddress(address);
          stores.save(s);
        }
    };
  }
}
