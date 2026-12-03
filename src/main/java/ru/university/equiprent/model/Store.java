package ru.university.equiprent.model;
import jakarta.persistence.*; import lombok.*;
@Entity @Table(name="stores") @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Store { @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id; @Column(nullable=false) private String address; }
