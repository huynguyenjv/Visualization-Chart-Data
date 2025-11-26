package com.company.customernetwork.repository;

import com.company.customernetwork.model.CsvUploadHistory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface CsvUploadHistoryRepository extends JpaRepository<CsvUploadHistory, UUID> {
  
  List<CsvUploadHistory> findByUploadedById(UUID uploadedById);
  
  Page<CsvUploadHistory> findByUploadedById(UUID uploadedById, Pageable pageable);
  
  List<CsvUploadHistory> findByUploadedByIdOrderByUploadedAtDesc(UUID uploadedById);
}
