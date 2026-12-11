package ru.university.retail.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import ru.university.retail.service.SupplierPriceImportService;

@RestController
@RequestMapping("/api/import")
@RequiredArgsConstructor
@Tag(name = "Импорт прайс-листа")
public class ImportController {
  private final SupplierPriceImportService service;

  @Operation(summary = "Импорт товаров из CSV-прайс-листа")
  @PostMapping(value = "/supplier-price-list", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
  public Map<String, Object> csv(@RequestPart("file") MultipartFile file) {
    return service.importCsv(file);
  }
}
