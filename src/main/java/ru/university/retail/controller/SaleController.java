package ru.university.retail.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.time.*;
import java.util.*;
import java.util.stream.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.*;
import org.springframework.security.core.Authentication;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import ru.university.retail.dto.SaleRequest;
import ru.university.retail.exception.NotFoundException;
import ru.university.retail.model.*;
import ru.university.retail.repository.*;
import ru.university.retail.service.StockAlertService;

@RestController
@RequestMapping("/api/sales")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Продажи")
public class SaleController {
  private final SaleRepository sales;
  private final InventoryRepository stock;
  private final ProductRepository products;
  private final StoreRepository stores;
  private final UserRepository users;
  private final StockAlertService alerts;

  @Value("${app.stock.low-threshold}")
  int threshold;

  @Operation(summary = "Зарегистрировать продажу и списать остаток")
  @PostMapping
  @Transactional
  public Sale create(@Valid @RequestBody SaleRequest r, Authentication auth) {
    Store s =
        stores.findById(r.storeId()).orElseThrow(() -> new NotFoundException("Store not found"));
    User cashier = users.findByUsername(auth.getName()).orElseThrow();
    Sale sale = new Sale();
    sale.setStore(s);
    sale.setCashier(cashier);
    Map<Long, Integer> counts =
        r.items().stream()
            .collect(
                Collectors.toMap(
                    SaleRequest.Line::productId, SaleRequest.Line::quantity, Integer::sum));
    for (var entry : counts.entrySet()) {
      Product p =
          products
              .findById(entry.getKey())
              .orElseThrow(() -> new NotFoundException("Product " + entry.getKey() + " not found"));
      Inventory i =
          stock
              .lockStock(s.getId(), p.getId())
              .orElseThrow(
                  () ->
                      new IllegalArgumentException(
                          "No stock record for product " + p.getId() + " at store " + s.getId()));
      if (i.getQuantity() < entry.getValue())
        throw new IllegalArgumentException(
            "Insufficient stock for product "
                + p.getTitle()
                + ": available "
                + i.getQuantity()
                + ", requested "
                + entry.getValue());
      i.setQuantity(i.getQuantity() - entry.getValue());
      SaleItem item = new SaleItem();
      item.setSale(sale);
      item.setProduct(p);
      item.setQuantity(entry.getValue());
      item.setPriceAtSaleTime(p.getPrice());
      sale.getItems().add(item);
      if (i.getQuantity() <= threshold)
        alerts.low(p.getId(), p.getTitle(), s.getId(), i.getQuantity(), threshold);
    }
    Sale saved = sales.save(sale);
    log.info(
        "Sale {} registered at store {} by {}", saved.getId(), s.getId(), cashier.getUsername());
    return saved;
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
    LocalDateTime f = (from == null ? LocalDate.of(1970, 1, 1) : from).atStartOfDay(),
        t = (to == null ? LocalDate.now().plusDays(1) : to.plusDays(1)).atStartOfDay();
    if (!f.isBefore(t)) throw new IllegalArgumentException("from must be on or before to");
    String[] parts = sort.split(",", 2);
    String property = parts[0].trim();
    Sort.Direction direction = Sort.Direction.DESC;
    if (parts.length > 1)
      try {
        direction = Sort.Direction.fromString(parts[1].trim());
      } catch (IllegalArgumentException ignored) {
      }
    Sort ordering =
        Set.of("soldAt", "id").contains(property)
            ? Sort.by(direction, property)
            : Sort.by(Sort.Direction.DESC, "soldAt");
    Pageable pageable =
        PageRequest.of(Math.max(0, page), Math.min(100, Math.max(1, size)), ordering);
    return sales.search(storeId, f, t, pageable);
  }

  @Operation(summary = "Продажа по ID")
  @GetMapping("/{id}")
  public Sale get(@PathVariable Long id) {
    return sales.findById(id).orElseThrow(() -> new NotFoundException("Sale not found"));
  }
}
