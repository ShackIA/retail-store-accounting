package ru.university.retail.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.time.LocalDate;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import ru.university.retail.dto.SaleRequest;
import ru.university.retail.model.Sale;
import ru.university.retail.service.SaleService;

@RestController
@RequestMapping("/api/sales")
@RequiredArgsConstructor
@Tag(name = "Продажи")
public class SaleController {
  private final SaleService service;

  @Operation(summary = "Зарегистрировать продажу и списать остаток")
  @PostMapping
  public Sale create(@Valid @RequestBody SaleRequest request, Authentication authentication) {
    return service.create(request, authentication);
  }

  @Operation(summary = "Изменить состав или магазин продажи с пересчётом остатков")
  @PutMapping("/{id}")
  public Sale update(@PathVariable Long id, @Valid @RequestBody SaleRequest request) {
    return service.update(id, request);
  }

  @Operation(summary = "Удалить продажу и вернуть товары на остаток")
  @DeleteMapping("/{id}")
  public void delete(@PathVariable Long id) {
    service.delete(id);
  }

  @Operation(summary = "История продаж с фильтрами и пагинацией")
  @GetMapping
  public Page<Sale> list(
      @RequestParam(required = false) Long storeId,
      @RequestParam(required = false) LocalDate from,
      @RequestParam(required = false) LocalDate to,
      @RequestParam(defaultValue = "0") int page,
      @RequestParam(defaultValue = "20") int size,
      @RequestParam(defaultValue = "soldAt,desc") String sort) {
    return service.list(storeId, from, to, page, size, sort);
  }

  @Operation(summary = "Продажа по ID")
  @GetMapping("/{id}")
  public Sale get(@PathVariable Long id) {
    return service.get(id);
  }
}
