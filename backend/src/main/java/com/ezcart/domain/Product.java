package com.ezcart.domain;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.Instant;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(name = "products")
public class Product {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;
  @Column(nullable = false)
  private String name;
  @ManyToOne(optional = false)
  private ProductCategory category;
  @OneToOne(cascade = CascadeType.ALL, optional = false)
  private ProductInventory inventory;
  @Column(nullable = false)
  private BigDecimal price;

  @Builder.Default
  private Instant createdAt = Instant.now();
  private Instant deletedAt;
}
