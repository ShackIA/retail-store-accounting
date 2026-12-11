package ru.university.retail.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.io.*;
import java.util.*;
import lombok.RequiredArgsConstructor;
import org.apache.commons.csv.*;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import ru.university.retail.model.*;
import ru.university.retail.repository.*;

@RestController
@RequestMapping("/api/import")
@RequiredArgsConstructor
@Tag(name = "Импорт прайс-листа")
public class ImportController {
  private final ProductRepository products;
  private final CategoryRepository categories;
  private final SupplierRepository suppliers;

  @Operation(summary = "Импорт товаров из CSV-прайс-листа")
  @PostMapping(value = "/supplier-price-list", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
  public Map<String, Object> csv(@RequestPart("file") MultipartFile file) {
    if (file.isEmpty()) throw new IllegalArgumentException("CSV file is empty");
    List<Map<String, Object>> errors = new ArrayList<>();
    int imported = 0, row = 1;
    try (Reader reader =
            new InputStreamReader(file.getInputStream(), java.nio.charset.StandardCharsets.UTF_8);
        CSVParser parser =
            CSVFormat.DEFAULT
                .builder()
                .setHeader()
                .setSkipHeaderRecord(true)
                .setTrim(true)
                .build()
                .parse(reader)) {
      for (CSVRecord r : parser) {
        row++;
        try {
          String title = r.get("title");
          String cat = r.get("category");
          String sup = r.get("supplier");
          int price = Integer.parseInt(r.get("price"));
          if (title.isBlank() || price < 0)
            throw new IllegalArgumentException("title must not be blank and price must be >= 0");
          Category c =
              categories.findAll().stream()
                  .filter(x -> x.getName().equalsIgnoreCase(cat))
                  .findFirst()
                  .orElseGet(
                      () -> {
                        Category x = new Category();
                        x.setName(cat);
                        return categories.save(x);
                      });
          Supplier s =
              suppliers.findAll().stream()
                  .filter(x -> x.getName().equalsIgnoreCase(sup))
                  .findFirst()
                  .orElseGet(
                      () -> {
                        Supplier x = new Supplier();
                        x.setName(sup);
                        return x;
                      });
          Product p = new Product();
          p.setTitle(title);
          p.setCategory(c);
          p.setSupplier(s);
          p.setPrice(price);
          products.save(p);
          imported++;
        } catch (Exception e) {
          errors.add(
              Map.of(
                  "row", row, "message", e.getMessage() == null ? "invalid row" : e.getMessage()));
        }
      }
    } catch (IOException e) {
      throw new IllegalArgumentException("Cannot read CSV", e);
    }
    return Map.of("imported", imported, "errors", errors);
  }
}
