package ru.university.retail.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.*;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import ru.university.retail.exception.NotFoundException;
import ru.university.retail.model.Category;
import ru.university.retail.repository.CategoryRepository;

@RestController
@RequestMapping("/api/categories")
@RequiredArgsConstructor
@Tag(name = "Категории")
public class CategoryController {
  private final CategoryRepository repo;

  @Operation(summary = "Список категорий")
  @GetMapping
  public List<Category> all() {
    return repo.findAll();
  }

  @Operation(summary = "Категория по ID")
  @GetMapping("/{id}")
  public Category get(@PathVariable Long id) {
    return repo.findById(id)
        .orElseThrow(() -> new NotFoundException("Category " + id + " not found"));
  }

  @Operation(summary = "Создать категорию")
  @PostMapping
  public Category create(@Valid @RequestBody Category x) {
    x.setId(null);
    return repo.save(x);
  }

  @Operation(summary = "Изменить категорию")
  @PutMapping("/{id}")
  public Category update(@PathVariable Long id, @Valid @RequestBody Category x) {
    x.setId(id);
    get(id);
    return repo.save(x);
  }

  @Operation(summary = "Удалить категорию")
  @DeleteMapping("/{id}")
  public void delete(@PathVariable Long id) {
    repo.delete(get(id));
  }
}
