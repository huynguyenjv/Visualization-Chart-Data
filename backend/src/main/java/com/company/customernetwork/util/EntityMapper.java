package com.company.customernetwork.util;

import com.company.customernetwork.dto.*;
import com.company.customernetwork.model.*;
import org.springframework.stereotype.Component;

import java.util.stream.Collectors;

/**
 * Utility class for mapping between entities and DTOs.
 */
@Component
public class EntityMapper {

  public DepartmentDTO toDepartmentDTO(Department department) {
    if (department == null) return null;
    
    return DepartmentDTO.builder()
        .id(department.getId())
        .name(department.getName())
        .code(department.getCode())
        .color(department.getColor())
        .description(department.getDescription())
        .createdAt(department.getCreatedAt())
        .updatedAt(department.getUpdatedAt())
        .build();
  }

  public UserDTO toUserDTO(User user) {
    if (user == null) return null;
    
    return UserDTO.builder()
        .id(user.getId())
        .username(user.getUsername())
        .email(user.getEmail())
        .fullName(user.getFullName())
        .departmentId(user.getDepartment() != null ? user.getDepartment().getId() : null)
        .departmentName(user.getDepartment() != null ? user.getDepartment().getName() : null)
        .departmentCode(user.getDepartment() != null ? user.getDepartment().getCode() : null)
        .role(user.getRole().name())
        .isActive(user.getIsActive())
        .createdAt(user.getCreatedAt())
        .updatedAt(user.getUpdatedAt())
        .build();
  }

  public CustomerDTO toCustomerDTO(Customer customer) {
    if (customer == null) return null;
    
    return CustomerDTO.builder()
        .id(customer.getId())
        .departmentId(customer.getDepartment().getId())
        .departmentName(customer.getDepartment().getName())
        .departmentCode(customer.getDepartment().getCode())
        .departmentColor(customer.getDepartment().getColor())
        .name(customer.getName())
        .contactPerson(customer.getContactPerson())
        .phone(customer.getPhone())
        .email(customer.getEmail())
        .address(customer.getAddress())
        .productsUsed(customer.getProductsUsed())
        .status(customer.getStatus().name())
        .revenue(customer.getRevenue())
        .notes(customer.getNotes())
        .createdAt(customer.getCreatedAt())
        .updatedAt(customer.getUpdatedAt())
        .createdBy(customer.getCreatedBy())
        .updatedBy(customer.getUpdatedBy())
        .build();
  }

  public CustomerDetailDTO toCustomerDetailDTO(Customer customer) {
    if (customer == null) return null;
    
    return CustomerDetailDTO.builder()
        .id(customer.getId())
        .departmentId(customer.getDepartment().getId())
        .departmentName(customer.getDepartment().getName())
        .departmentCode(customer.getDepartment().getCode())
        .departmentColor(customer.getDepartment().getColor())
        .name(customer.getName())
        .contactPerson(customer.getContactPerson())
        .phone(customer.getPhone())
        .email(customer.getEmail())
        .address(customer.getAddress())
        .productsUsed(customer.getProductsUsed())
        .status(customer.getStatus().name())
        .revenue(customer.getRevenue())
        .notes(customer.getNotes())
        .createdAt(customer.getCreatedAt())
        .updatedAt(customer.getUpdatedAt())
        .createdBy(customer.getCreatedBy())
        .updatedBy(customer.getUpdatedBy())
        .potentialNeeds(customer.getPotentialNeeds() != null ? 
            customer.getPotentialNeeds().stream()
                .map(this::toPotentialNeedDTO)
                .collect(Collectors.toList()) : null)
        .build();
  }

  public PotentialNeedDTO toPotentialNeedDTO(PotentialNeed potentialNeed) {
    if (potentialNeed == null) return null;
    
    return PotentialNeedDTO.builder()
        .id(potentialNeed.getId())
        .customerId(potentialNeed.getCustomer().getId())
        .customerName(potentialNeed.getCustomer().getName())
        .targetDepartmentId(potentialNeed.getTargetDepartment().getId())
        .targetDepartmentName(potentialNeed.getTargetDepartment().getName())
        .targetDepartmentCode(potentialNeed.getTargetDepartment().getCode())
        .targetDepartmentColor(potentialNeed.getTargetDepartment().getColor())
        .priority(potentialNeed.getPriority() != null ? potentialNeed.getPriority().name() : null)
        .notes(potentialNeed.getNotes())
        .status(potentialNeed.getStatus() != null ? potentialNeed.getStatus().name() : null)
        .createdAt(potentialNeed.getCreatedAt())
        .updatedAt(potentialNeed.getUpdatedAt())
        .build();
  }
}
