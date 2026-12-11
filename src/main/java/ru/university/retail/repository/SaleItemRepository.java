package ru.university.retail.repository;

import java.time.LocalDateTime;
import java.util.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import ru.university.retail.model.SaleItem;

public interface SaleItemRepository extends JpaRepository<SaleItem, Long> {
  @Query(
      "select i.product.id, i.product.title, sum(i.quantity), sum(i.quantity*i.priceAtSaleTime)"
          + " from SaleItem i where i.sale.soldAt>=:from and i.sale.soldAt<:to group by"
          + " i.product.id,i.product.title order by sum(i.quantity*i.priceAtSaleTime) desc")
  List<Object[]> top(@Param("from") LocalDateTime from, @Param("to") LocalDateTime to);

  @Query(
      "select i.product.id, i.product.title, sum(i.quantity*i.priceAtSaleTime) from SaleItem i"
          + " where i.sale.soldAt>=:from and i.sale.soldAt<:to group by"
          + " i.product.id,i.product.title order by sum(i.quantity*i.priceAtSaleTime) desc")
  List<Object[]> abc(@Param("from") LocalDateTime from, @Param("to") LocalDateTime to);

  @Query(
      "select coalesce(sum(i.quantity),0) from SaleItem i where i.product.id=:pid and"
          + " i.sale.soldAt>=:from")
  long soldSince(@Param("pid") Long pid, @Param("from") LocalDateTime from);
}
