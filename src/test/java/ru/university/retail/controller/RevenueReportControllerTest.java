package ru.university.retail.controller;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.io.ByteArrayInputStream;
import java.time.*;
import java.util.*;
import org.apache.poi.ss.usermodel.WorkbookFactory;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.*;
import ru.university.retail.model.*;
import ru.university.retail.repository.SaleRepository;
import ru.university.retail.service.RevenueReportService;

class RevenueReportControllerTest {
  @Test
  void returnsRevenueAndExcelWorkbook() throws Exception {
    SaleRepository repository = mock(SaleRepository.class);
    RevenueReportController controller =
        new RevenueReportController(new RevenueReportService(repository));
    Store store = new Store();
    store.setId(1L);
    Category category = new Category();
    category.setName("Clothes");
    Product product = new Product();
    product.setCategory(category);
    SaleItem item = new SaleItem();
    item.setProduct(product);
    item.setQuantity(2);
    item.setPriceAtSaleTime(1990);
    Sale sale = new Sale();
    sale.setId(4L);
    sale.setStore(store);
    sale.setSoldAt(LocalDateTime.of(2026, 1, 1, 12, 0));
    sale.setItems(List.of(item));
    when(repository.search(eq(1L), any(), any(), any(Pageable.class)))
        .thenReturn(new PageImpl<>(List.of(sale)));
    LocalDate day = LocalDate.of(2026, 1, 1);
    assertThat(controller.revenue(day, day, 1L).get(0))
        .containsEntry("revenue", 3980L)
        .containsEntry("saleId", 4L);
    byte[] file = controller.export(day, day, 1L, "xlsx").getBody();
    try (var workbook = WorkbookFactory.create(new ByteArrayInputStream(file))) {
      assertThat(workbook.getSheet("Выручка").getRow(1).getCell(3).getNumericCellValue())
          .isEqualTo(3980d);
      assertThat(workbook.getSheet("Категории и время").getRow(1).getCell(13).getNumericCellValue())
          .isEqualTo(3980d);
    }
  }
}
