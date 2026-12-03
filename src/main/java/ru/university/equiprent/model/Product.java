package ru.university.equiprent.model;
import java.math.BigDecimal; import java.time.LocalDate; import jakarta.persistence.*; import lombok.*;
@Entity @Table(name="products") @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Product { @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id; @Column(nullable=false) private String title; @ManyToOne(fetch=FetchType.EAGER) @JoinColumn(name="category_id",nullable=false) private Category category; @ManyToOne(fetch=FetchType.EAGER) @JoinColumn(name="supplier_id",nullable=false) private Supplier supplier; @Column(nullable=false,precision=12,scale=2) private BigDecimal price; @Column(nullable=false) private int stockQuantity; private LocalDate lastRestockedAt; }
