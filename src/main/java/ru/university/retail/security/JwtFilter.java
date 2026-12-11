package ru.university.retail.security;

import jakarta.servlet.*;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.util.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import ru.university.retail.repository.UserRepository;

@Component
@RequiredArgsConstructor
@Slf4j
public class JwtFilter extends OncePerRequestFilter {
  private final TokenService tokens;
  private final UserRepository users;

  @Override
  protected void doFilterInternal(
      HttpServletRequest req, HttpServletResponse res, FilterChain chain)
      throws ServletException, IOException {
    String raw =
        Optional.ofNullable(req.getCookies()).stream()
            .flatMap(Arrays::stream)
            .filter(c -> c.getName().equals("access_token"))
            .map(Cookie::getValue)
            .findFirst()
            .orElse(null);
    if (raw != null)
      try {
        var u = users.findByUsername(tokens.subject(raw)).filter(x -> x.isEnabled()).orElse(null);
        if (u != null) {
          var authorities =
              u.getRoles().stream()
                  .flatMap(
                      r ->
                          java.util.stream.Stream.concat(
                              java.util.stream.Stream.of("ROLE_" + r.getTitle()),
                              r.getPermissions().stream()
                                  .map(p -> p.getPermission() + ":" + p.getOperation())))
                  .map(SimpleGrantedAuthority::new)
                  .toList();
          SecurityContextHolder.getContext()
              .setAuthentication(
                  new UsernamePasswordAuthenticationToken(u.getUsername(), null, authorities));
        }
      } catch (Exception e) {
        log.debug("Rejected invalid access token: {}", e.getClass().getSimpleName());
      }
    chain.doFilter(req, res);
  }
}
