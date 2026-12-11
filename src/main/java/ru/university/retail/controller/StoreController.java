package ru.university.retail.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.*;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import ru.university.retail.model.Store;
import ru.university.retail.service.ReferenceDataService;

@RestController
@RequestMapping("/api/stores")
@RequiredArgsConstructor
@Tag(name = "Магазины")
public class StoreController {
  private final ReferenceDataService service;

  @Operation(summary = "Список магазинов")
  @GetMapping
  public List<Store> all() {
    return service.stores();
  }

  @Operation(summary = "Магазин по ID")
  @GetMapping("/{id}")
  public Store get(@PathVariable Long id) {
    return service.store(id);
  }

  @Operation(summary = "Создать магазин")
  @PostMapping
  public Store create(@Valid @RequestBody Store x) {
    return service.createStore(x);
  }

  @Operation(summary = "Изменить магазин")
  @PutMapping("/{id}")
  public Store update(@PathVariable Long id, @Valid @RequestBody Store x) {
    return service.updateStore(id, x);
  }

  @Operation(summary = "Удалить магазин")
  @DeleteMapping("/{id}")
  public void delete(@PathVariable Long id) {
    service.deleteStore(id);
  }
}
