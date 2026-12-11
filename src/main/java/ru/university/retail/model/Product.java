package ru.university.retail.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.time.LocalDate;
import lombok.*;

@Entity
@Table(name = "products", indexes = @Index(name = "idx_product_title", columnList = "title"))
@Getter
@Setter
@NoArgsConstructor
public class Product {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @NotBlank
  @Column(nullable = false)
  private String title;

  @ManyToOne(optional = false)
  @JoinColumn(nullable = false)
  private Category category;

  @ManyToOne(optional = false)
  @JoinColumn(nullable = false)
  private Supplier supplier;

  @PositiveOrZero
  @Column(nullable = false)
  private int price;

  @Transient private int stockQuantity;
  private LocalDate lastRestockedAt;
}
