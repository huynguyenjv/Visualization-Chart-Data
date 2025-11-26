package com.company.customernetwork.controller;

import com.company.customernetwork.dto.ApiResponse;
import com.company.customernetwork.dto.LoginRequestDTO;
import com.company.customernetwork.dto.LoginResponseDTO;
import com.company.customernetwork.dto.UserDTO;
import com.company.customernetwork.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * REST controller for authentication endpoints.
 */
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@Slf4j
public class AuthController {

  private final AuthService authService;

  /**
   * Login endpoint
   * POST /api/auth/login
   */
  @PostMapping("/login")
  public ResponseEntity<ApiResponse<LoginResponseDTO>> login(
      @Valid @RequestBody LoginRequestDTO loginRequest
  ) {
    log.info("Login request received for user: {}", loginRequest.getUsername());
    LoginResponseDTO response = authService.login(loginRequest);
    return ResponseEntity.ok(ApiResponse.success("Login successful", response));
  }

  /**
   * Get current user endpoint
   * GET /api/auth/me
   */
  @GetMapping("/me")
  public ResponseEntity<ApiResponse<UserDTO>> getCurrentUser() {
    log.info("Get current user request received");
    UserDTO user = authService.getCurrentUser();
    return ResponseEntity.ok(ApiResponse.success(user));
  }

  /**
   * Register new user (Admin only)
   * POST /api/auth/register
   */
  @PostMapping("/register")
  public ResponseEntity<ApiResponse<UserDTO>> registerUser(
      @Valid @RequestBody UserDTO userDTO,
      @RequestParam String password
  ) {
    log.info("Register user request received for username: {}", userDTO.getUsername());
    UserDTO registeredUser = authService.registerUser(userDTO, password);
    return ResponseEntity.ok(ApiResponse.success("User registered successfully", registeredUser));
  }
}
