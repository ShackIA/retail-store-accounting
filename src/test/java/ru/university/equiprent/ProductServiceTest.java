
package ru.university.equiprent;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import ru.university.equiprent.dto.ProductRequest;
import ru.university.equiprent.exception.ResourceNotFoundException;
import ru.university.equiprent.model.Category;
import ru.university.equiprent.model.Product;
import ru.university.equiprent.model.Supplier;
import ru.university.equiprent.repository.CategoryRepository;
import ru.university.equiprent.repository.ProductRepository;
import ru.university.equiprent.repository.SupplierRepository;
import ru.university.equiprent.service.ProductService;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock
    private ProductRepository products;

    @Mock
    private CategoryRepository categories;

    @Mock
    private SupplierRepository suppliers;

    @InjectMocks
    private ProductService productService;

    @Test
    void getProductById() {
        Product product = Product.builder()
                .id(1L)
                .title("Ноутбук Lenovo")
                .price(new BigDecimal("57000"))
                .stockQuantity(5)
                .build();

        when(products.findById(1L)).thenReturn(Optional.of(product));

        Product result = productService.get(1L);

        assertNotNull(result);
        assertEquals("Ноутбук Lenovo", result.getTitle());
        assertEquals(new BigDecimal("57000"), result.getPrice());
        verify(products).findById(1L);
    }

    @Test
    void getProductByIdWhenNotFound() {
        when(products.findById(999L)).thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> productService.get(999L)
        );
    }

    @Test
    void findProductsWithLowStock() {
        Product product1 = Product.builder()
                .id(1L)
                .title("Ноутбук")
                .stockQuantity(5)
                .build();

        Product product2 = Product.builder()
                .id(2L)
                .title("Монитор")
                .stockQuantity(15)
                .build();

        when(products.findAll()).thenReturn(List.of(product1, product2));

        List<Product> result = productService.findAll(null, null, true);

        assertEquals(1, result.size());
        assertEquals("Ноутбук", result.get(0).getTitle());
        assertTrue(result.get(0).getStockQuantity() <= 5);
    }

    @Test
    void createProduct() {
        Category category = Category.builder()
                .id(1L)
                .name("Электроника")
                .build();

        Supplier supplier = Supplier.builder()
                .id(1L)
                .name("ООО ТехноСнаб")
                .build();

        ProductRequest request = new ProductRequest(
                "Ноутбук Lenovo",
                1L,
                1L,
                new BigDecimal("57000"),
                10,
                null
        );

        when(categories.findById(1L)).thenReturn(Optional.of(category));
        when(suppliers.findById(1L)).thenReturn(Optional.of(supplier));
        when(products.save(any(Product.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Product result = productService.create(request);

        assertEquals("Ноутбук Lenovo", result.getTitle());
        assertEquals(new BigDecimal("57000"), result.getPrice());
        assertEquals(10, result.getStockQuantity());
        assertEquals(category, result.getCategory());
        assertEquals(supplier, result.getSupplier());

        verify(products).save(any(Product.class));
    }
}
