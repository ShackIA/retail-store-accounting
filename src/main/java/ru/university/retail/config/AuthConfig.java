package ru.university.retail.config;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.*;
import org.springframework.security.authentication.*;
import org.springframework.security.core.userdetails.*;
import ru.university.retail.repository.UserRepository;

@Configuration
@RequiredArgsConstructor
public class AuthConfig {
  private final UserRepository users;

  @Bean
  UserDetailsService userDetailsService() {
    return name -> {
      var u = users.findByUsername(name).orElseThrow(() -> new UsernameNotFoundException(name));
      var a =
          u.getRoles().stream()
              .flatMap(
                  r ->
                      java.util.stream.Stream.concat(
                          java.util.stream.Stream.of(
                              new org.springframework.security.core.authority
                                  .SimpleGrantedAuthority("ROLE_" + r.getTitle())),
                          r.getPermissions().stream()
                              .map(
                                  p ->
                                      new org.springframework.security.core.authority
                                          .SimpleGrantedAuthority(
                                          p.getPermission() + ":" + p.getOperation()))))
              .toList();
      return org.springframework.security.core.userdetails.User.withUsername(u.getUsername())
          .password(u.getPassword())
          .authorities(a)
          .disabled(!u.isEnabled())
          .build();
    };
  }

  @Bean
  AuthenticationManager authenticationManager(
      org.springframework.security.config.annotation.authentication.configuration
              .AuthenticationConfiguration
          c)
      throws Exception {
    return c.getAuthenticationManager();
  }
}
