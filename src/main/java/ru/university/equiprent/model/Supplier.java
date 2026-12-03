package ru.university.equiprent.model;
import jakarta.persistence.*; import lombok.*;
@Entity @Table(name="suppliers") @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Supplier { @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id; @Column(nullable=false) private String name; private String contactInfo; }
