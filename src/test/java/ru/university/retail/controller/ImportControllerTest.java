package ru.university.retail.controller;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.*;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockMultipartFile;
import ru.university.retail.model.*;
import ru.university.retail.repository.*;
import ru.university.retail.service.SupplierPriceImportService;

class ImportControllerTest {
  @Test
  void importsValidCsvAndReportsBadRows() {
    ProductRepository products = mock(ProductRepository.class);
    CategoryRepository categories = mock(CategoryRepository.class);
    SupplierRepository suppliers = mock(SupplierRepository.class);
    ImportController controller =
        new ImportController(new SupplierPriceImportService(products, categories, suppliers));
    Category category = new Category();
    category.setName("Clothes");
    Supplier supplier = new Supplier();
    supplier.setName("Textile");
    when(categories.findAll()).thenReturn(List.of(category));
    when(suppliers.findAll()).thenReturn(List.of(supplier));
    when(products.save(any(Product.class))).thenAnswer(inv -> inv.getArgument(0));
    String csv =
        "title,category,supplier,price\nShirt,Clothes,Textile,100\nBad,Clothes,Textile,no-number\n";
    MockMultipartFile file =
        new MockMultipartFile(
            "file",
            "prices.csv",
            "text/csv",
            csv.getBytes(java.nio.charset.StandardCharsets.UTF_8));
    Map<String, Object> result = controller.csv(file);
    assertThat(result.get("imported")).isEqualTo(1);
    assertThat((List<?>) result.get("errors")).hasSize(1);
    verify(products).save(argThat(p -> p.getTitle().equals("Shirt") && p.getPrice() == 100));
  }
}
