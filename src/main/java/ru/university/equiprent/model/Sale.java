package ru.university.equiprent.model;

import java.math.BigDecimal;
import java.time.LocalDateTime; 
import java.util.*; 
import jakarta.persistence.*; 
import com.fasterxml.jackson.annotation.JsonIgnore; 
import lombok.*;

@Entity 
@Table(name="sales") 
@Getter 
@Setter 
@NoArgsConstructor 
@AllArgsConstructor 
@Builder
public class Sale { 
    @Id 
    @GeneratedValue(strategy=GenerationType.IDENTITY) 
    private Long id; 
    
    @ManyToOne(fetch=FetchType.EAGER) 
    @JoinColumn(name="store_id",nullable=false) 
    private Store store; 
    @OneToMany(mappedBy="sale",cascade=CascadeType.ALL,orphanRemoval=true,fetch=FetchType.EAGER) 
    @Builder.Default 
    private List<SaleItem> items=new ArrayList<>(); 
    @Column(nullable=false) 
    private LocalDateTime soldAt; 
    @ManyToOne(fetch=FetchType.EAGER) 
    @JoinColumn(name="cashier_id",nullable=false) 
    private User cashier; 
    @Column(nullable=false,precision=14,scale=2) 
    private BigDecimal totalRevenue; 
    public void addItem(SaleItem item){items.add(item);item.setSale(this);} }
