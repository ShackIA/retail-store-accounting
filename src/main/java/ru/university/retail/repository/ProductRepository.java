package ru.university.retail.repository;

import java.util.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import ru.university.retail.model.Product;

public interface ProductRepository extends JpaRepository<Product, Long> {
  @Query(
      "select p from Product p where (:category is null or p.category.id=:category) and (:supplier"
          + " is null or p.supplier.id=:supplier) and (:q is null or lower(p.title) like"
          + " lower(concat('%',:q,'%'))) and (:low=false or exists (select i.id from Inventory i"
          + " where i.product=p and i.quantity<=:threshold))")
  List<Product> search(
      @Param("category") Long category,
      @Param("supplier") Long supplier,
      @Param("q") String q,
      @Param("low") boolean low,
      @Param("threshold") int threshold);
}
