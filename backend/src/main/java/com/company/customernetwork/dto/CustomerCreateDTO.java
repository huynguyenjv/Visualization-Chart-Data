package com.company.customernetwork.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CustomerCreateDTO {
  
  @NotNull(message = "Department ID is required")
  private UUID departmentId;
  
  @NotBlank(message = "Customer name is required")
  private String name;
  
  private String contactPerson;
  
  private String phone;
  
  @Email(message = "Invalid email format")
  private String email;
  
  private String address;
  
  private String productsUsed;
  
  private String status; // ACTIVE, INACTIVE, PROSPECT
  
  private String revenue;
  
  private String notes;
  
  // List of department IDs for potential cross-sell opportunities
  private List<UUID> potentialNeedDepartments;
}
