package ru.university.retail.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import ru.university.retail.model.Product;
import ru.university.retail.service.ProductService;

@RestController
@RequestMapping("/api/products")
@RequiredArgsConstructor
@Tag(name = "Товары")
public class ProductController {
  private final ProductService service;

  @Operation(summary = "Список товаров с фильтрами")
  @GetMapping
  public List<Product> all(
      @RequestParam(required = false) Long category,
      @RequestParam(required = false) Long supplier,
      @RequestParam(name = "search", required = false) String search,
      @RequestParam(defaultValue = "false") boolean lowStock) {
    return service.list(category, supplier, search, lowStock);
  }

  @Operation(summary = "Товар по ID")
  @GetMapping("/{id}")
  public Product get(@PathVariable Long id) {
    return service.get(id);
  }

  @Operation(summary = "Создать товар")
  @PostMapping
  public Product create(@Valid @RequestBody Product x) {
    return service.create(x);
  }

  @Operation(summary = "Изменить товар")
  @PutMapping("/{id}")
  public Product update(@PathVariable Long id, @Valid @RequestBody Product x) {
    return service.update(id, x);
  }

  @Operation(summary = "Удалить товар")
  @DeleteMapping("/{id}")
  public void delete(@PathVariable Long id) {
    service.delete(id);
  }
}
