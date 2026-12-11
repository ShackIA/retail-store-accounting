package ru.university.retail.service;

import java.time.LocalDate;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;
import ru.university.retail.dto.StockRequest;
import ru.university.retail.exception.NotFoundException;
import ru.university.retail.model.Inventory;
import ru.university.retail.repository.InventoryRepository;
import ru.university.retail.repository.ProductRepository;
import ru.university.retail.repository.StoreRepository;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class InventoryService {
  private final InventoryRepository inventory;
  private final ProductRepository products;
  private final StoreRepository stores;
  private final StockAlertService alerts;

  @Value("${app.stock.low-threshold}")
  private int threshold;

  public List<Inventory> list(Long storeId, Long productId) {
    if (storeId != null) return inventory.findByStoreId(storeId);
    if (productId != null) return inventory.findByProductId(productId);
    return inventory.findAll();
  }

  @Transactional
  public Inventory set(StockRequest request) {
    var product =
        products
            .findById(request.productId())
            .orElseThrow(() -> new NotFoundException("Product not found"));
    var store =
        stores
            .findById(request.storeId())
            .orElseThrow(() -> new NotFoundException("Store not found"));
    var row =
        inventory
            .findByStoreIdAndProductId(store.getId(), product.getId())
            .orElseGet(Inventory::new);
    boolean restocked = request.quantity() > row.getQuantity();
    row.setProduct(product);
    row.setStore(store);
    row.setQuantity(request.quantity());
    Inventory saved = inventory.save(row);
    if (restocked) {
      product.setLastRestockedAt(LocalDate.now());
      products.save(product);
    }
    if (saved.getQuantity() <= threshold)
      alerts.low(
          product.getId(), product.getTitle(), store.getId(), saved.getQuantity(), threshold);
    log.info(
        "Stock set product={} store={} qty={}",
        product.getId(),
        store.getId(),
        saved.getQuantity());
    return saved;
  }

  @Transactional
  public void delete(Long storeId, Long productId) {
    var row =
        inventory
            .findByStoreIdAndProductId(storeId, productId)
            .orElseThrow(() -> new NotFoundException("Stock record not found"));
    inventory.delete(row);
  }

  public SseEmitter subscribeToAlerts() {
    return alerts.subscribe();
  }
}
