package ru.university.retail.service;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.university.retail.model.Sale;
import ru.university.retail.repository.SaleRepository;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class RevenueReportService {
  private final SaleRepository sales;

  public List<Map<String, Object>> revenue(LocalDate from, LocalDate to, Long storeId) {
    validateRange(from, to);
    return sales
        .search(storeId, from.atStartOfDay(), to.plusDays(1).atStartOfDay(), Pageable.unpaged())
        .getContent()
        .stream()
        .map(
            sale -> {
              long total =
                  sale.getItems().stream()
                      .mapToLong(item -> (long) item.getQuantity() * item.getPriceAtSaleTime())
                      .sum();
              return Map.<String, Object>of(
                  "saleId",
                  sale.getId(),
                  "storeId",
                  sale.getStore().getId(),
                  "soldAt",
                  sale.getSoldAt(),
                  "revenue",
                  total);
            })
        .toList();
  }

  public List<Sale> salesForPeriod(LocalDate from, LocalDate to, Long storeId) {
    validateRange(from, to);
    return sales
        .search(storeId, from.atStartOfDay(), to.plusDays(1).atStartOfDay(), Pageable.unpaged())
        .getContent();
  }

  private void validateRange(LocalDate from, LocalDate to) {
    if (from == null || to == null) throw new IllegalArgumentException("from and to are required");
    if (from.isAfter(to)) throw new IllegalArgumentException("from must be on or before to");
  }
}
