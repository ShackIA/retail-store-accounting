package ru.university.retail.repository;

import jakarta.persistence.LockModeType;
import java.util.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import ru.university.retail.model.Inventory;

public interface InventoryRepository extends JpaRepository<Inventory, Long> {
  @Lock(LockModeType.PESSIMISTIC_WRITE)
  @Query("select i from Inventory i where i.store.id=:s and i.product.id=:p")
  Optional<Inventory> lockStock(@Param("s") Long storeId, @Param("p") Long productId);

  Optional<Inventory> findByStoreIdAndProductId(Long storeId, Long productId);

  List<Inventory> findByStoreId(Long storeId);

  List<Inventory> findByProductId(Long productId);

  @Query("select coalesce(sum(i.quantity),0) from Inventory i where i.product.id=:id")
  long totalForProduct(@Param("id") Long id);
}
