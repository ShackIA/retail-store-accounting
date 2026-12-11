package ru.university.retail.repository;

import java.util.*;
import org.springframework.data.jpa.repository.JpaRepository;
import ru.university.retail.model.RefreshToken;

public interface RefreshTokenRepository extends JpaRepository<RefreshToken, Long> {
  Optional<RefreshToken> findByTokenHashAndRevokedFalse(String hash);
}
