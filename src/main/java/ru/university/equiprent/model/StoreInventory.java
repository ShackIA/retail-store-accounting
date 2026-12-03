package ru.university.equiprent.model;
import jakarta.persistence.*; import lombok.*;
@Entity @Table(name="store_inventory",uniqueConstraints=@UniqueConstraint(columnNames={"store_id","product_id"})) @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class StoreInventory { @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id; @ManyToOne(fetch=FetchType.EAGER) @JoinColumn(name="store_id",nullable=false) private Store store; @ManyToOne(fetch=FetchType.EAGER) @JoinColumn(name="product_id",nullable=false) private Product product; @Column(nullable=false) private int quantity; }
