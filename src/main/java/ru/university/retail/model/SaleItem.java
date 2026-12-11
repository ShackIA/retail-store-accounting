package ru.university.retail.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;

@Entity
@Table(name = "sale_items")
@Getter
@Setter
@NoArgsConstructor
public class SaleItem {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @JsonIgnore
  @ManyToOne(optional = false)
  private Sale sale;

  @ManyToOne(optional = false)
  private Product product;

  @Positive
  @Column(nullable = false)
  private int quantity;

  @PositiveOrZero
  @Column(nullable = false)
  private int priceAtSaleTime;
}
