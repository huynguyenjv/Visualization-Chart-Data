package com.company.customernetwork.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DepartmentStatsDTO {
  private UUID departmentId;
  private String departmentName;
  private String departmentCode;
  private String departmentColor;
  private long totalCustomers;
  private long activeCustomers;
  private long inactiveCustomers;
  private long prospectCustomers;
  private long crossSellOpportunities;
  private String totalRevenue; // Aggregated as string for flexibility
}
