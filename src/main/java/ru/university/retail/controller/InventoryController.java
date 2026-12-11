package ru.university.retail.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;
import ru.university.retail.dto.StockRequest;
import ru.university.retail.model.Inventory;
import ru.university.retail.service.InventoryService;

@RestController
@RequestMapping("/api/inventory")
@RequiredArgsConstructor
@Tag(name = "Склад")
public class InventoryController {
  private final InventoryService service;

  @Operation(summary = "Остатки с фильтрами по магазину и товару")
  @GetMapping
  public List<Inventory> all(
      @RequestParam(required = false) Long storeId,
      @RequestParam(required = false) Long productId) {
    return service.list(storeId, productId);
  }

  @Operation(summary = "Установить остаток товара в магазине")
  @PutMapping
  public Inventory set(@Valid @RequestBody StockRequest r) {
    return service.set(r);
  }

  @Operation(summary = "Удалить запись об остатке")
  @DeleteMapping("/{storeId}/{productId}")
  public void delete(@PathVariable Long storeId, @PathVariable Long productId) {
    service.delete(storeId, productId);
  }

  @Operation(summary = "Поток уведомлений о низком остатке (SSE)")
  @GetMapping("/alerts")
  public SseEmitter alerts() {
    return service.subscribeToAlerts();
  }
}
