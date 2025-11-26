package com.company.customernetwork.controller;

import com.company.customernetwork.dto.*;
import com.company.customernetwork.service.CustomerService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

/**
 * REST controller for customer endpoints.
 */
@RestController
@RequestMapping("/api/customers")
@RequiredArgsConstructor
@Slf4j
public class CustomerController {

  private final CustomerService customerService;

  /**
   * Get all customers with pagination and filtering
   * GET /api/customers
   */
  @GetMapping
  public ResponseEntity<ApiResponse<Page<CustomerDTO>>> getAllCustomers(
      @RequestParam(required = false) String search,
      @RequestParam(required = false) UUID departmentId,
      @RequestParam(required = false) String status,
      @RequestParam(defaultValue = "0") int page,
      @RequestParam(defaultValue = "10") int size,
      @RequestParam(defaultValue = "name") String sort
  ) {
    log.info("Get all customers request - search: {}, departmentId: {}, status: {}, page: {}, size: {}",
        search, departmentId, status, page, size);

    Pageable pageable = PageRequest.of(page, size, Sort.by(sort));
    Page<CustomerDTO> customers = customerService.getAllCustomers(search, departmentId, status, pageable);
    
    return ResponseEntity.ok(ApiResponse.success(customers));
  }

  /**
   * Get customer by ID with details
   * GET /api/customers/{id}
   */
  @GetMapping("/{id}")
  public ResponseEntity<ApiResponse<CustomerDetailDTO>> getCustomerById(@PathVariable UUID id) {
    log.info("Get customer by id request: {}", id);
    CustomerDetailDTO customer = customerService.getCustomerById(id);
    return ResponseEntity.ok(ApiResponse.success(customer));
  }

  /**
   * Create new customer
   * POST /api/customers
   */
  @PostMapping
  public ResponseEntity<ApiResponse<CustomerDTO>> createCustomer(
      @Valid @RequestBody CustomerCreateDTO createDTO
  ) {
    log.info("Create customer request: {}", createDTO.getName());
    CustomerDTO created = customerService.createCustomer(createDTO);
    return ResponseEntity.ok(ApiResponse.success("Customer created successfully", created));
  }

  /**
   * Update customer
   * PUT /api/customers/{id}
   */
  @PutMapping("/{id}")
  public ResponseEntity<ApiResponse<CustomerDTO>> updateCustomer(
      @PathVariable UUID id,
      @Valid @RequestBody CustomerUpdateDTO updateDTO
  ) {
    log.info("Update customer request for id: {}", id);
    CustomerDTO updated = customerService.updateCustomer(id, updateDTO);
    return ResponseEntity.ok(ApiResponse.success("Customer updated successfully", updated));
  }

  /**
   * Delete customer
   * DELETE /api/customers/{id}
   */
  @DeleteMapping("/{id}")
  public ResponseEntity<ApiResponse<Void>> deleteCustomer(@PathVariable UUID id) {
    log.info("Delete customer request for id: {}", id);
    customerService.deleteCustomer(id);
    return ResponseEntity.ok(ApiResponse.success("Customer deleted successfully", null));
  }

  /**
   * Get cross-sell opportunities for a customer
   * GET /api/customers/{id}/cross-sell-opportunities
   */
  @GetMapping("/{id}/cross-sell-opportunities")
  public ResponseEntity<ApiResponse<List<DepartmentDTO>>> getCrossSellOpportunities(@PathVariable UUID id) {
    log.info("Get cross-sell opportunities request for customer: {}", id);
    List<DepartmentDTO> opportunities = customerService.getCrossSellOpportunities(id);
    return ResponseEntity.ok(ApiResponse.success(opportunities));
  }
}
