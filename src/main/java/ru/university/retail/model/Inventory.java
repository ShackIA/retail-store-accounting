package ru.university.retail.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;

@Entity
@Table(
    name = "inventory",
    uniqueConstraints = @UniqueConstraint(columnNames = {"store_id", "product_id"}))
@Getter
@Setter
@NoArgsConstructor
public class Inventory {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @ManyToOne(optional = false)
  @JoinColumn(nullable = false)
  private Store store;

  @ManyToOne(optional = false)
  @JoinColumn(nullable = false)
  private Product product;

  @Min(0)
  @Column(nullable = false)
  private int quantity;
}
