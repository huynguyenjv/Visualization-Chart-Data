package com.company.customernetwork.controller;

import com.company.customernetwork.dto.ApiResponse;
import com.company.customernetwork.dto.NetworkDiagramDTO;
import com.company.customernetwork.service.NetworkDiagramService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

/**
 * REST controller for network diagram visualization endpoints.
 */
@RestController
@RequestMapping("/api/network")
@RequiredArgsConstructor
@Slf4j
public class NetworkController {

  private final NetworkDiagramService networkDiagramService;

  /**
   * Get network diagram data for visualization
   * GET /api/network/diagram-data
   */
  @GetMapping("/diagram-data")
  public ResponseEntity<ApiResponse<NetworkDiagramDTO>> getNetworkDiagramData(
      @RequestParam(required = false) UUID departmentId
  ) {
    log.info("Get network diagram data request - departmentId filter: {}", departmentId);
    NetworkDiagramDTO diagramData = networkDiagramService.getNetworkDiagramData(departmentId);
    return ResponseEntity.ok(ApiResponse.success(diagramData));
  }
}
