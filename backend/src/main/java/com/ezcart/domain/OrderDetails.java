package com.ezcart.domain;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(name = "orders")
public class OrderDetails {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;
  @ManyToOne(optional = false)
  private User user;
  @Column(nullable = false)
  private BigDecimal total;

  @Builder.Default
  @Enumerated(EnumType.STRING)
  private OrderStatus status = OrderStatus.PLACED;

  @Builder.Default
  @Enumerated(EnumType.STRING)
  private PaymentStatus paymentStatus = PaymentStatus.UNPAID;

  @Column(name = "razorpay_order_id", unique = true)
  private String razorpayOrderId;

  @Builder.Default
  @Column(nullable = false)
  private Instant createdAt = Instant.now();
  @Builder.Default
  @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true)
  private List<OrderItem> items = new ArrayList<>();

  @PrePersist
  public void onCreate() {
    if (createdAt == null) {
      createdAt = Instant.now();
    }
  }
}
