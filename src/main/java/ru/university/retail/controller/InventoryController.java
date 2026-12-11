package ru.university.retail.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.time.LocalDate;
import java.util.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;
import ru.university.retail.dto.StockRequest;
import ru.university.retail.exception.NotFoundException;
import ru.university.retail.model.*;
import ru.university.retail.repository.*;
import ru.university.retail.service.StockAlertService;

@RestController
@RequestMapping("/api/inventory")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Склад")
public class InventoryController {
  private final InventoryRepository inventory;
  private final ProductRepository products;
  private final StoreRepository stores;
  private final StockAlertService alerts;

  @Value("${app.stock.low-threshold}")
  int threshold;

  @Operation(summary = "Остатки с фильтрами по магазину и товару")
  @GetMapping
  public List<Inventory> all(
      @RequestParam(required = false) Long storeId,
      @RequestParam(required = false) Long productId) {
    if (storeId != null) return inventory.findByStoreId(storeId);
    if (productId != null) return inventory.findByProductId(productId);
    return inventory.findAll();
  }

  @Operation(summary = "Установить остаток товара в магазине")
  @PutMapping
  @Transactional
  public Inventory set(@Valid @RequestBody StockRequest r) {
    var p =
        products
            .findById(r.productId())
            .orElseThrow(() -> new NotFoundException("Product not found"));
    var s =
        stores.findById(r.storeId()).orElseThrow(() -> new NotFoundException("Store not found"));
    var row = inventory.findByStoreIdAndProductId(s.getId(), p.getId()).orElseGet(Inventory::new);
    boolean restocked = r.quantity() > row.getQuantity();
    row.setProduct(p);
    row.setStore(s);
    row.setQuantity(r.quantity());
    Inventory saved = inventory.save(row);
    if (restocked) {
      p.setLastRestockedAt(LocalDate.now());
      products.save(p);
    }
    if (saved.getQuantity() <= threshold)
      alerts.low(p.getId(), p.getTitle(), s.getId(), saved.getQuantity(), threshold);
    log.info("Stock set product={} store={} qty={}", p.getId(), s.getId(), saved.getQuantity());
    return saved;
  }

  @Operation(summary = "Поток уведомлений о низком остатке (SSE)")
  @GetMapping("/alerts")
  public SseEmitter alerts() {
    return alerts.subscribe();
  }
}
