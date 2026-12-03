
package ru.university.equiprent;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import ru.university.equiprent.dto.SaleRequest;
import ru.university.equiprent.exception.ResourceNotFoundException;
import ru.university.equiprent.model.*;
import ru.university.equiprent.repository.*;
import ru.university.equiprent.service.SaleService;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SaleServiceTest {

    @Mock
    private SaleRepository sales;

    @Mock
    private StoreRepository stores;

    @Mock
    private ProductRepository products;

    @Mock
    private UserRepository users;

    @Mock
    private StoreInventoryRepository inventory;

    @InjectMocks
    private SaleService saleService;

    @Test
    void createSaleSuccessfully() {
        Store store = mock(Store.class);
        when(store.getId()).thenReturn(1L);
        User cashier = mock(User.class);
        Product product = mock(Product.class);
        StoreInventory stock = mock(StoreInventory.class);

        when(store.getAddress()).thenReturn("Тестовый магазин");

        when(stores.findById(1L)).thenReturn(Optional.of(store));
        when(users.findById(1L)).thenReturn(Optional.of(cashier));
        when(products.findByIdForUpdate(1L)).thenReturn(Optional.of(product));
        when(inventory.findForUpdate(1L, 1L)).thenReturn(Optional.of(stock));

        when(product.getId()).thenReturn(1L);
        when(product.getTitle()).thenReturn("Ноутбук Lenovo");
        when(product.getPrice()).thenReturn(new BigDecimal("57000"));
        when(product.getStockQuantity()).thenReturn(10);

        when(stock.getQuantity()).thenReturn(5);

        when(sales.save(any(Sale.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        SaleRequest request = new SaleRequest(
                1L,
                1L,
                List.of(new SaleRequest.SaleLineRequest(1L, 2))
        );

        Sale result = saleService.create(request);

        assertNotNull(result);
        assertEquals(new BigDecimal("114000"), result.getTotalRevenue());
        assertEquals(1, result.getItems().size());
        assertEquals(2, result.getItems().get(0).getQuantity());

        verify(stock).setQuantity(3);
        verify(product).setStockQuantity(8);
        verify(sales).save(any(Sale.class));
    }

    @Test
    void createSaleWhenStoreNotFound() {
        when(stores.findById(999L)).thenReturn(Optional.empty());

        SaleRequest request = new SaleRequest(
                999L,
                1L,
                List.of(new SaleRequest.SaleLineRequest(1L, 1))
        );

        assertThrows(
                ResourceNotFoundException.class,
                () -> saleService.create(request)
        );

        verify(sales, never()).save(any(Sale.class));
    }

    @Test
    void createSaleWhenProductNotFound() {
        Store store = mock(Store.class);
        User cashier = mock(User.class);

        when(stores.findById(1L)).thenReturn(Optional.of(store));
        when(users.findById(1L)).thenReturn(Optional.of(cashier));
        when(products.findByIdForUpdate(999L)).thenReturn(Optional.empty());

        SaleRequest request = new SaleRequest(
                1L,
                1L,
                List.of(new SaleRequest.SaleLineRequest(999L, 1))
        );

        assertThrows(
                ResourceNotFoundException.class,
                () -> saleService.create(request)
        );

        verify(sales, never()).save(any(Sale.class));
    }

    @Test
    void createSaleWhenNotEnoughStock() {
        Store store = mock(Store.class);
        when(store.getId()).thenReturn(1L);
        User cashier = mock(User.class);
        Product product = mock(Product.class);
        StoreInventory stock = mock(StoreInventory.class);

        when(stores.findById(1L)).thenReturn(Optional.of(store));
        when(users.findById(1L)).thenReturn(Optional.of(cashier));
        when(products.findByIdForUpdate(1L)).thenReturn(Optional.of(product));
        when(inventory.findForUpdate(1L, 1L)).thenReturn(Optional.of(stock));

        when(product.getId()).thenReturn(1L);
        when(product.getTitle()).thenReturn("Ноутбук Lenovo");
        when(stock.getQuantity()).thenReturn(2);

        SaleRequest request = new SaleRequest(
                1L,
                1L,
                List.of(new SaleRequest.SaleLineRequest(1L, 5))
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> saleService.create(request)
        );

        verify(stock, never()).setQuantity(anyInt());
        verify(sales, never()).save(any(Sale.class));
    }
}
