package ru.university.retail.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.io.*;
import java.time.*;
import java.util.*;
import lombok.RequiredArgsConstructor;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.xssf.usermodel.XSSFColor;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import ru.university.retail.repository.SaleRepository;

@RestController
@RequestMapping("/api/reports/revenue")
@RequiredArgsConstructor
@Tag(name = "Отчёты по выручке")
public class RevenueReportController {
  private final SaleRepository sales;

  @Operation(summary = "Отчёт о выручке за период")
  @GetMapping
  public List<Map<String, Object>> revenue(
      @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
      @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
      @RequestParam(required = false) Long storeId) {
    if (from.isAfter(to)) throw new IllegalArgumentException("from must be on or before to");
    return sales
        .search(storeId, from.atStartOfDay(), to.plusDays(1).atStartOfDay(), Pageable.unpaged())
        .getContent()
        .stream()
        .map(
            s -> {
              long sum =
                  s.getItems().stream()
                      .mapToLong(i -> (long) i.getQuantity() * i.getPriceAtSaleTime())
                      .sum();
              return Map.<String, Object>of(
                  "saleId",
                  s.getId(),
                  "storeId",
                  s.getStore().getId(),
                  "soldAt",
                  s.getSoldAt(),
                  "revenue",
                  sum);
            })
        .toList();
  }

  @Operation(summary = "Скачать Excel-отчёт с тепловой картой")
  @GetMapping("/export")
  public ResponseEntity<byte[]> export(
      @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
      @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
      @RequestParam(required = false) Long storeId,
      @RequestParam(defaultValue = "xlsx") String format)
      throws IOException {
    if (!format.equalsIgnoreCase("xlsx"))
      throw new IllegalArgumentException("Only xlsx format is supported");
    var data = revenue(from, to, storeId);
    try (Workbook wb = new XSSFWorkbook();
        ByteArrayOutputStream out = new ByteArrayOutputStream()) {
      Sheet sheet = wb.createSheet("Выручка");
      Row head = sheet.createRow(0);
      String[] headers = {"ID продажи", "Магазин", "Дата и время", "Выручка, руб."};
      for (int c = 0; c < headers.length; c++) head.createCell(c).setCellValue(headers[c]);
      int n = 1;
      for (var item : data) {
        Row row = sheet.createRow(n++);
        row.createCell(0).setCellValue(((Number) item.get("saleId")).longValue());
        row.createCell(1).setCellValue(((Number) item.get("storeId")).longValue());
        row.createCell(2).setCellValue(item.get("soldAt").toString());
        row.createCell(3).setCellValue(((Number) item.get("revenue")).doubleValue());
      }
      for (int c = 0; c < headers.length; c++) sheet.autoSizeColumn(c);
      var raw =
          sales
              .search(
                  storeId, from.atStartOfDay(), to.plusDays(1).atStartOfDay(), Pageable.unpaged())
              .getContent();
      Map<String, double[]> matrix = new TreeMap<>();
      for (var sale : raw)
        for (var line : sale.getItems())
          matrix
                  .computeIfAbsent(line.getProduct().getCategory().getName(), k -> new double[24])[
                  sale.getSoldAt().getHour()] +=
              (long) line.getQuantity() * line.getPriceAtSaleTime();
      Sheet heat = wb.createSheet("Категории и время");
      Row hh = heat.createRow(0);
      hh.createCell(0).setCellValue("Категория / час");
      for (int h = 0; h < 24; h++) hh.createCell(h + 1).setCellValue(h);
      int rr = 1;
      for (var entry : matrix.entrySet()) {
        Row r = heat.createRow(rr++);
        r.createCell(0).setCellValue(entry.getKey());
        for (int h = 0; h < 24; h++) r.createCell(h + 1).setCellValue(entry.getValue()[h]);
      }
      heat.createFreezePane(1, 1);
      if (!matrix.isEmpty()) {
        SheetConditionalFormatting cf = heat.getSheetConditionalFormatting();
        ConditionalFormattingRule rule = cf.createConditionalFormattingColorScaleRule();
        ColorScaleFormatting scale = rule.getColorScaleFormatting();
        scale.getThresholds()[0].setRangeType(ConditionalFormattingThreshold.RangeType.MIN);
        scale.getThresholds()[1].setRangeType(ConditionalFormattingThreshold.RangeType.PERCENTILE);
        scale.getThresholds()[1].setValue(50d);
        scale.getThresholds()[2].setRangeType(ConditionalFormattingThreshold.RangeType.MAX);
        scale.setColors(
            new Color[] {
              new XSSFColor(java.awt.Color.WHITE, null),
              new XSSFColor(new java.awt.Color(255, 230, 153), null),
              new XSSFColor(new java.awt.Color(192, 0, 0), null)
            });
        cf.addConditionalFormatting(
            new CellRangeAddress[] {new CellRangeAddress(1, matrix.size(), 1, 24)}, rule);
      }
      heat.autoSizeColumn(0);
      for (int c = 1; c <= 24; c++) heat.setColumnWidth(c, 2200);
      wb.write(out);
      return ResponseEntity.ok()
          .contentType(
              MediaType.parseMediaType(
                  "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
          .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=revenue.xlsx")
          .body(out.toByteArray());
    }
  }
}
