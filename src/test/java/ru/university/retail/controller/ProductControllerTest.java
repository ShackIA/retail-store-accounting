package ru.university.retail.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;
import ru.university.retail.model.Category;
import ru.university.retail.model.Product;
import ru.university.retail.model.Supplier;
import ru.university.retail.repository.CategoryRepository;
import ru.university.retail.repository.InventoryRepository;
import ru.university.retail.repository.ProductRepository;
import ru.university.retail.repository.SupplierRepository;
import ru.university.retail.service.ProductService;

class ProductControllerTest {
  @Test
  void listFiltersAndProductCrudAttachAggregateStock() {
    ProductRepository products = mock(ProductRepository.class);
    InventoryRepository inventory = mock(InventoryRepository.class);
    CategoryRepository categories = mock(CategoryRepository.class);
    SupplierRepository suppliers = mock(SupplierRepository.class);
    ProductService service = new ProductService(products, inventory, categories, suppliers);
    ProductController controller = new ProductController(service);
    ReflectionTestUtils.setField(service, "threshold", 5);

    Category category = new Category();
    category.setId(3L);
    category.setName("Clothes");
    Supplier supplier = new Supplier();
    supplier.setId(3L);
    supplier.setName("Supplier");
    Product existing = product(1L, category, supplier);
    when(products.search(null, null, "", false, 5)).thenReturn(List.of(existing));
    when(products.findById(1L)).thenReturn(Optional.of(existing));
    when(inventory.totalForProduct(1L)).thenReturn(18L);
    when(categories.findById(3L)).thenReturn(Optional.of(category));
    when(suppliers.findById(3L)).thenReturn(Optional.of(supplier));
    when(products.save(any(Product.class))).thenAnswer(call -> call.getArgument(0));

    assertThat(controller.all(null, null, null, false).get(0).getStockQuantity()).isEqualTo(18);
    assertThat(controller.get(1L).getStockQuantity()).isEqualTo(18);

    Product created = product(null, category, supplier);
    created.setTitle("Created");
    assertThat(controller.create(created).getTitle()).isEqualTo("Created");
    Product updated = product(null, category, supplier);
    updated.setTitle("Updated");
    assertThat(controller.update(1L, updated).getId()).isEqualTo(1L);
    controller.delete(1L);
    verify(products).delete(existing);
    verify(products).search(null, null, "", false, 5);
  }

  private static Product product(Long id, Category category, Supplier supplier) {
    Product p = new Product();
    p.setId(id);
    p.setTitle("Product");
    p.setCategory(category);
    p.setSupplier(supplier);
    p.setPrice(100);
    return p;
  }
}
