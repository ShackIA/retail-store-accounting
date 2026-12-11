package ru.university.retail.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.*;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import ru.university.retail.exception.NotFoundException;
import ru.university.retail.model.Store;
import ru.university.retail.repository.StoreRepository;

@RestController
@RequestMapping("/api/stores")
@RequiredArgsConstructor
@Tag(name = "Магазины")
public class StoreController {
  private final StoreRepository repo;

  @Operation(summary = "Список магазинов")
  @GetMapping
  public List<Store> all() {
    return repo.findAll();
  }

  @Operation(summary = "Магазин по ID")
  @GetMapping("/{id}")
  public Store get(@PathVariable Long id) {
    return repo.findById(id).orElseThrow(() -> new NotFoundException("Store " + id + " not found"));
  }

  @Operation(summary = "Создать магазин")
  @PostMapping
  public Store create(@Valid @RequestBody Store x) {
    x.setId(null);
    return repo.save(x);
  }

  @Operation(summary = "Изменить магазин")
  @PutMapping("/{id}")
  public Store update(@PathVariable Long id, @Valid @RequestBody Store x) {
    get(id);
    x.setId(id);
    return repo.save(x);
  }

  @Operation(summary = "Удалить магазин")
  @DeleteMapping("/{id}")
  public void delete(@PathVariable Long id) {
    repo.delete(get(id));
  }
}
