package ru.university.retail.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import ru.university.retail.dto.AbcAnalysisDto;
import ru.university.retail.dto.TopProductDto;
import ru.university.retail.service.AnalyticsService;

@RestController
@RequestMapping("/api/analytics")
@RequiredArgsConstructor
@Tag(name = "Аналитика")
public class AnalyticsController {
  private final AnalyticsService service;

  @Operation(summary = "Топ продаваемых товаров за период")
  @GetMapping("/top-products")
  public List<TopProductDto> top(@RequestParam(defaultValue = "month") String period) {
    return service.topProducts(period);
  }

  @Operation(summary = "ABC-анализ продаж за период")
  @GetMapping("/abc")
  public List<AbcAnalysisDto> abc(
      @RequestParam(required = false) LocalDate from,
      @RequestParam(required = false) LocalDate to) {
    return service.abc(from, to);
  }

  @Operation(summary = "Прогноз остатка товара до исчерпания")
  @GetMapping("/stockout/{productId}")
  public Map<String, Object> stockout(
      @PathVariable Long productId, @RequestParam(defaultValue = "30") int days) {
    return service.stockout(productId, days);
  }
}
