package com.company.customernetwork.service;

import com.company.customernetwork.dto.CsvErrorDTO;
import com.company.customernetwork.dto.CsvUploadResponseDTO;
import com.company.customernetwork.exception.CsvProcessingException;
import com.company.customernetwork.model.*;
import com.company.customernetwork.repository.*;
import com.opencsv.CSVReader;
import com.opencsv.CSVWriter;
import com.opencsv.exceptions.CsvException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Service for CSV file upload and download operations.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class CsvService {

  private final CustomerRepository customerRepository;
  private final DepartmentRepository departmentRepository;
  private final PotentialNeedRepository potentialNeedRepository;
  private final CsvUploadHistoryRepository csvUploadHistoryRepository;
  private final UserRepository userRepository;

  private static final String[] CSV_HEADERS = {
      "Department", "Customer Name", "Contact Person", "Phone", "Email",
      "Products Used", "Potential Needs", "Status", "Revenue"
  };

  /**
   * Download CSV template
   */
  public ByteArrayInputStream downloadTemplate() {
    log.info("Generating CSV template");
    
    try (ByteArrayOutputStream out = new ByteArrayOutputStream();
         OutputStreamWriter writer = new OutputStreamWriter(out, StandardCharsets.UTF_8);
         CSVWriter csvWriter = new CSVWriter(writer)) {

      // Write headers
      csvWriter.writeNext(CSV_HEADERS);

      // Write sample data
      String[] sampleData = {
          "Rice", "Sample Customer", "John Doe", "0901234567", "john@example.com",
          "Product A, Product B", "Chemical|Feed", "ACTIVE", "500M"
      };
      csvWriter.writeNext(sampleData);

      csvWriter.flush();
      writer.flush();
      return new ByteArrayInputStream(out.toByteArray());
      
    } catch (IOException e) {
      throw new CsvProcessingException("Error generating CSV template", e);
    }
  }

  /**
   * Upload and process CSV file
   */
  @Transactional
  public CsvUploadResponseDTO uploadCsv(MultipartFile file) {
    log.info("Processing CSV file: {}", file.getOriginalFilename());

    if (file.isEmpty()) {
      throw new CsvProcessingException("File is empty");
    }

    User currentUser = getCurrentUser();
    List<CsvErrorDTO> errors = new ArrayList<>();
    int successCount = 0;
    int totalRecords = 0;

    try (Reader reader = new InputStreamReader(file.getInputStream(), StandardCharsets.UTF_8);
         CSVReader csvReader = new CSVReader(reader)) {

      List<String[]> records = csvReader.readAll();
      
      if (records.isEmpty()) {
        throw new CsvProcessingException("CSV file is empty");
      }

      // Skip header row
      records = records.subList(1, records.size());
      totalRecords = records.size();

      for (int i = 0; i < records.size(); i++) {
        int rowNumber = i + 2; // +2 because of 0-index and header row
        String[] record = records.get(i);

        try {
          processCustomerRecord(record, rowNumber, currentUser);
          successCount++;
        } catch (Exception e) {
          log.error("Error processing row {}: {}", rowNumber, e.getMessage());
          errors.add(CsvErrorDTO.builder()
              .row(rowNumber)
              .field("N/A")
              .value(String.join(",", record))
              .errorMessage(e.getMessage())
              .build());
        }
      }

      // Save upload history
      saveUploadHistory(file.getOriginalFilename(), totalRecords, successCount, errors.size(), errors, currentUser);

      String message = String.format("Processed %d records: %d successful, %d failed", 
          totalRecords, successCount, errors.size());

      return CsvUploadResponseDTO.builder()
          .fileName(file.getOriginalFilename())
          .totalRecords(totalRecords)
          .successCount(successCount)
          .errorCount(errors.size())
          .errors(errors)
          .message(message)
          .build();

    } catch (IOException | CsvException e) {
      throw new CsvProcessingException("Error reading CSV file", e);
    }
  }

  /**
   * Process a single customer record from CSV
   */
  private void processCustomerRecord(String[] record, int rowNumber, User currentUser) {
    if (record.length < 9) {
      throw new IllegalArgumentException("Invalid record format - expected 9 columns");
    }

    String departmentCode = record[0].trim();
    String customerName = record[1].trim();
    String contactPerson = record[2].trim();
    String phone = record[3].trim();
    String email = record[4].trim();
    String productsUsed = record[5].trim();
    String potentialNeedsStr = record[6].trim();
    String statusStr = record[7].trim();
    String revenue = record[8].trim();

    // Validate required fields
    if (departmentCode.isEmpty()) {
      throw new IllegalArgumentException("Department is required");
    }
    if (customerName.isEmpty()) {
      throw new IllegalArgumentException("Customer name is required");
    }

    // Find department
    Department department = departmentRepository.findByCode(departmentCode)
        .orElseThrow(() -> new IllegalArgumentException("Department not found: " + departmentCode));

    // Parse status
    Customer.CustomerStatus status;
    try {
      status = statusStr.isEmpty() ? Customer.CustomerStatus.ACTIVE : 
          Customer.CustomerStatus.valueOf(statusStr.toUpperCase());
    } catch (IllegalArgumentException e) {
      throw new IllegalArgumentException("Invalid status: " + statusStr);
    }

    // Check if customer already exists (update) or create new
    Customer customer = customerRepository.findByDepartmentId(department.getId()).stream()
        .filter(c -> c.getName().equalsIgnoreCase(customerName))
        .findFirst()
        .orElse(null);

    if (customer == null) {
      // Create new customer
      customer = Customer.builder()
          .department(department)
          .name(customerName)
          .contactPerson(contactPerson)
          .phone(phone)
          .email(email)
          .productsUsed(productsUsed)
          .status(status)
          .revenue(revenue)
          .createdBy(currentUser.getUsername())
          .updatedBy(currentUser.getUsername())
          .build();
    } else {
      // Update existing customer
      customer.setContactPerson(contactPerson);
      customer.setPhone(phone);
      customer.setEmail(email);
      customer.setProductsUsed(productsUsed);
      customer.setStatus(status);
      customer.setRevenue(revenue);
      customer.setUpdatedBy(currentUser.getUsername());
    }

    customer = customerRepository.save(customer);

    // Process potential needs
    if (!potentialNeedsStr.isEmpty()) {
      String[] potentialDepts = potentialNeedsStr.split("[|,]");
      for (String deptCode : potentialDepts) {
        deptCode = deptCode.trim();
        if (!deptCode.isEmpty() && !deptCode.equalsIgnoreCase(departmentCode)) {
          Department targetDept = departmentRepository.findByCode(deptCode)
              .orElse(null);
          
          if (targetDept != null) {
            // Check if potential need already exists
            if (!potentialNeedRepository.existsByCustomerIdAndTargetDepartmentId(
                customer.getId(), targetDept.getId())) {
              
              PotentialNeed potentialNeed = PotentialNeed.builder()
                  .customer(customer)
                  .targetDepartment(targetDept)
                  .priority(PotentialNeed.Priority.MEDIUM)
                  .status(PotentialNeed.Status.IDENTIFIED)
                  .notes("Imported from CSV")
                  .build();
              
              potentialNeedRepository.save(potentialNeed);
            }
          }
        }
      }
    }
  }

  /**
   * Save upload history
   */
  private void saveUploadHistory(String fileName, int totalRecords, int successCount, 
                                  int errorCount, List<CsvErrorDTO> errors, User currentUser) {
    
    String errorDetails = errors.isEmpty() ? null : 
        errors.stream()
            .map(e -> String.format("Row %d: %s", e.getRow(), e.getErrorMessage()))
            .reduce((a, b) -> a + "; " + b)
            .orElse("");

    CsvUploadHistory history = CsvUploadHistory.builder()
        .uploadedBy(currentUser)
        .fileName(fileName)
        .recordsCount(totalRecords)
        .successCount(successCount)
        .errorCount(errorCount)
        .errorDetails(errorDetails)
        .uploadedAt(LocalDateTime.now())
        .build();

    csvUploadHistoryRepository.save(history);
  }

  /**
   * Get upload history for current user
   */
  @Transactional(readOnly = true)
  public List<CsvUploadHistory> getUploadHistory() {
    User currentUser = getCurrentUser();
    return csvUploadHistoryRepository.findByUploadedByIdOrderByUploadedAtDesc(currentUser.getId());
  }

  /**
   * Get current authenticated user
   */
  private User getCurrentUser() {
    Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
    String username = authentication.getName();
    return userRepository.findByUsername(username)
        .orElseThrow(() -> new RuntimeException("User not found"));
  }
}
