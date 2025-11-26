package com.company.customernetwork.controller;

import com.company.customernetwork.dto.ApiResponse;
import com.company.customernetwork.dto.CustomerDTO;
import com.company.customernetwork.dto.DepartmentDTO;
import com.company.customernetwork.dto.DepartmentStatsDTO;
import com.company.customernetwork.service.CustomerService;
import com.company.customernetwork.service.DepartmentService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

/**
 * REST controller for department endpoints.
 */
@RestController
@RequestMapping("/api/departments")
@RequiredArgsConstructor
@Slf4j
public class DepartmentController {

  private final DepartmentService departmentService;
  private final CustomerService customerService;

  /**
   * Get all departments
   * GET /api/departments
   */
  @GetMapping
  public ResponseEntity<ApiResponse<List<DepartmentDTO>>> getAllDepartments() {
    log.info("Get all departments request received");
    List<DepartmentDTO> departments = departmentService.getAllDepartments();
    return ResponseEntity.ok(ApiResponse.success(departments));
  }

  /**
   * Get department by ID
   * GET /api/departments/{id}
   */
  @GetMapping("/{id}")
  public ResponseEntity<ApiResponse<DepartmentDTO>> getDepartmentById(@PathVariable UUID id) {
    log.info("Get department by id request received: {}", id);
    DepartmentDTO department = departmentService.getDepartmentById(id);
    return ResponseEntity.ok(ApiResponse.success(department));
  }

  /**
   * Get department statistics
   * GET /api/departments/{id}/statistics
   */
  @GetMapping("/{id}/statistics")
  public ResponseEntity<ApiResponse<DepartmentStatsDTO>> getDepartmentStatistics(@PathVariable UUID id) {
    log.info("Get department statistics request received for id: {}", id);
    DepartmentStatsDTO stats = departmentService.getDepartmentStatistics(id);
    return ResponseEntity.ok(ApiResponse.success(stats));
  }

  /**
   * Get customers by department
   * GET /api/departments/{id}/customers
   */
  @GetMapping("/{id}/customers")
  public ResponseEntity<ApiResponse<List<CustomerDTO>>> getCustomersByDepartment(@PathVariable UUID id) {
    log.info("Get customers by department request received for id: {}", id);
    List<CustomerDTO> customers = customerService.getCustomersByDepartment(id);
    return ResponseEntity.ok(ApiResponse.success(customers));
  }

  /**
   * Create department (Admin only)
   * POST /api/departments
   */
  @PostMapping
  @PreAuthorize("hasRole('ADMIN')")
  public ResponseEntity<ApiResponse<DepartmentDTO>> createDepartment(
      @RequestBody DepartmentDTO departmentDTO
  ) {
    log.info("Create department request received: {}", departmentDTO.getName());
    DepartmentDTO created = departmentService.createDepartment(departmentDTO);
    return ResponseEntity.ok(ApiResponse.success("Department created successfully", created));
  }

  /**
   * Update department (Admin only)
   * PUT /api/departments/{id}
   */
  @PutMapping("/{id}")
  @PreAuthorize("hasRole('ADMIN')")
  public ResponseEntity<ApiResponse<DepartmentDTO>> updateDepartment(
      @PathVariable UUID id,
      @RequestBody DepartmentDTO departmentDTO
  ) {
    log.info("Update department request received for id: {}", id);
    DepartmentDTO updated = departmentService.updateDepartment(id, departmentDTO);
    return ResponseEntity.ok(ApiResponse.success("Department updated successfully", updated));
  }
}
