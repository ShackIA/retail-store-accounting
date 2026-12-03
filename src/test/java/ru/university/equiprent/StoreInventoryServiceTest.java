
package ru.university.equiprent;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import ru.university.equiprent.dto.InventoryRequest;
import ru.university.equiprent.exception.ResourceNotFoundException;
import ru.university.equiprent.model.*;
import ru.university.equiprent.repository.*;
import ru.university.equiprent.service.StoreInventoryService;

import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class StoreInventoryServiceTest {

    @Mock
    private StoreInventoryRepository inventory;

    @Mock
    private ProductRepository products;

    @Mock
    private StoreRepository stores;

    @InjectMocks
    private StoreInventoryService inventoryService;

    @Test
    void findAllWithoutStoreId() {
        when(inventory.findAll()).thenReturn(List.of());

        List<StoreInventory> result = inventoryService.findAll(null);

        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(inventory).findAll();
    }

    @Test
    void findAllByStoreId() {
        when(inventory.findByStoreId(1L)).thenReturn(List.of());

        List<StoreInventory> result = inventoryService.findAll(1L);

        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(inventory).findByStoreId(1L);
    }

    @Test
    void createInventorySuccessfully() {
        Product product = mock(Product.class);
        Store store = mock(Store.class);
        StoreInventory row = mock(StoreInventory.class);

        when(product.getId()).thenReturn(1L);
        when(store.getId()).thenReturn(1L);

        when(products.findById(1L)).thenReturn(Optional.of(product));
        when(stores.findById(1L)).thenReturn(Optional.of(store));
        when(inventory.findByStoreIdAndProductId(1L, 1L))
                .thenReturn(Optional.of(row));

        when(row.getProduct()).thenReturn(product);
        when(row.getQuantity()).thenReturn(5);

        when(inventory.save(row)).thenReturn(row);
        when(inventory.findAll()).thenReturn(List.of(row));

        InventoryRequest request = new InventoryRequest(1L, 1L, 5);

        StoreInventory result = inventoryService.create(request);

        assertNotNull(result);
        verify(row).setQuantity(5);
        verify(product).setStockQuantity(5);
        verify(inventory).save(row);
    }

    @Test
    void createInventoryWhenProductNotFound() {
        when(products.findById(999L)).thenReturn(Optional.empty());

        InventoryRequest request = new InventoryRequest(1L, 999L, 5);

        assertThrows(
                ResourceNotFoundException.class,
                () -> inventoryService.create(request)
        );

        verify(inventory, never()).save(any(StoreInventory.class));
    }

    @Test
    void updateInventorySuccessfully() {
        StoreInventory row = mock(StoreInventory.class);
        Product product = mock(Product.class);

        AtomicInteger quantity = new AtomicInteger(3);

        when(inventory.findById(1L)).thenReturn(Optional.of(row));
        when(row.getProduct()).thenReturn(product);
        when(product.getId()).thenReturn(1L);

        when(row.getQuantity()).thenAnswer(invocation -> quantity.get());

        doAnswer(invocation -> {
            quantity.set(invocation.getArgument(0));
            return null;
        }).when(row).setQuantity(7);

        when(inventory.findAll()).thenReturn(List.of(row));

        StoreInventory result = inventoryService.update(1L, 7);

        assertNotNull(result);
        assertEquals(7, result.getQuantity());
        verify(row).setQuantity(7);
        verify(product).setStockQuantity(7);
    }

    @Test
    void updateInventoryWithNegativeQuantity() {
        assertThrows(
                IllegalArgumentException.class,
                () -> inventoryService.update(1L, -5)
        );

        verify(inventory, never()).findById(anyLong());
    }

    @Test
    void deleteInventorySuccessfully() {
        StoreInventory row = mock(StoreInventory.class);
        Product product = mock(Product.class);

        when(inventory.findById(1L)).thenReturn(Optional.of(row));
        when(row.getProduct()).thenReturn(product);
        when(row.getQuantity()).thenReturn(3);
        when(product.getStockQuantity()).thenReturn(10);

        inventoryService.delete(1L);

        verify(inventory).delete(row);
        verify(product).setStockQuantity(7);
    }

    @Test
    void deleteInventoryWhenNotFound() {
        when(inventory.findById(999L)).thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> inventoryService.delete(999L)
        );

        verify(inventory, never()).delete(any(StoreInventory.class));
    }
}
