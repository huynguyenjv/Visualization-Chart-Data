package com.company.customernetwork.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CsvUploadResponseDTO {
  private String fileName;
  private int totalRecords;
  private int successCount;
  private int errorCount;
  
  @Builder.Default
  private List<CsvErrorDTO> errors = new ArrayList<>();
  
  private String message;
}
