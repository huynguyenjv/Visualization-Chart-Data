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
public class DepartmentDTO {
  private UUID id;
  private String name;
  private String code;
  private String color;
  private String description;
  private LocalDateTime createdAt;
  private LocalDateTime updatedAt;
}
