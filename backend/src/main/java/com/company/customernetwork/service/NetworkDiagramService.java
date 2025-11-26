package com.company.customernetwork.service;

import com.company.customernetwork.dto.NetworkDiagramDTO;
import com.company.customernetwork.model.Customer;
import com.company.customernetwork.model.Department;
import com.company.customernetwork.model.PotentialNeed;
import com.company.customernetwork.model.User;
import com.company.customernetwork.repository.CustomerRepository;
import com.company.customernetwork.repository.DepartmentRepository;
import com.company.customernetwork.repository.PotentialNeedRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Service for generating network diagram visualization data.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class NetworkDiagramService {

  private final DepartmentRepository departmentRepository;
  private final CustomerRepository customerRepository;
  private final PotentialNeedRepository potentialNeedRepository;

  /**
   * Get network diagram data for visualization
   */
  @Transactional(readOnly = true)
  public NetworkDiagramDTO getNetworkDiagramData(UUID departmentFilter) {
    log.info("Generating network diagram data with department filter: {}", departmentFilter);

    User currentUser = getCurrentUser();
    List<Department> departments;
    List<Customer> customers;

    // Apply user-based filters
    if (departmentFilter != null) {
      // Filter by specific department
      departments = departmentRepository.findById(departmentFilter)
          .map(List::of)
          .orElse(List.of());
      customers = customerRepository.findByDepartmentId(departmentFilter);
    } else if (currentUser.getRole() != User.UserRole.ADMIN && currentUser.getDepartment() != null) {
      // Non-admin users see only their department
      departments = List.of(currentUser.getDepartment());
      customers = customerRepository.findByDepartmentId(currentUser.getDepartment().getId());
    } else {
      // Admin sees all
      departments = departmentRepository.findAll();
      customers = customerRepository.findAll();
    }

    // Generate department nodes
    List<NetworkDiagramDTO.DepartmentNodeDTO> departmentNodes = new ArrayList<>();
    int deptCount = departments.size();
    double radius = 300.0; // Radius for circular layout
    
    for (int i = 0; i < deptCount; i++) {
      Department dept = departments.get(i);
      
      // Calculate position in a circle
      double angle = (2 * Math.PI * i) / deptCount;
      double x = 500 + radius * Math.cos(angle); // Center at (500, 500)
      double y = 500 + radius * Math.sin(angle);
      
      long customerCount = customers.stream()
          .filter(c -> c.getDepartment().getId().equals(dept.getId()))
          .count();

      departmentNodes.add(NetworkDiagramDTO.DepartmentNodeDTO.builder()
          .id(dept.getId().toString())
          .name(dept.getName())
          .code(dept.getCode())
          .color(dept.getColor())
          .customerCount((int) customerCount)
          .x(x)
          .y(y)
          .build());
    }

    // Generate customer nodes
    List<NetworkDiagramDTO.CustomerNodeDTO> customerNodes = new ArrayList<>();
    
    for (Customer customer : customers) {
      // Find department position
      Department dept = customer.getDepartment();
      NetworkDiagramDTO.DepartmentNodeDTO deptNode = departmentNodes.stream()
          .filter(d -> d.getId().equals(dept.getId().toString()))
          .findFirst()
          .orElse(null);

      if (deptNode != null) {
        // Position customers around their department
        List<Customer> deptCustomers = customers.stream()
            .filter(c -> c.getDepartment().getId().equals(dept.getId()))
            .collect(Collectors.toList());
        
        int customerIndex = deptCustomers.indexOf(customer);
        int totalCustomers = deptCustomers.size();
        
        // Position in a small circle around department
        double smallRadius = 80.0;
        double angle = (2 * Math.PI * customerIndex) / Math.max(totalCustomers, 1);
        double x = deptNode.getX() + smallRadius * Math.cos(angle);
        double y = deptNode.getY() + smallRadius * Math.sin(angle);

        customerNodes.add(NetworkDiagramDTO.CustomerNodeDTO.builder()
            .id(customer.getId().toString())
            .name(customer.getName())
            .departmentId(dept.getId().toString())
            .departmentName(dept.getName())
            .contactPerson(customer.getContactPerson())
            .status(customer.getStatus().name())
            .revenue(customer.getRevenue())
            .x(x)
            .y(y)
            .build());
      }
    }

    // Generate connections
    List<NetworkDiagramDTO.ConnectionDTO> connections = new ArrayList<>();

    // Add "belongs to" connections (customer to their department)
    for (NetworkDiagramDTO.CustomerNodeDTO customer : customerNodes) {
      connections.add(NetworkDiagramDTO.ConnectionDTO.builder()
          .source(customer.getId())
          .target(customer.getDepartmentId())
          .type("belongs")
          .build());
    }

    // Add cross-sell connections
    List<PotentialNeed> allPotentialNeeds = potentialNeedRepository.findAll();
    for (PotentialNeed need : allPotentialNeeds) {
      // Check if customer and target department are in our filtered view
      boolean customerInView = customerNodes.stream()
          .anyMatch(c -> c.getId().equals(need.getCustomer().getId().toString()));
      boolean departmentInView = departmentNodes.stream()
          .anyMatch(d -> d.getId().equals(need.getTargetDepartment().getId().toString()));

      if (customerInView && departmentInView &&
          (need.getStatus() == PotentialNeed.Status.IDENTIFIED || 
           need.getStatus() == PotentialNeed.Status.CONTACTED)) {
        
        connections.add(NetworkDiagramDTO.ConnectionDTO.builder()
            .source(need.getCustomer().getId().toString())
            .target(need.getTargetDepartment().getId().toString())
            .type("cross-sell")
            .priority(need.getPriority() != null ? need.getPriority().name() : "MEDIUM")
            .build());
      }
    }

    log.info("Generated network diagram with {} departments, {} customers, {} connections",
        departmentNodes.size(), customerNodes.size(), connections.size());

    return NetworkDiagramDTO.builder()
        .departments(departmentNodes)
        .customers(customerNodes)
        .connections(connections)
        .build();
  }

  /**
   * Get current authenticated user
   */
  private User getCurrentUser() {
    Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
    return (User) authentication.getPrincipal();
  }
}
