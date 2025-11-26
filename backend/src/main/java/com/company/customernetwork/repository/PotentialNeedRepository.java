package com.company.customernetwork.repository;

import com.company.customernetwork.model.PotentialNeed;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface PotentialNeedRepository extends JpaRepository<PotentialNeed, UUID> {
  
  List<PotentialNeed> findByCustomerId(UUID customerId);
  
  List<PotentialNeed> findByTargetDepartmentId(UUID targetDepartmentId);
  
  Optional<PotentialNeed> findByCustomerIdAndTargetDepartmentId(UUID customerId, UUID targetDepartmentId);
  
  @Query("SELECT COUNT(pn) FROM PotentialNeed pn WHERE pn.customer.department.id = :departmentId")
  long countCrossSellOpportunitiesByDepartment(@Param("departmentId") UUID departmentId);
  
  @Query("SELECT pn FROM PotentialNeed pn WHERE pn.customer.id = :customerId AND pn.status IN ('IDENTIFIED', 'CONTACTED')")
  List<PotentialNeed> findActivePotentialNeedsByCustomerId(@Param("customerId") UUID customerId);
  
  boolean existsByCustomerIdAndTargetDepartmentId(UUID customerId, UUID targetDepartmentId);
}
