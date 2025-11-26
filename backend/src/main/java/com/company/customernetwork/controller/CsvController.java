package com.company.customernetwork.controller;

import com.company.customernetwork.dto.ApiResponse;
import com.company.customernetwork.dto.CsvUploadResponseDTO;
import com.company.customernetwork.model.CsvUploadHistory;
import com.company.customernetwork.service.CsvService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.InputStreamResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayInputStream;
import java.util.List;

/**
 * REST controller for CSV upload/download endpoints.
 */
@RestController
@RequestMapping("/api/csv")
@RequiredArgsConstructor
@Slf4j
public class CsvController {

  private final CsvService csvService;

  /**
   * Download CSV template
   * GET /api/csv/template
   */
  @GetMapping("/template")
  public ResponseEntity<Resource> downloadTemplate() {
    log.info("Download CSV template request received");
    
    ByteArrayInputStream template = csvService.downloadTemplate();
    InputStreamResource resource = new InputStreamResource(template);

    return ResponseEntity.ok()
        .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=customer_template.csv")
        .contentType(MediaType.parseMediaType("text/csv"))
        .body(resource);
  }

  /**
   * Upload and process CSV file
   * POST /api/csv/upload
   */
  @PostMapping("/upload")
  public ResponseEntity<ApiResponse<CsvUploadResponseDTO>> uploadCsv(
      @RequestParam("file") MultipartFile file
  ) {
    log.info("CSV upload request received for file: {}", file.getOriginalFilename());
    
    if (!file.getContentType().equals("text/csv") && 
        !file.getOriginalFilename().endsWith(".csv")) {
      return ResponseEntity.badRequest()
          .body(ApiResponse.error("Invalid file type. Please upload a CSV file"));
    }

    CsvUploadResponseDTO response = csvService.uploadCsv(file);
    return ResponseEntity.ok(ApiResponse.success(response));
  }

  /**
   * Get upload history for current user
   * GET /api/csv/upload-history
   */
  @GetMapping("/upload-history")
  public ResponseEntity<ApiResponse<List<CsvUploadHistory>>> getUploadHistory() {
    log.info("Get upload history request received");
    List<CsvUploadHistory> history = csvService.getUploadHistory();
    return ResponseEntity.ok(ApiResponse.success(history));
  }
}
