package com.company.customernetwork.controller;

import com.company.customernetwork.dto.ApiResponse;
import com.company.customernetwork.dto.PotentialNeedDTO;
import com.company.customernetwork.service.PotentialNeedService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

/**
 * REST controller for potential needs (cross-sell opportunities) endpoints.
 */
@RestController
@RequestMapping("/api/potential-needs")
@RequiredArgsConstructor
@Slf4j
public class PotentialNeedController {

  private final PotentialNeedService potentialNeedService;

  /**
   * Get all potential needs for a customer
   * GET /api/potential-needs/customer/{customerId}
   */
  @GetMapping("/customer/{customerId}")
  public ResponseEntity<ApiResponse<List<PotentialNeedDTO>>> getPotentialNeedsByCustomer(
      @PathVariable UUID customerId
  ) {
    log.info("Get potential needs by customer request: {}", customerId);
    List<PotentialNeedDTO> potentialNeeds = potentialNeedService.getPotentialNeedsByCustomer(customerId);
    return ResponseEntity.ok(ApiResponse.success(potentialNeeds));
  }

  /**
   * Get all potential needs for a target department
   * GET /api/potential-needs/department/{departmentId}
   */
  @GetMapping("/department/{departmentId}")
  public ResponseEntity<ApiResponse<List<PotentialNeedDTO>>> getPotentialNeedsByDepartment(
      @PathVariable UUID departmentId
  ) {
    log.info("Get potential needs by target department request: {}", departmentId);
    List<PotentialNeedDTO> potentialNeeds = potentialNeedService.getPotentialNeedsByTargetDepartment(departmentId);
    return ResponseEntity.ok(ApiResponse.success(potentialNeeds));
  }

  /**
   * Create new potential need
   * POST /api/potential-needs
   */
  @PostMapping
  public ResponseEntity<ApiResponse<PotentialNeedDTO>> createPotentialNeed(
      @Valid @RequestBody PotentialNeedDTO potentialNeedDTO
  ) {
    log.info("Create potential need request");
    PotentialNeedDTO created = potentialNeedService.createPotentialNeed(potentialNeedDTO);
    return ResponseEntity.ok(ApiResponse.success("Potential need created successfully", created));
  }

  /**
   * Update potential need
   * PUT /api/potential-needs/{id}
   */
  @PutMapping("/{id}")
  public ResponseEntity<ApiResponse<PotentialNeedDTO>> updatePotentialNeed(
      @PathVariable UUID id,
      @Valid @RequestBody PotentialNeedDTO potentialNeedDTO
  ) {
    log.info("Update potential need request for id: {}", id);
    PotentialNeedDTO updated = potentialNeedService.updatePotentialNeed(id, potentialNeedDTO);
    return ResponseEntity.ok(ApiResponse.success("Potential need updated successfully", updated));
  }

  /**
   * Delete potential need
   * DELETE /api/potential-needs/{id}
   */
  @DeleteMapping("/{id}")
  public ResponseEntity<ApiResponse<Void>> deletePotentialNeed(@PathVariable UUID id) {
    log.info("Delete potential need request for id: {}", id);
    potentialNeedService.deletePotentialNeed(id);
    return ResponseEntity.ok(ApiResponse.success("Potential need deleted successfully", null));
  }

  /**
   * Get active potential needs for a customer
   * GET /api/potential-needs/customer/{customerId}/active
   */
  @GetMapping("/customer/{customerId}/active")
  public ResponseEntity<ApiResponse<List<PotentialNeedDTO>>> getActivePotentialNeeds(
      @PathVariable UUID customerId
  ) {
    log.info("Get active potential needs for customer: {}", customerId);
    List<PotentialNeedDTO> activeNeeds = potentialNeedService.getActivePotentialNeeds(customerId);
    return ResponseEntity.ok(ApiResponse.success(activeNeeds));
  }
}
