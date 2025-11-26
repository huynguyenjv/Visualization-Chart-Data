package com.company.customernetwork.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "csv_upload_history")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CsvUploadHistory {

  @Id
  @GeneratedValue(strategy = GenerationType.UUID)
  private UUID id;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "uploaded_by", nullable = false)
  private User uploadedBy;

  @Column(name = "file_name", length = 255)
  private String fileName;

  @Column(name = "records_count")
  private Integer recordsCount;

  @Column(name = "success_count")
  private Integer successCount;

  @Column(name = "error_count")
  private Integer errorCount;

  @Column(name = "error_details", columnDefinition = "TEXT")
  private String errorDetails;

  @Column(name = "uploaded_at")
  private LocalDateTime uploadedAt;

  @PrePersist
  protected void onCreate() {
    uploadedAt = LocalDateTime.now();
  }
}
