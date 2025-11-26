package com.company.customernetwork.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NetworkDiagramDTO {
  private List<DepartmentNodeDTO> departments;
  private List<CustomerNodeDTO> customers;
  private List<ConnectionDTO> connections;
  
  @Data
  @Builder
  @NoArgsConstructor
  @AllArgsConstructor
  public static class DepartmentNodeDTO {
    private String id;
    private String name;
    private String code;
    private String color;
    private int customerCount;
    private double x;
    private double y;
  }
  
  @Data
  @Builder
  @NoArgsConstructor
  @AllArgsConstructor
  public static class CustomerNodeDTO {
    private String id;
    private String name;
    private String departmentId;
    private String departmentName;
    private String contactPerson;
    private String status;
    private String revenue;
    private double x;
    private double y;
  }
  
  @Data
  @Builder
  @NoArgsConstructor
  @AllArgsConstructor
  public static class ConnectionDTO {
    private String source; // customer id
    private String target; // department id
    private String type; // "belongs" or "cross-sell"
    private String priority; // For cross-sell: HIGH, MEDIUM, LOW
  }
}
