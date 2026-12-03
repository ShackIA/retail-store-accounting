package ru.university.equiprent.model;
import java.math.BigDecimal; import jakarta.persistence.*; import com.fasterxml.jackson.annotation.JsonIgnore; import lombok.*;
@Entity @Table(name="sale_items") @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class SaleItem { @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id; @ManyToOne(fetch=FetchType.EAGER) @JoinColumn(name="sale_id",nullable=false) @JsonIgnore private Sale sale; @ManyToOne(fetch=FetchType.EAGER) @JoinColumn(name="product_id",nullable=false) private Product product; @Column(nullable=false) private int quantity; @Column(nullable=false,precision=12,scale=2) private BigDecimal priceAtSaleTime; }
