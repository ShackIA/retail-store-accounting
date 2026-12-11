package ru.university.retail.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.*;
import lombok.*;

@Entity
@Table(name = "sales", indexes = @Index(name = "idx_sale_sold_at", columnList = "soldAt"))
@Getter
@Setter
@NoArgsConstructor
public class Sale {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @ManyToOne(optional = false)
  private Store store;

  @OneToMany(
      mappedBy = "sale",
      cascade = CascadeType.ALL,
      orphanRemoval = true,
      fetch = FetchType.EAGER)
  private List<SaleItem> items = new ArrayList<>();

  @Column(nullable = false)
  private LocalDateTime soldAt = LocalDateTime.now();

  @ManyToOne(optional = false)
  private User cashier;
}
