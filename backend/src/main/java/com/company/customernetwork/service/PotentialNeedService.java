package com.company.customernetwork.service;

import com.company.customernetwork.dto.PotentialNeedDTO;
import com.company.customernetwork.exception.ResourceNotFoundException;
import com.company.customernetwork.model.Customer;
import com.company.customernetwork.model.Department;
import com.company.customernetwork.model.PotentialNeed;
import com.company.customernetwork.repository.CustomerRepository;
import com.company.customernetwork.repository.DepartmentRepository;
import com.company.customernetwork.repository.PotentialNeedRepository;
import com.company.customernetwork.util.EntityMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Service for managing potential cross-sell needs.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class PotentialNeedService {

  private final PotentialNeedRepository potentialNeedRepository;
  private final CustomerRepository customerRepository;
  private final DepartmentRepository departmentRepository;
  private final EntityMapper entityMapper;

  /**
   * Get all potential needs for a customer
   */
  @Transactional(readOnly = true)
  public List<PotentialNeedDTO> getPotentialNeedsByCustomer(UUID customerId) {
    log.info("Fetching potential needs for customer: {}", customerId);
    
    return potentialNeedRepository.findByCustomerId(customerId).stream()
        .map(entityMapper::toPotentialNeedDTO)
        .collect(Collectors.toList());
  }

  /**
   * Get all potential needs for a target department
   */
  @Transactional(readOnly = true)
  public List<PotentialNeedDTO> getPotentialNeedsByTargetDepartment(UUID departmentId) {
    log.info("Fetching potential needs for target department: {}", departmentId);
    
    return potentialNeedRepository.findByTargetDepartmentId(departmentId).stream()
        .map(entityMapper::toPotentialNeedDTO)
        .collect(Collectors.toList());
  }

  /**
   * Create new potential need
   */
  @Transactional
  public PotentialNeedDTO createPotentialNeed(PotentialNeedDTO dto) {
    log.info("Creating potential need for customer: {} to department: {}", 
        dto.getCustomerId(), dto.getTargetDepartmentId());

    // Check if customer exists
    Customer customer = customerRepository.findById(dto.getCustomerId())
        .orElseThrow(() -> new ResourceNotFoundException("Customer", dto.getCustomerId()));

    // Check if target department exists
    Department targetDepartment = departmentRepository.findById(dto.getTargetDepartmentId())
        .orElseThrow(() -> new ResourceNotFoundException("Department", dto.getTargetDepartmentId()));

    // Check if customer's department is different from target department
    if (customer.getDepartment().getId().equals(targetDepartment.getId())) {
      throw new IllegalArgumentException("Target department cannot be the same as customer's department");
    }

    // Check if potential need already exists
    if (potentialNeedRepository.existsByCustomerIdAndTargetDepartmentId(
        dto.getCustomerId(), dto.getTargetDepartmentId())) {
      throw new IllegalArgumentException("Potential need already exists for this customer and department");
    }

    PotentialNeed potentialNeed = PotentialNeed.builder()
        .customer(customer)
        .targetDepartment(targetDepartment)
        .priority(dto.getPriority() != null ? 
            PotentialNeed.Priority.valueOf(dto.getPriority()) : 
            PotentialNeed.Priority.MEDIUM)
        .status(dto.getStatus() != null ? 
            PotentialNeed.Status.valueOf(dto.getStatus()) : 
            PotentialNeed.Status.IDENTIFIED)
        .notes(dto.getNotes())
        .build();

    potentialNeed = potentialNeedRepository.save(potentialNeed);
    log.info("Potential need created successfully with id: {}", potentialNeed.getId());

    return entityMapper.toPotentialNeedDTO(potentialNeed);
  }

  /**
   * Update potential need
   */
  @Transactional
  public PotentialNeedDTO updatePotentialNeed(UUID id, PotentialNeedDTO dto) {
    log.info("Updating potential need with id: {}", id);

    PotentialNeed potentialNeed = potentialNeedRepository.findById(id)
        .orElseThrow(() -> new ResourceNotFoundException("PotentialNeed", id));

    if (dto.getPriority() != null) {
      potentialNeed.setPriority(PotentialNeed.Priority.valueOf(dto.getPriority()));
    }
    if (dto.getStatus() != null) {
      potentialNeed.setStatus(PotentialNeed.Status.valueOf(dto.getStatus()));
    }
    if (dto.getNotes() != null) {
      potentialNeed.setNotes(dto.getNotes());
    }

    potentialNeed = potentialNeedRepository.save(potentialNeed);
    log.info("Potential need updated successfully");

    return entityMapper.toPotentialNeedDTO(potentialNeed);
  }

  /**
   * Delete potential need
   */
  @Transactional
  public void deletePotentialNeed(UUID id) {
    log.info("Deleting potential need with id: {}", id);

    PotentialNeed potentialNeed = potentialNeedRepository.findById(id)
        .orElseThrow(() -> new ResourceNotFoundException("PotentialNeed", id));

    potentialNeedRepository.delete(potentialNeed);
    log.info("Potential need deleted successfully");
  }

  /**
   * Get active potential needs for a customer
   */
  @Transactional(readOnly = true)
  public List<PotentialNeedDTO> getActivePotentialNeeds(UUID customerId) {
    log.info("Fetching active potential needs for customer: {}", customerId);
    
    return potentialNeedRepository.findActivePotentialNeedsByCustomerId(customerId).stream()
        .map(entityMapper::toPotentialNeedDTO)
        .collect(Collectors.toList());
  }
}
