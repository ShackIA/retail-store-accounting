package ru.university.retail.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.*;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
import ru.university.retail.exception.NotFoundException;
import ru.university.retail.model.*;
import ru.university.retail.repository.*;

@RestController
@RequestMapping("/api/products")
@RequiredArgsConstructor
@Tag(name = "Товары")
public class ProductController {
  private final ProductRepository products;
  private final InventoryRepository inventory;
  private final CategoryRepository categories;
  private final SupplierRepository suppliers;

  @Value("${app.stock.low-threshold}")
  int threshold;

  @Operation(summary = "Список товаров с фильтрами")
  @GetMapping
  public List<Product> all(
      @RequestParam(required = false) Long category,
      @RequestParam(required = false) Long supplier,
      @RequestParam(name = "search", required = false) String search,
      @RequestParam(defaultValue = "false") boolean lowStock) {
    return products
        .search(
            category,
            supplier,
            (search == null || search.isBlank()) ? "" : search,
            false,
            threshold)
        .stream()
        .filter(p -> !lowStock || inventory.totalForProduct(p.getId()) <= threshold)
        .map(this::attach)
        .toList();
  }

  @Operation(summary = "Товар по ID")
  @GetMapping("/{id}")
  public Product get(@PathVariable Long id) {
    return attach(
        products
            .findById(id)
            .orElseThrow(() -> new NotFoundException("Product " + id + " not found")));
  }

  @Operation(summary = "Создать товар")
  @PostMapping
  public Product create(@Valid @RequestBody Product x) {
    x.setId(null);
    x.setCategory(
        categories
            .findById(x.getCategory().getId())
            .orElseThrow(() -> new NotFoundException("Category not found")));
    x.setSupplier(
        suppliers
            .findById(x.getSupplier().getId())
            .orElseThrow(() -> new NotFoundException("Supplier not found")));
    return attach(products.save(x));
  }

  @Operation(summary = "Изменить товар")
  @PutMapping("/{id}")
  public Product update(@PathVariable Long id, @Valid @RequestBody Product x) {
    get(id);
    x.setId(id);
    x.setCategory(
        categories
            .findById(x.getCategory().getId())
            .orElseThrow(() -> new NotFoundException("Category not found")));
    x.setSupplier(
        suppliers
            .findById(x.getSupplier().getId())
            .orElseThrow(() -> new NotFoundException("Supplier not found")));
    return attach(products.save(x));
  }

  @Operation(summary = "Удалить товар")
  @DeleteMapping("/{id}")
  public void delete(@PathVariable Long id) {
    products.delete(
        products.findById(id).orElseThrow(() -> new NotFoundException("Product not found")));
  }

  private Product attach(Product p) {
    p.setStockQuantity(Math.toIntExact(inventory.totalForProduct(p.getId())));
    return p;
  }
}
