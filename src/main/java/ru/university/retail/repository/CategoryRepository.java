package ru.university.retail.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.university.retail.model.Category;

public interface CategoryRepository extends JpaRepository<Category, Long> {}
