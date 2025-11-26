package com.company.customernetwork.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PotentialNeedDTO {
  private UUID id;
  private UUID customerId;
  private String customerName;
  private UUID targetDepartmentId;
  private String targetDepartmentName;
  private String targetDepartmentCode;
  private String targetDepartmentColor;
  private String priority; // HIGH, MEDIUM, LOW
  private String notes;
  private String status; // IDENTIFIED, CONTACTED, CONVERTED, REJECTED
  private LocalDateTime createdAt;
  private LocalDateTime updatedAt;
}
