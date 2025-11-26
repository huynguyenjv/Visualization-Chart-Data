package com.company.customernetwork.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import lombok.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "customers")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EntityListeners(AuditingEntityListener.class)
public class Customer {

  @Id
  @GeneratedValue(strategy = GenerationType.UUID)
  private UUID id;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "department_id", nullable = false)
  private Department department;

  @Column(nullable = false, length = 200)
  private String name;

  @Column(name = "contact_person", length = 200)
  private String contactPerson;

  @Column(length = 20)
  private String phone;

  @Email
  @Column(length = 100)
  private String email;

  @Column(columnDefinition = "TEXT")
  private String address;

  @Column(name = "products_used", columnDefinition = "TEXT")
  private String productsUsed;

  @Builder.Default
  @Enumerated(EnumType.STRING)
  @Column(length = 50)
  private CustomerStatus status = CustomerStatus.ACTIVE;

  @Column(length = 50)
  private String revenue;

  @Column(columnDefinition = "TEXT")
  private String notes;

  @CreatedDate
  @Column(name = "created_at", nullable = false, updatable = false)
  private LocalDateTime createdAt;

  @LastModifiedDate
  @Column(name = "updated_at")
  private LocalDateTime updatedAt;

  @Column(name = "created_by", length = 100)
  private String createdBy;

  @Column(name = "updated_by", length = 100)
  private String updatedBy;

  @OneToMany(mappedBy = "customer", cascade = CascadeType.ALL, orphanRemoval = true)
  private List<PotentialNeed> potentialNeeds;

  public enum CustomerStatus {
    ACTIVE,
    INACTIVE,
    PROSPECT
  }
}
