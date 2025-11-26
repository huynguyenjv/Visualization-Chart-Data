package com.company.customernetwork.service;

import com.company.customernetwork.dto.DepartmentDTO;
import com.company.customernetwork.dto.DepartmentStatsDTO;
import com.company.customernetwork.exception.ResourceNotFoundException;
import com.company.customernetwork.model.Customer;
import com.company.customernetwork.model.Department;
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
 * Service for department-related operations.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class DepartmentService {

  private final DepartmentRepository departmentRepository;
  private final CustomerRepository customerRepository;
  private final PotentialNeedRepository potentialNeedRepository;
  private final EntityMapper entityMapper;

  /**
   * Get all departments
   */
  @Transactional(readOnly = true)
  public List<DepartmentDTO> getAllDepartments() {
    log.info("Fetching all departments");
    return departmentRepository.findAll().stream()
        .map(entityMapper::toDepartmentDTO)
        .collect(Collectors.toList());
  }

  /**
   * Get department by ID
   */
  @Transactional(readOnly = true)
  public DepartmentDTO getDepartmentById(UUID id) {
    log.info("Fetching department with id: {}", id);
    Department department = departmentRepository.findById(id)
        .orElseThrow(() -> new ResourceNotFoundException("Department", id));
    return entityMapper.toDepartmentDTO(department);
  }

  /**
   * Get department by code
   */
  @Transactional(readOnly = true)
  public DepartmentDTO getDepartmentByCode(String code) {
    log.info("Fetching department with code: {}", code);
    Department department = departmentRepository.findByCode(code)
        .orElseThrow(() -> new ResourceNotFoundException("Department", "code", code));
    return entityMapper.toDepartmentDTO(department);
  }

  /**
   * Create new department
   */
  @Transactional
  public DepartmentDTO createDepartment(DepartmentDTO departmentDTO) {
    log.info("Creating new department: {}", departmentDTO.getName());
    
    // Check if code already exists
    if (departmentRepository.existsByCode(departmentDTO.getCode())) {
      throw new IllegalArgumentException("Department code already exists: " + departmentDTO.getCode());
    }

    // Check if name already exists
    if (departmentRepository.existsByName(departmentDTO.getName())) {
      throw new IllegalArgumentException("Department name already exists: " + departmentDTO.getName());
    }

    Department department = Department.builder()
        .name(departmentDTO.getName())
        .code(departmentDTO.getCode())
        .color(departmentDTO.getColor())
        .description(departmentDTO.getDescription())
        .build();

    department = departmentRepository.save(department);
    log.info("Department created successfully with id: {}", department.getId());

    return entityMapper.toDepartmentDTO(department);
  }

  /**
   * Update department
   */
  @Transactional
  public DepartmentDTO updateDepartment(UUID id, DepartmentDTO departmentDTO) {
    log.info("Updating department with id: {}", id);
    
    Department department = departmentRepository.findById(id)
        .orElseThrow(() -> new ResourceNotFoundException("Department", id));

    // Check if new code already exists (if changed)
    if (!department.getCode().equals(departmentDTO.getCode()) && 
        departmentRepository.existsByCode(departmentDTO.getCode())) {
      throw new IllegalArgumentException("Department code already exists: " + departmentDTO.getCode());
    }

    // Check if new name already exists (if changed)
    if (!department.getName().equals(departmentDTO.getName()) && 
        departmentRepository.existsByName(departmentDTO.getName())) {
      throw new IllegalArgumentException("Department name already exists: " + departmentDTO.getName());
    }

    department.setName(departmentDTO.getName());
    department.setCode(departmentDTO.getCode());
    department.setColor(departmentDTO.getColor());
    department.setDescription(departmentDTO.getDescription());

    department = departmentRepository.save(department);
    log.info("Department updated successfully");

    return entityMapper.toDepartmentDTO(department);
  }

  /**
   * Get department statistics
   */
  @Transactional(readOnly = true)
  public DepartmentStatsDTO getDepartmentStatistics(UUID departmentId) {
    log.info("Fetching statistics for department: {}", departmentId);
    
    Department department = departmentRepository.findById(departmentId)
        .orElseThrow(() -> new ResourceNotFoundException("Department", departmentId));

    long totalCustomers = customerRepository.countByDepartmentId(departmentId);
    long activeCustomers = customerRepository.countByDepartmentIdAndStatus(
        departmentId, Customer.CustomerStatus.ACTIVE);
    long inactiveCustomers = customerRepository.countByDepartmentIdAndStatus(
        departmentId, Customer.CustomerStatus.INACTIVE);
    long prospectCustomers = customerRepository.countByDepartmentIdAndStatus(
        departmentId, Customer.CustomerStatus.PROSPECT);
    long crossSellOpportunities = potentialNeedRepository.countCrossSellOpportunitiesByDepartment(departmentId);

    return DepartmentStatsDTO.builder()
        .departmentId(department.getId())
        .departmentName(department.getName())
        .departmentCode(department.getCode())
        .departmentColor(department.getColor())
        .totalCustomers(totalCustomers)
        .activeCustomers(activeCustomers)
        .inactiveCustomers(inactiveCustomers)
        .prospectCustomers(prospectCustomers)
        .crossSellOpportunities(crossSellOpportunities)
        .build();
  }
}
