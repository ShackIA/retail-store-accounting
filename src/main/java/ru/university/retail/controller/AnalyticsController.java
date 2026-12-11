package ru.university.retail.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.math.*;
import java.time.*;
import java.util.*;
import java.util.stream.*;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import ru.university.retail.dto.*;
import ru.university.retail.repository.SaleItemRepository;

@RestController
@RequestMapping("/api/analytics")
@RequiredArgsConstructor
@Tag(name = "Аналитика")
public class AnalyticsController {
  private final SaleItemRepository items;
  private final ru.university.retail.repository.ProductRepository products;
  private final ru.university.retail.repository.InventoryRepository inventory;
  private final ru.university.retail.repository.SaleItemRepository sales;

  @Operation(summary = "Топ продаваемых товаров за период")
  @GetMapping("/top-products")
  public List<TopProductDto> top(@RequestParam(defaultValue = "month") String period) {
    LocalDate today = LocalDate.now();
    LocalDate start =
        switch (period.toLowerCase()) {
          case "week" -> today.minusDays(6);
          case "month" -> today.withDayOfMonth(1);
          case "year" -> today.withDayOfYear(1);
          case "all" -> LocalDate.of(1970, 1, 1);
          default -> throw new IllegalArgumentException("period must be week, month, year or all");
        };
    return items.top(start.atStartOfDay(), today.plusDays(1).atStartOfDay()).stream()
        .limit(10)
        .map(
            r ->
                new TopProductDto(
                    (Long) r[0],
                    (String) r[1],
                    ((Number) r[2]).longValue(),
                    ((Number) r[3]).longValue()))
        .toList();
  }

  @Operation(summary = "ABC-анализ продаж за период")
  @GetMapping("/abc")
  public List<AbcAnalysisDto> abc(
      @RequestParam(required = false) LocalDate from,
      @RequestParam(required = false) LocalDate to) {
    LocalDate end = to == null ? LocalDate.now() : to,
        start = from == null ? end.minusMonths(12) : from;
    if (start.isAfter(end)) throw new IllegalArgumentException("from must be on or before to");
    List<Object[]> rows = items.abc(start.atStartOfDay(), end.plusDays(1).atStartOfDay());
    BigDecimal total =
        rows.stream()
            .map(r -> BigDecimal.valueOf(((Number) r[2]).longValue()))
            .reduce(BigDecimal.ZERO, BigDecimal::add);
    BigDecimal running = BigDecimal.ZERO;
    List<AbcAnalysisDto> out = new ArrayList<>();
    for (Object[] r : rows) {
      BigDecimal revenue = BigDecimal.valueOf(((Number) r[2]).longValue());
      BigDecimal cumulativeShare =
          total.signum() == 0 ? BigDecimal.ONE : running.divide(total, 6, RoundingMode.HALF_UP);
      String cls =
          cumulativeShare.compareTo(new BigDecimal("0.80")) < 0
              ? "A"
              : cumulativeShare.compareTo(new BigDecimal("0.95")) < 0 ? "B" : "C";
      out.add(new AbcAnalysisDto((Long) r[0], (String) r[1], revenue, cls));
      running = running.add(revenue);
    }
    return out;
  }

  @Operation(summary = "Прогноз остатка товара до исчерпания")
  @GetMapping("/stockout/{productId}")
  public Map<String, Object> stockout(
      @PathVariable Long productId, @RequestParam(defaultValue = "30") int days) {
    if (days < 1 || days > 365) throw new IllegalArgumentException("days must be from 1 to 365");
    var p =
        products
            .findById(productId)
            .orElseThrow(
                () -> new ru.university.retail.exception.NotFoundException("Product not found"));
    long qty = inventory.totalForProduct(productId);
    long sold = sales.soldSince(productId, LocalDateTime.now().minusDays(days));
    double rate = (double) sold / days;
    Object estimate = rate == 0 ? "no recent sales" : Math.ceil(qty / rate);
    return Map.of(
        "productId",
        productId,
        "productTitle",
        p.getTitle(),
        "currentStock",
        qty,
        "daysObserved",
        days,
        "unitsSold",
        sold,
        "averageDailySales",
        rate,
        "estimatedDaysUntilStockout",
        estimate);
  }
}
