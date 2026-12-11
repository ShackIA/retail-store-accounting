package ru.university.retail.service;

import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.university.retail.exception.NotFoundException;
import ru.university.retail.model.Category;
import ru.university.retail.model.Store;
import ru.university.retail.model.Supplier;
import ru.university.retail.repository.CategoryRepository;
import ru.university.retail.repository.StoreRepository;
import ru.university.retail.repository.SupplierRepository;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ReferenceDataService {
  private final CategoryRepository categories;
  private final SupplierRepository suppliers;
  private final StoreRepository stores;

  public List<Category> categories() {
    return categories.findAll();
  }

  public Category category(Long id) {
    return categories
        .findById(id)
        .orElseThrow(() -> new NotFoundException("Category " + id + " not found"));
  }

  @Transactional
  public Category createCategory(Category category) {
    category.setId(null);
    return categories.save(category);
  }

  @Transactional
  public Category updateCategory(Long id, Category category) {
    this.category(id);
    category.setId(id);
    return categories.save(category);
  }

  @Transactional
  public void deleteCategory(Long id) {
    categories.delete(category(id));
  }

  public List<Supplier> suppliers() {
    return suppliers.findAll();
  }

  public Supplier supplier(Long id) {
    return suppliers
        .findById(id)
        .orElseThrow(() -> new NotFoundException("Supplier " + id + " not found"));
  }

  @Transactional
  public Supplier createSupplier(Supplier supplier) {
    supplier.setId(null);
    return suppliers.save(supplier);
  }

  @Transactional
  public Supplier updateSupplier(Long id, Supplier supplier) {
    this.supplier(id);
    supplier.setId(id);
    return suppliers.save(supplier);
  }

  @Transactional
  public void deleteSupplier(Long id) {
    suppliers.delete(supplier(id));
  }

  public List<Store> stores() {
    return stores.findAll();
  }

  public Store store(Long id) {
    return stores
        .findById(id)
        .orElseThrow(() -> new NotFoundException("Store " + id + " not found"));
  }

  @Transactional
  public Store createStore(Store store) {
    store.setId(null);
    return stores.save(store);
  }

  @Transactional
  public Store updateStore(Long id, Store store) {
    this.store(id);
    store.setId(id);
    return stores.save(store);
  }

  @Transactional
  public void deleteStore(Long id) {
    stores.delete(store(id));
  }
}
