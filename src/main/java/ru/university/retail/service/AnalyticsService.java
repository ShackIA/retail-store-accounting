package ru.university.retail.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.university.retail.dto.AbcAnalysisDto;
import ru.university.retail.dto.TopProductDto;
import ru.university.retail.exception.NotFoundException;
import ru.university.retail.repository.InventoryRepository;
import ru.university.retail.repository.ProductRepository;
import ru.university.retail.repository.SaleItemRepository;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AnalyticsService {
  private final SaleItemRepository items;
  private final ProductRepository products;
  private final InventoryRepository inventory;

  public List<TopProductDto> topProducts(String period) {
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
            row ->
                new TopProductDto(
                    (Long) row[0],
                    (String) row[1],
                    ((Number) row[2]).longValue(),
                    ((Number) row[3]).longValue()))
        .toList();
  }

  public List<AbcAnalysisDto> abc(LocalDate from, LocalDate to) {
    LocalDate end = to == null ? LocalDate.now() : to;
    LocalDate start = from == null ? end.minusMonths(12) : from;
    if (start.isAfter(end)) throw new IllegalArgumentException("from must be on or before to");

    List<Object[]> rows = items.abc(start.atStartOfDay(), end.plusDays(1).atStartOfDay());
    BigDecimal total =
        rows.stream()
            .map(row -> BigDecimal.valueOf(((Number) row[2]).longValue()))
            .reduce(BigDecimal.ZERO, BigDecimal::add);
    BigDecimal running = BigDecimal.ZERO;
    List<AbcAnalysisDto> result = new ArrayList<>();
    for (Object[] row : rows) {
      BigDecimal revenue = BigDecimal.valueOf(((Number) row[2]).longValue());
      BigDecimal cumulativeShare =
          total.signum() == 0 ? BigDecimal.ONE : running.divide(total, 6, RoundingMode.HALF_UP);
      String classification =
          cumulativeShare.compareTo(new BigDecimal("0.80")) < 0
              ? "A"
              : cumulativeShare.compareTo(new BigDecimal("0.95")) < 0 ? "B" : "C";
      result.add(new AbcAnalysisDto((Long) row[0], (String) row[1], revenue, classification));
      running = running.add(revenue);
    }
    return result;
  }

  public Map<String, Object> stockout(Long productId, int days) {
    if (days < 1 || days > 365) throw new IllegalArgumentException("days must be from 1 to 365");
    var product =
        products.findById(productId).orElseThrow(() -> new NotFoundException("Product not found"));
    long quantity = inventory.totalForProduct(productId);
    long sold = items.soldSince(productId, LocalDateTime.now().minusDays(days));
    double rate = (double) sold / days;
    Object estimate = rate == 0 ? "no recent sales" : Math.ceil(quantity / rate);
    return Map.of(
        "productId",
        productId,
        "productTitle",
        product.getTitle(),
        "currentStock",
        quantity,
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
