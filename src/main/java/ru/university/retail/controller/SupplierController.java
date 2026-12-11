package ru.university.retail.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.*;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import ru.university.retail.exception.NotFoundException;
import ru.university.retail.model.Supplier;
import ru.university.retail.repository.SupplierRepository;

@RestController
@RequestMapping("/api/suppliers")
@RequiredArgsConstructor
@Tag(name = "Поставщики")
public class SupplierController {
  private final SupplierRepository repo;

  @Operation(summary = "Список поставщиков")
  @GetMapping
  public List<Supplier> all() {
    return repo.findAll();
  }

  @Operation(summary = "Поставщик по ID")
  @GetMapping("/{id}")
  public Supplier get(@PathVariable Long id) {
    return repo.findById(id)
        .orElseThrow(() -> new NotFoundException("Supplier " + id + " not found"));
  }

  @Operation(summary = "Создать поставщика")
  @PostMapping
  public Supplier create(@Valid @RequestBody Supplier x) {
    x.setId(null);
    return repo.save(x);
  }

  @Operation(summary = "Изменить поставщика")
  @PutMapping("/{id}")
  public Supplier update(@PathVariable Long id, @Valid @RequestBody Supplier x) {
    get(id);
    x.setId(id);
    return repo.save(x);
  }

  @Operation(summary = "Удалить поставщика")
  @DeleteMapping("/{id}")
  public void delete(@PathVariable Long id) {
    repo.delete(get(id));
  }
}
