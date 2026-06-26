package com.ezcart.domain;

import jakarta.persistence.*;
import lombok.*;
import java.time.Instant;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(name = "users")
public class User {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;
  @Column(unique = true, nullable = false)
  private String username;
  @Column(nullable = false)
  private String password;
  @Column(unique = true)
  private String email;
  private String firstName;
  private String lastName;
  private String telephone;
  @Builder.Default
  @Enumerated(EnumType.STRING)
  private Role role = Role.CUSTOMER;

  @Builder.Default
  @Column(nullable = false)
  private Instant createdAt = Instant.now();

  private Instant modifiedAt;

  @PrePersist
  public void onCreate() {
    Instant now = Instant.now();
    if (createdAt == null) {
      createdAt = now;
    }
    modifiedAt = now;
  }

  @PreUpdate
  public void onUpdate() {
    modifiedAt = Instant.now();
  }
}
