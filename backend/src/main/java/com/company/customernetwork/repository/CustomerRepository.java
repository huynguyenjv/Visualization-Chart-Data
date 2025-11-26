package com.company.customernetwork.repository;

import com.company.customernetwork.model.Customer;
import com.company.customernetwork.model.Customer.CustomerStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface CustomerRepository extends JpaRepository<Customer, UUID>, JpaSpecificationExecutor<Customer> {
  
  Page<Customer> findByDepartmentId(UUID departmentId, Pageable pageable);
  
  List<Customer> findByDepartmentId(UUID departmentId);
  
  Page<Customer> findByStatus(CustomerStatus status, Pageable pageable);
  
  @Query("SELECT c FROM Customer c WHERE " +
      "LOWER(c.name) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
      "LOWER(c.contactPerson) LIKE LOWER(CONCAT('%', :search, '%'))")
  Page<Customer> searchCustomers(@Param("search") String search, Pageable pageable);
  
  @Query("SELECT COUNT(c) FROM Customer c WHERE c.department.id = :departmentId")
  long countByDepartmentId(@Param("departmentId") UUID departmentId);
  
  @Query("SELECT COUNT(c) FROM Customer c WHERE c.department.id = :departmentId AND c.status = :status")
  long countByDepartmentIdAndStatus(@Param("departmentId") UUID departmentId, @Param("status") CustomerStatus status);
  
  boolean existsByNameAndDepartmentId(String name, UUID departmentId);
}
