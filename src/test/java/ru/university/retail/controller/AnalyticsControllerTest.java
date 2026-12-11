package ru.university.retail.controller;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.time.LocalDate;
import java.util.*;
import org.junit.jupiter.api.Test;
import ru.university.retail.model.Product;
import ru.university.retail.repository.*;
import ru.university.retail.service.AnalyticsService;

class AnalyticsControllerTest {
  @Test
  void topAbcAndStockoutAnalytics() {
    SaleItemRepository items = mock(SaleItemRepository.class);
    ProductRepository products = mock(ProductRepository.class);
    InventoryRepository inventory = mock(InventoryRepository.class);
    AnalyticsController controller =
        new AnalyticsController(new AnalyticsService(items, products, inventory));
    when(items.top(any(), any()))
        .thenReturn(List.<Object[]>of(new Object[] {7L, "Shirt", 2L, 3980L}));
    assertThat(controller.top("week"))
        .singleElement()
        .satisfies(
            x -> {
              assertThat(x.productId()).isEqualTo(7L);
              assertThat(x.quantitySold()).isEqualTo(2L);
            });
    when(items.abc(any(), any())).thenReturn(List.<Object[]>of(new Object[] {7L, "Shirt", 3980L}));
    assertThat(controller.abc(LocalDate.now().minusDays(1), LocalDate.now()))
        .singleElement()
        .satisfies(x -> assertThat(x.abcClass()).isEqualTo("A"));
    Product p = new Product();
    p.setId(7L);
    p.setTitle("Shirt");
    when(products.findById(7L)).thenReturn(Optional.of(p));
    when(inventory.totalForProduct(7L)).thenReturn(18L);
    when(items.soldSince(eq(7L), any())).thenReturn(2L);
    assertThat(controller.stockout(7L, 30))
        .containsEntry("currentStock", 18L)
        .containsEntry("unitsSold", 2L)
        .containsEntry("estimatedDaysUntilStockout", 270d);
  }

  @Test
  void rejectsUnsupportedPeriodsAndInvalidDateRanges() {
    AnalyticsController controller =
        new AnalyticsController(
            new AnalyticsService(
                mock(SaleItemRepository.class),
                mock(ProductRepository.class),
                mock(InventoryRepository.class)));
    assertThatThrownBy(() -> controller.top("quarter"))
        .isInstanceOf(IllegalArgumentException.class);
    assertThatThrownBy(() -> controller.abc(LocalDate.now(), LocalDate.now().minusDays(1)))
        .isInstanceOf(IllegalArgumentException.class);
    assertThatThrownBy(() -> controller.stockout(1L, 0))
        .isInstanceOf(IllegalArgumentException.class);
  }
}
