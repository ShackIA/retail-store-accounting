package ru.university.retail.repository;

import java.time.LocalDateTime;
import java.util.*;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import ru.university.retail.model.Sale;

public interface SaleRepository extends JpaRepository<Sale, Long> {
  @Query(
      "select s from Sale s where (:store is null or s.store.id=:store) and s.soldAt>=:from and"
          + " s.soldAt<:to")
  Page<Sale> search(
      @Param("store") Long store,
      @Param("from") LocalDateTime from,
      @Param("to") LocalDateTime to,
      Pageable pageable);
}
