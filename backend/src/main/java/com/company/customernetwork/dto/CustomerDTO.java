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
public class CustomerDTO {
  private UUID id;
  private UUID departmentId;
  private String departmentName;
  private String departmentCode;
  private String departmentColor;
  private String name;
  private String contactPerson;
  private String phone;
  private String email;
  private String address;
  private String productsUsed;
  private String status;
  private String revenue;
  private String notes;
  private LocalDateTime createdAt;
  private LocalDateTime updatedAt;
  private String createdBy;
  private String updatedBy;
}
