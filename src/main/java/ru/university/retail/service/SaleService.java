package ru.university.retail.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.university.retail.dto.SaleRequest;
import ru.university.retail.exception.NotFoundException;
import ru.university.retail.model.Inventory;
import ru.university.retail.model.Product;
import ru.university.retail.model.Sale;
import ru.university.retail.model.SaleItem;
import ru.university.retail.model.Store;
import ru.university.retail.model.User;
import ru.university.retail.repository.InventoryRepository;
import ru.university.retail.repository.ProductRepository;
import ru.university.retail.repository.SaleRepository;
import ru.university.retail.repository.StoreRepository;
import ru.university.retail.repository.UserRepository;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class SaleService {
  private final SaleRepository sales;
  private final InventoryRepository stock;
  private final ProductRepository products;
  private final StoreRepository stores;
  private final UserRepository users;
  private final StockAlertService alerts;

  @Value("${app.stock.low-threshold}")
  private int threshold;

  @Transactional
  public Sale create(SaleRequest request, Authentication authentication) {
    Store store = findStore(request.storeId());
    User cashier = users.findByUsername(authentication.getName()).orElseThrow();
    Sale sale = new Sale();
    sale.setStore(store);
    sale.setCashier(cashier);
    applyNewItems(sale, request.items(), store, Map.of());
    Sale saved = sales.save(sale);
    log.info(
        "Sale {} registered at store {} by {}",
        saved.getId(),
        store.getId(),
        cashier.getUsername());
    return saved;
  }

  @Transactional
  public Sale update(Long id, SaleRequest request) {
    Sale sale = get(id);
    Store oldStore = sale.getStore();
    Store newStore = findStore(request.storeId());
    Map<Long, Integer> previousQuantities = aggregate(sale.getItems());
    Map<Long, Integer> previousPrices = new HashMap<>();
    sale.getItems()
        .forEach(item -> previousPrices.put(item.getProduct().getId(), item.getPriceAtSaleTime()));

    restoreStock(oldStore, sale.getItems());
    applyNewItems(sale, request.items(), newStore, previousPrices);
    sale.setStore(newStore);
    Sale saved = sales.save(sale);
    log.info("Sale {} updated; restored prior quantities {}", id, previousQuantities);
    return saved;
  }

  @Transactional
  public void delete(Long id) {
    Sale sale = get(id);
    restoreStock(sale.getStore(), sale.getItems());
    sales.delete(sale);
    log.info("Sale {} deleted and stock restored", id);
  }

  public Page<Sale> list(
      Long storeId, LocalDate from, LocalDate to, int page, int size, String sort) {
    LocalDateTime fromTime = (from == null ? LocalDate.of(1970, 1, 1) : from).atStartOfDay();
    LocalDateTime toTime =
        (to == null ? LocalDate.now().plusDays(1) : to.plusDays(1)).atStartOfDay();
    if (!fromTime.isBefore(toTime))
      throw new IllegalArgumentException("from must be on or before to");

    String[] parts = sort.split(",", 2);
    String property = parts[0].trim();
    Sort.Direction direction = Sort.Direction.DESC;
    if (parts.length > 1) {
      try {
        direction = Sort.Direction.fromString(parts[1].trim());
      } catch (IllegalArgumentException ignored) {
        // Use the documented default for an unrecognized direction.
      }
    }
    Sort ordering =
        Set.of("soldAt", "id").contains(property)
            ? Sort.by(direction, property)
            : Sort.by(Sort.Direction.DESC, "soldAt");
    Pageable pageable =
        PageRequest.of(Math.max(0, page), Math.min(100, Math.max(1, size)), ordering);
    return sales.search(storeId, fromTime, toTime, pageable);
  }

  public Sale get(Long id) {
    return sales.findById(id).orElseThrow(() -> new NotFoundException("Sale not found"));
  }

  private void applyNewItems(
      Sale sale, List<SaleRequest.Line> requestedItems, Store store, Map<Long, Integer> oldPrices) {
    Map<Long, Integer> quantities = new HashMap<>();
    requestedItems.forEach(
        line -> quantities.merge(line.productId(), line.quantity(), Integer::sum));

    List<Long> productIds = quantities.keySet().stream().sorted().toList();
    Map<Long, Product> resolvedProducts = new HashMap<>();
    for (Long productId : productIds) {
      Product product =
          products
              .findById(productId)
              .orElseThrow(() -> new NotFoundException("Product " + productId + " not found"));
      resolvedProducts.put(productId, product);
      Inventory inventory = lockOrCreate(store, product);
      int requestedQuantity = quantities.get(productId);
      if (inventory.getQuantity() < requestedQuantity)
        throw new IllegalArgumentException(
            "Insufficient stock for product "
                + product.getTitle()
                + ": available "
                + inventory.getQuantity()
                + ", requested "
                + requestedQuantity);
      inventory.setQuantity(inventory.getQuantity() - requestedQuantity);
      if (inventory.getQuantity() <= threshold)
        alerts.low(
            productId, product.getTitle(), store.getId(), inventory.getQuantity(), threshold);
    }

    sale.getItems().clear();
    for (Long productId : productIds) {
      Product product = resolvedProducts.get(productId);
      SaleItem item = new SaleItem();
      item.setSale(sale);
      item.setProduct(product);
      item.setQuantity(quantities.get(productId));
      item.setPriceAtSaleTime(oldPrices.getOrDefault(productId, product.getPrice()));
      sale.getItems().add(item);
    }
  }

  private void restoreStock(Store store, List<SaleItem> items) {
    Map<Long, Integer> quantities = aggregate(items);
    List<Long> productIds = quantities.keySet().stream().sorted().toList();
    for (Long productId : productIds) {
      Product product =
          items.stream()
              .map(SaleItem::getProduct)
              .filter(itemProduct -> itemProduct.getId().equals(productId))
              .findFirst()
              .orElseThrow();
      Inventory inventory = lockOrCreate(store, product);
      inventory.setQuantity(inventory.getQuantity() + quantities.get(productId));
    }
  }

  private Inventory lockOrCreate(Store store, Product product) {
    Optional<Inventory> existing = stock.lockStock(store.getId(), product.getId());
    if (existing.isPresent()) return existing.get();
    Inventory inventory = new Inventory();
    inventory.setStore(store);
    inventory.setProduct(product);
    inventory.setQuantity(0);
    return stock.save(inventory);
  }

  private Map<Long, Integer> aggregate(List<SaleItem> items) {
    return items.stream()
        .collect(
            Collectors.toMap(
                item -> item.getProduct().getId(), SaleItem::getQuantity, Integer::sum));
  }

  private Store findStore(Long id) {
    return stores.findById(id).orElseThrow(() -> new NotFoundException("Store not found"));
  }
}
