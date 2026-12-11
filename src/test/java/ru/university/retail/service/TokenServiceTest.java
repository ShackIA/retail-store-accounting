package ru.university.retail.service;

import static org.assertj.core.api.Assertions.assertThat;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Base64;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;
import ru.university.retail.model.User;
import ru.university.retail.security.TokenService;

class TokenServiceTest {
  private final TokenService service = new TokenService();

  @BeforeEach
  void configureSigningKey() {
    String secret =
        Base64.getEncoder()
            .encodeToString("0123456789abcdef0123456789abcdef".getBytes(StandardCharsets.UTF_8));
    ReflectionTestUtils.setField(service, "secret", secret);
    ReflectionTestUtils.setField(service, "minutes", 15L);
  }

  @Test
  void issueAndReadJwtSubjectAndExpiry() {
    User user = new User();
    user.setUsername("alice");
    Instant before = Instant.now();
    String token = service.issue(user);

    assertThat(service.subject(token)).isEqualTo("alice");
    assertThat(service.expiry(token)).isAfter(before);
    assertThat(service.expiry(token)).isBefore(before.plusSeconds(16 * 60L));
  }

  @Test
  void hashesAreStableSha256HexStrings() {
    String first = service.hash("refresh-token");
    assertThat(first).hasSize(64).matches("[0-9a-f]{64}");
    assertThat(service.hash("refresh-token")).isEqualTo(first);
    assertThat(service.hash("another-token")).isNotEqualTo(first);
  }
}
