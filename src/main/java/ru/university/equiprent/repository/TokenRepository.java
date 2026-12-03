package ru.university.equiprent.repository;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import ru.university.equiprent.model.Token;
import ru.university.equiprent.model.TokenType;
public interface TokenRepository extends JpaRepository<Token, Long> {
    Optional<Token> findByValueAndTypeAndUser_IdAndDisabledFalse(String value, TokenType type, Long userId);
}
