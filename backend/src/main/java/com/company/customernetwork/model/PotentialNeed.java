package com.company.customernetwork.model;

import jakarta.persistence.*;
import lombok.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "potential_needs", uniqueConstraints = {
    @UniqueConstraint(columnNames = {"customer_id", "target_department_id"})
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EntityListeners(AuditingEntityListener.class)
public class PotentialNeed {

  @Id
  @GeneratedValue(strategy = GenerationType.UUID)
  private UUID id;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "customer_id", nullable = false)
  private Customer customer;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "target_department_id", nullable = false)
  private Department targetDepartment;

  @Enumerated(EnumType.STRING)
  @Column(length = 20)
  private Priority priority;

  @Column(columnDefinition = "TEXT")
  private String notes;

  @Enumerated(EnumType.STRING)
  @Column(length = 50)
  private Status status;

  @CreatedDate
  @Column(name = "created_at", nullable = false, updatable = false)
  private LocalDateTime createdAt;

  @LastModifiedDate
  @Column(name = "updated_at")
  private LocalDateTime updatedAt;

  public enum Priority {
    HIGH,
    MEDIUM,
    LOW
  }

  public enum Status {
    IDENTIFIED,
    CONTACTED,
    CONVERTED,
    REJECTED
  }
}
