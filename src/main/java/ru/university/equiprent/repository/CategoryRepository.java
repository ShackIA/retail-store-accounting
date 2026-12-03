package ru.university.equiprent.repository;
import org.springframework.data.jpa.repository.JpaRepository;
import ru.university.equiprent.model.Category;
import java.util.List;
public interface CategoryRepository extends JpaRepository<Category, Long> {}
