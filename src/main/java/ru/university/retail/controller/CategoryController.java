package ru.university.retail.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.*;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import ru.university.retail.model.Category;
import ru.university.retail.service.ReferenceDataService;

@RestController
@RequestMapping("/api/categories")
@RequiredArgsConstructor
@Tag(name = "Категории")
public class CategoryController {
  private final ReferenceDataService service;

  @Operation(summary = "Список категорий")
  @GetMapping
  public List<Category> all() {
    return service.categories();
  }

  @Operation(summary = "Категория по ID")
  @GetMapping("/{id}")
  public Category get(@PathVariable Long id) {
    return service.category(id);
  }

  @Operation(summary = "Создать категорию")
  @PostMapping
  public Category create(@Valid @RequestBody Category x) {
    return service.createCategory(x);
  }

  @Operation(summary = "Изменить категорию")
  @PutMapping("/{id}")
  public Category update(@PathVariable Long id, @Valid @RequestBody Category x) {
    return service.updateCategory(id, x);
  }

  @Operation(summary = "Удалить категорию")
  @DeleteMapping("/{id}")
  public void delete(@PathVariable Long id) {
    service.deleteCategory(id);
  }
}
