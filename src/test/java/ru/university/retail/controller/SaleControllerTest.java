package ru.university.retail.controller;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.time.LocalDate;
import java.util.*;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.*;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.test.util.ReflectionTestUtils;
import ru.university.retail.dto.SaleRequest;
import ru.university.retail.model.*;
import ru.university.retail.repository.*;
import ru.university.retail.service.SaleService;
import ru.university.retail.service.StockAlertService;

class SaleControllerTest {
  @Test
  void createsSaleAndFiltersHistory() {
    SaleRepository sales = mock(SaleRepository.class);
    InventoryRepository stock = mock(InventoryRepository.class);
    ProductRepository products = mock(ProductRepository.class);
    StoreRepository stores = mock(StoreRepository.class);
    UserRepository users = mock(UserRepository.class);
    StockAlertService alerts = mock(StockAlertService.class);
    SaleService service = new SaleService(sales, stock, products, stores, users, alerts);
    SaleController controller = new SaleController(service);
    ReflectionTestUtils.setField(service, "threshold", 5);
    Store store = new Store();
    store.setId(1L);
    User cashier = new User();
    cashier.setUsername("cashier");
    Product product = new Product();
    product.setId(7L);
    product.setTitle("Shirt");
    product.setPrice(1990);
    Inventory row = new Inventory();
    row.setQuantity(9);
    when(stores.findById(1L)).thenReturn(Optional.of(store));
    when(users.findByUsername("cashier")).thenReturn(Optional.of(cashier));
    when(products.findById(7L)).thenReturn(Optional.of(product));
    when(stock.lockStock(1L, 7L)).thenReturn(Optional.of(row));
    when(sales.save(any(Sale.class)))
        .thenAnswer(
            inv -> {
              Sale s = inv.getArgument(0);
              s.setId(4L);
              return s;
            });
    SaleRequest request = new SaleRequest(1L, List.of(new SaleRequest.Line(7L, 2)));
    Sale saved = controller.create(request, new UsernamePasswordAuthenticationToken("cashier", ""));
    assertThat(saved.getId()).isEqualTo(4L);
    assertThat(saved.getItems()).hasSize(1);
    assertThat(saved.getItems().get(0).getPriceAtSaleTime()).isEqualTo(1990);
    assertThat(row.getQuantity()).isEqualTo(7);
    when(sales.findById(4L)).thenReturn(Optional.of(saved));

    Pageable pageable = PageRequest.of(0, 20, Sort.by(Sort.Direction.DESC, "soldAt"));
    Page<Sale> expected = new PageImpl<>(List.of(saved));
    when(sales.search(eq(1L), any(), any(), eq(pageable))).thenReturn(expected);
    assertThat(controller.list(1L, LocalDate.now(), LocalDate.now(), 0, 20, "soldAt,desc"))
        .isSameAs(expected);
    assertThat(controller.get(4L)).isSameAs(saved);
    when(stock.lockStock(1L, 7L)).thenReturn(Optional.of(row));
    Sale updated = controller.update(4L, new SaleRequest(1L, List.of(new SaleRequest.Line(7L, 3))));
    assertThat(updated.getItems()).hasSize(1);
    assertThat(updated.getItems().get(0).getQuantity()).isEqualTo(3);
    controller.delete(4L);
    assertThat(row.getQuantity()).isEqualTo(9);
  }

  @Test
  void rejectsInvalidDateRange() {
    SaleController controller =
        new SaleController(
            new SaleService(
                mock(SaleRepository.class),
                mock(InventoryRepository.class),
                mock(ProductRepository.class),
                mock(StoreRepository.class),
                mock(UserRepository.class),
                mock(StockAlertService.class)));
    assertThatThrownBy(
            () ->
                controller.list(
                    null, LocalDate.now(), LocalDate.now().minusDays(1), 0, 20, "soldAt,desc"))
        .isInstanceOf(IllegalArgumentException.class);
  }
}
