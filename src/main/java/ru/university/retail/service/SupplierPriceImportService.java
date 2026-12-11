package ru.university.retail.service;

import java.io.IOException;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import ru.university.retail.model.Category;
import ru.university.retail.model.Product;
import ru.university.retail.model.Supplier;
import ru.university.retail.repository.CategoryRepository;
import ru.university.retail.repository.ProductRepository;
import ru.university.retail.repository.SupplierRepository;

@Service
@RequiredArgsConstructor
public class SupplierPriceImportService {
  private final ProductRepository products;
  private final CategoryRepository categories;
  private final SupplierRepository suppliers;

  @Transactional
  public Map<String, Object> importCsv(MultipartFile file) {
    if (file.isEmpty()) throw new IllegalArgumentException("CSV file is empty");
    List<Map<String, Object>> errors = new ArrayList<>();
    int imported = 0;
    int row = 1;

    try (Reader reader = new InputStreamReader(file.getInputStream(), StandardCharsets.UTF_8);
        CSVParser parser =
            CSVFormat.DEFAULT
                .builder()
                .setHeader()
                .setSkipHeaderRecord(true)
                .setTrim(true)
                .build()
                .parse(reader)) {
      for (CSVRecord record : parser) {
        row++;
        try {
          String title = record.get("title");
          String categoryName = record.get("category");
          String supplierName = record.get("supplier");
          int price = Integer.parseInt(record.get("price"));
          if (title.isBlank() || price < 0)
            throw new IllegalArgumentException("title must not be blank and price must be >= 0");

          Category category = findOrCreateCategory(categoryName);
          Supplier supplier = findOrCreateSupplier(supplierName);
          Product product = new Product();
          product.setTitle(title);
          product.setCategory(category);
          product.setSupplier(supplier);
          product.setPrice(price);
          products.save(product);
          imported++;
        } catch (Exception exception) {
          errors.add(
              Map.of(
                  "row",
                  row,
                  "message",
                  exception.getMessage() == null ? "invalid row" : exception.getMessage()));
        }
      }
    } catch (IOException exception) {
      throw new IllegalArgumentException("Cannot read CSV", exception);
    }
    return Map.of("imported", imported, "errors", errors);
  }

  private Category findOrCreateCategory(String name) {
    return categories.findAll().stream()
        .filter(category -> category.getName().equalsIgnoreCase(name))
        .findFirst()
        .orElseGet(
            () -> {
              Category category = new Category();
              category.setName(name);
              return categories.save(category);
            });
  }

  private Supplier findOrCreateSupplier(String name) {
    return suppliers.findAll().stream()
        .filter(supplier -> supplier.getName().equalsIgnoreCase(name))
        .findFirst()
        .orElseGet(
            () -> {
              Supplier supplier = new Supplier();
              supplier.setName(name);
              return suppliers.save(supplier);
            });
  }
}
