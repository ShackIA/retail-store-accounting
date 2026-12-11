package ru.university.retail.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.*;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import ru.university.retail.model.Supplier;
import ru.university.retail.service.ReferenceDataService;

@RestController
@RequestMapping("/api/suppliers")
@RequiredArgsConstructor
@Tag(name = "Поставщики")
public class SupplierController {
  private final ReferenceDataService service;

  @Operation(summary = "Список поставщиков")
  @GetMapping
  public List<Supplier> all() {
    return service.suppliers();
  }

  @Operation(summary = "Поставщик по ID")
  @GetMapping("/{id}")
  public Supplier get(@PathVariable Long id) {
    return service.supplier(id);
  }

  @Operation(summary = "Создать поставщика")
  @PostMapping
  public Supplier create(@Valid @RequestBody Supplier x) {
    return service.createSupplier(x);
  }

  @Operation(summary = "Изменить поставщика")
  @PutMapping("/{id}")
  public Supplier update(@PathVariable Long id, @Valid @RequestBody Supplier x) {
    return service.updateSupplier(id, x);
  }

  @Operation(summary = "Удалить поставщика")
  @DeleteMapping("/{id}")
  public void delete(@PathVariable Long id) {
    service.deleteSupplier(id);
  }
}
