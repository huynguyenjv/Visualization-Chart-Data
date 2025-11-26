package com.company.customernetwork.service;

import com.company.customernetwork.dto.CustomerCreateDTO;
import com.company.customernetwork.dto.CustomerDTO;
import com.company.customernetwork.dto.CustomerDetailDTO;
import com.company.customernetwork.dto.CustomerUpdateDTO;
import com.company.customernetwork.dto.DepartmentDTO;
import com.company.customernetwork.exception.ResourceNotFoundException;
import com.company.customernetwork.exception.UnauthorizedException;
import com.company.customernetwork.model.Customer;
import com.company.customernetwork.model.Department;
import com.company.customernetwork.model.PotentialNeed;
import com.company.customernetwork.model.User;
import com.company.customernetwork.repository.CustomerRepository;
import com.company.customernetwork.repository.DepartmentRepository;
import com.company.customernetwork.repository.PotentialNeedRepository;
import com.company.customernetwork.util.EntityMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.persistence.criteria.Predicate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Service for customer-related operations.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class CustomerService {

  private final CustomerRepository customerRepository;
  private final DepartmentRepository departmentRepository;
  private final PotentialNeedRepository potentialNeedRepository;
  private final EntityMapper entityMapper;

  /**
   * Get all customers with pagination and filtering
   */
  @Transactional(readOnly = true)
  public Page<CustomerDTO> getAllCustomers(
      String search,
      UUID departmentId,
      String status,
      Pageable pageable
  ) {
    log.info("Fetching customers with filters - search: {}, departmentId: {}, status: {}", 
        search, departmentId, status);

    Specification<Customer> spec = (root, query, criteriaBuilder) -> {
      List<Predicate> predicates = new ArrayList<>();

      // Search by name or contact person
      if (search != null && !search.isEmpty()) {
        String searchPattern = "%" + search.toLowerCase() + "%";
        Predicate namePredicate = criteriaBuilder.like(
            criteriaBuilder.lower(root.get("name")), searchPattern);
        Predicate contactPredicate = criteriaBuilder.like(
            criteriaBuilder.lower(root.get("contactPerson")), searchPattern);
        predicates.add(criteriaBuilder.or(namePredicate, contactPredicate));
      }

      // Filter by department
      if (departmentId != null) {
        predicates.add(criteriaBuilder.equal(root.get("department").get("id"), departmentId));
      }

      // Filter by status
      if (status != null && !status.isEmpty()) {
        predicates.add(criteriaBuilder.equal(root.get("status"), 
            Customer.CustomerStatus.valueOf(status)));
      }

      return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
    };

    return customerRepository.findAll(spec, pageable)
        .map(entityMapper::toCustomerDTO);
  }

  /**
   * Get customer by ID with details
   */
  @Transactional(readOnly = true)
  public CustomerDetailDTO getCustomerById(UUID id) {
    log.info("Fetching customer with id: {}", id);
    
    Customer customer = customerRepository.findById(id)
        .orElseThrow(() -> new ResourceNotFoundException("Customer", id));

    CustomerDetailDTO detailDTO = entityMapper.toCustomerDetailDTO(customer);

    // Get suggested departments (departments not yet in potential needs)
    List<Department> allDepartments = departmentRepository.findAll();
    List<UUID> existingTargetDeptIds = customer.getPotentialNeeds().stream()
        .map(pn -> pn.getTargetDepartment().getId())
        .collect(Collectors.toList());

    List<DepartmentDTO> suggestedDepartments = allDepartments.stream()
        .filter(dept -> !dept.getId().equals(customer.getDepartment().getId()))
        .filter(dept -> !existingTargetDeptIds.contains(dept.getId()))
        .map(entityMapper::toDepartmentDTO)
        .collect(Collectors.toList());

    detailDTO.setSuggestedDepartments(suggestedDepartments);

    return detailDTO;
  }

  /**
   * Create new customer
   */
  @Transactional
  public CustomerDTO createCustomer(CustomerCreateDTO createDTO) {
    log.info("Creating new customer: {}", createDTO.getName());

    // Get current user
    User currentUser = getCurrentUser();

    // Check permission: user must be admin or manager of the target department
    Department department = departmentRepository.findById(createDTO.getDepartmentId())
        .orElseThrow(() -> new ResourceNotFoundException("Department", createDTO.getDepartmentId()));

    if (!canEditDepartment(currentUser, department)) {
      throw new UnauthorizedException("You can only create customers in your own department");
    }

    // Check for duplicate
    if (customerRepository.existsByNameAndDepartmentId(createDTO.getName(), createDTO.getDepartmentId())) {
      throw new IllegalArgumentException("Customer with this name already exists in the department");
    }

    // Create customer
    Customer customer = Customer.builder()
        .department(department)
        .name(createDTO.getName())
        .contactPerson(createDTO.getContactPerson())
        .phone(createDTO.getPhone())
        .email(createDTO.getEmail())
        .address(createDTO.getAddress())
        .productsUsed(createDTO.getProductsUsed())
        .status(createDTO.getStatus() != null ? 
            Customer.CustomerStatus.valueOf(createDTO.getStatus()) : 
            Customer.CustomerStatus.ACTIVE)
        .revenue(createDTO.getRevenue())
        .notes(createDTO.getNotes())
        .createdBy(currentUser.getUsername())
        .updatedBy(currentUser.getUsername())
        .build();

    customer = customerRepository.save(customer);

    // Create potential needs if provided
    if (createDTO.getPotentialNeedDepartments() != null && 
        !createDTO.getPotentialNeedDepartments().isEmpty()) {
      for (UUID targetDeptId : createDTO.getPotentialNeedDepartments()) {
        if (!targetDeptId.equals(department.getId())) {
          Department targetDept = departmentRepository.findById(targetDeptId)
              .orElseThrow(() -> new ResourceNotFoundException("Department", targetDeptId));
          
          PotentialNeed potentialNeed = PotentialNeed.builder()
              .customer(customer)
              .targetDepartment(targetDept)
              .priority(PotentialNeed.Priority.MEDIUM)
              .status(PotentialNeed.Status.IDENTIFIED)
              .notes("Cross-sell opportunity identified")
              .build();
          
          potentialNeedRepository.save(potentialNeed);
        }
      }
    }

    log.info("Customer created successfully with id: {}", customer.getId());
    return entityMapper.toCustomerDTO(customer);
  }

  /**
   * Update customer
   */
  @Transactional
  public CustomerDTO updateCustomer(UUID id, CustomerUpdateDTO updateDTO) {
    log.info("Updating customer with id: {}", id);

    Customer customer = customerRepository.findById(id)
        .orElseThrow(() -> new ResourceNotFoundException("Customer", id));

    // Check permission
    User currentUser = getCurrentUser();
    if (!canEditCustomer(currentUser, customer)) {
      throw new UnauthorizedException("You can only edit customers in your own department");
    }

    // Update fields
    if (updateDTO.getName() != null) {
      customer.setName(updateDTO.getName());
    }
    if (updateDTO.getContactPerson() != null) {
      customer.setContactPerson(updateDTO.getContactPerson());
    }
    if (updateDTO.getPhone() != null) {
      customer.setPhone(updateDTO.getPhone());
    }
    if (updateDTO.getEmail() != null) {
      customer.setEmail(updateDTO.getEmail());
    }
    if (updateDTO.getAddress() != null) {
      customer.setAddress(updateDTO.getAddress());
    }
    if (updateDTO.getProductsUsed() != null) {
      customer.setProductsUsed(updateDTO.getProductsUsed());
    }
    if (updateDTO.getStatus() != null) {
      customer.setStatus(Customer.CustomerStatus.valueOf(updateDTO.getStatus()));
    }
    if (updateDTO.getRevenue() != null) {
      customer.setRevenue(updateDTO.getRevenue());
    }
    if (updateDTO.getNotes() != null) {
      customer.setNotes(updateDTO.getNotes());
    }

    customer.setUpdatedBy(currentUser.getUsername());
    customer = customerRepository.save(customer);

    // Update potential needs if provided
    if (updateDTO.getPotentialNeedDepartments() != null) {
      // Remove existing potential needs not in the new list
      List<PotentialNeed> existingNeeds = potentialNeedRepository.findByCustomerId(id);
      for (PotentialNeed need : existingNeeds) {
        if (!updateDTO.getPotentialNeedDepartments().contains(need.getTargetDepartment().getId())) {
          potentialNeedRepository.delete(need);
        }
      }

      // Add new potential needs
      for (UUID targetDeptId : updateDTO.getPotentialNeedDepartments()) {
        if (!targetDeptId.equals(customer.getDepartment().getId()) &&
            !potentialNeedRepository.existsByCustomerIdAndTargetDepartmentId(id, targetDeptId)) {
          
          Department targetDept = departmentRepository.findById(targetDeptId)
              .orElseThrow(() -> new ResourceNotFoundException("Department", targetDeptId));
          
          PotentialNeed potentialNeed = PotentialNeed.builder()
              .customer(customer)
              .targetDepartment(targetDept)
              .priority(PotentialNeed.Priority.MEDIUM)
              .status(PotentialNeed.Status.IDENTIFIED)
              .notes("Cross-sell opportunity identified")
              .build();
          
          potentialNeedRepository.save(potentialNeed);
        }
      }
    }

    log.info("Customer updated successfully");
    return entityMapper.toCustomerDTO(customer);
  }

  /**
   * Delete customer
   */
  @Transactional
  public void deleteCustomer(UUID id) {
    log.info("Deleting customer with id: {}", id);

    Customer customer = customerRepository.findById(id)
        .orElseThrow(() -> new ResourceNotFoundException("Customer", id));

    // Check permission
    User currentUser = getCurrentUser();
    if (!canEditCustomer(currentUser, customer)) {
      throw new UnauthorizedException("You can only delete customers in your own department");
    }

    customerRepository.delete(customer);
    log.info("Customer deleted successfully");
  }

  /**
   * Get customers by department
   */
  @Transactional(readOnly = true)
  public List<CustomerDTO> getCustomersByDepartment(UUID departmentId) {
    log.info("Fetching customers for department: {}", departmentId);
    
    return customerRepository.findByDepartmentId(departmentId).stream()
        .map(entityMapper::toCustomerDTO)
        .collect(Collectors.toList());
  }

  /**
   * Get cross-sell opportunities for a customer
   */
  @Transactional(readOnly = true)
  public List<DepartmentDTO> getCrossSellOpportunities(UUID customerId) {
    log.info("Fetching cross-sell opportunities for customer: {}", customerId);
    
    Customer customer = customerRepository.findById(customerId)
        .orElseThrow(() -> new ResourceNotFoundException("Customer", customerId));

    return customer.getPotentialNeeds().stream()
        .filter(pn -> pn.getStatus() == PotentialNeed.Status.IDENTIFIED || 
                      pn.getStatus() == PotentialNeed.Status.CONTACTED)
        .map(pn -> entityMapper.toDepartmentDTO(pn.getTargetDepartment()))
        .collect(Collectors.toList());
  }

  /**
   * Check if user can edit customer
   */
  private boolean canEditCustomer(User user, Customer customer) {
    // Admin can edit all customers
    if (user.getRole() == User.UserRole.ADMIN) {
      return true;
    }

    // Department manager can edit customers in their department
    if (user.getRole() == User.UserRole.DEPARTMENT_MANAGER && 
        user.getDepartment() != null &&
        user.getDepartment().getId().equals(customer.getDepartment().getId())) {
      return true;
    }

    return false;
  }

  /**
   * Check if user can edit department
   */
  private boolean canEditDepartment(User user, Department department) {
    // Admin can edit all departments
    if (user.getRole() == User.UserRole.ADMIN) {
      return true;
    }

    // Department manager can edit their own department
    if (user.getRole() == User.UserRole.DEPARTMENT_MANAGER && 
        user.getDepartment() != null &&
        user.getDepartment().getId().equals(department.getId())) {
      return true;
    }

    return false;
  }

  /**
   * Get current authenticated user
   */
  private User getCurrentUser() {
    Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
    return (User) authentication.getPrincipal();
  }
}
