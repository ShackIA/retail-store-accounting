package ru.university.retail.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

import java.util.*;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;
import ru.university.retail.dto.StockRequest;
import ru.university.retail.model.*;
import ru.university.retail.repository.*;
import ru.university.retail.service.InventoryService;
import ru.university.retail.service.StockAlertService;

class InventoryControllerTest {
  @Test
  void filtersStockUpdatesRestockDateAndAlerts() {
    InventoryRepository inventory = mock(InventoryRepository.class);
    ProductRepository products = mock(ProductRepository.class);
    StoreRepository stores = mock(StoreRepository.class);
    StockAlertService alerts = mock(StockAlertService.class);
    InventoryService service = new InventoryService(inventory, products, stores, alerts);
    InventoryController controller = new InventoryController(service);
    ReflectionTestUtils.setField(service, "threshold", 5);
    Product product = new Product();
    product.setId(7L);
    product.setTitle("T-shirt");
    product.setPrice(100);
    Store store = new Store();
    store.setId(1L);
    Inventory row = new Inventory();
    row.setProduct(product);
    row.setStore(store);
    row.setQuantity(2);
    when(inventory.findAll()).thenReturn(List.of(row));
    when(inventory.findByStoreId(1L)).thenReturn(List.of(row));
    when(inventory.findByProductId(7L)).thenReturn(List.of(row));
    when(products.findById(7L)).thenReturn(Optional.of(product));
    when(stores.findById(1L)).thenReturn(Optional.of(store));
    when(inventory.findByStoreIdAndProductId(1L, 7L)).thenReturn(Optional.of(row));
    when(inventory.save(row)).thenReturn(row);
    when(alerts.subscribe()).thenReturn(new SseEmitter());

    assertThat(controller.all(null, null)).containsExactly(row);
    assertThat(controller.all(1L, 7L)).containsExactly(row);
    assertThat(controller.all(null, 7L)).containsExactly(row);
    controller.set(new StockRequest(1L, 7L, 4));
    assertThat(product.getLastRestockedAt()).isNotNull();
    verify(products).save(product);
    verify(alerts).low(7L, "T-shirt", 1L, 4, 5);
    assertThat(controller.alerts()).isInstanceOf(SseEmitter.class);
    controller.delete(1L, 7L);
    verify(inventory).delete(row);
  }
}
