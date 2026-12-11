package ru.university.retail.service;

import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.university.retail.exception.NotFoundException;
import ru.university.retail.model.Product;
import ru.university.retail.repository.CategoryRepository;
import ru.university.retail.repository.InventoryRepository;
import ru.university.retail.repository.ProductRepository;
import ru.university.retail.repository.SupplierRepository;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ProductService {
  private final ProductRepository products;
  private final InventoryRepository inventory;
  private final CategoryRepository categories;
  private final SupplierRepository suppliers;

  @Value("${app.stock.low-threshold}")
  private int threshold;

  public List<Product> list(Long category, Long supplier, String search, boolean lowStock) {
    return products
        .search(
            category,
            supplier,
            (search == null || search.isBlank()) ? "" : search,
            false,
            threshold)
        .stream()
        .filter(product -> !lowStock || inventory.totalForProduct(product.getId()) <= threshold)
        .map(this::attachStock)
        .toList();
  }

  public Product get(Long id) {
    return attachStock(
        products
            .findById(id)
            .orElseThrow(() -> new NotFoundException("Product " + id + " not found")));
  }

  @Transactional
  public Product create(Product product) {
    product.setId(null);
    product.setCategory(
        categories
            .findById(product.getCategory().getId())
            .orElseThrow(() -> new NotFoundException("Category not found")));
    product.setSupplier(
        suppliers
            .findById(product.getSupplier().getId())
            .orElseThrow(() -> new NotFoundException("Supplier not found")));
    return attachStock(products.save(product));
  }

  @Transactional
  public Product update(Long id, Product product) {
    get(id);
    product.setId(id);
    product.setCategory(
        categories
            .findById(product.getCategory().getId())
            .orElseThrow(() -> new NotFoundException("Category not found")));
    product.setSupplier(
        suppliers
            .findById(product.getSupplier().getId())
            .orElseThrow(() -> new NotFoundException("Supplier not found")));
    return attachStock(products.save(product));
  }

  @Transactional
  public void delete(Long id) {
    Product product =
        products.findById(id).orElseThrow(() -> new NotFoundException("Product not found"));
    products.delete(product);
  }

  private Product attachStock(Product product) {
    product.setStockQuantity(Math.toIntExact(inventory.totalForProduct(product.getId())));
    return product;
  }
}
