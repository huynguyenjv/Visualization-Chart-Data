package com.company.customernetwork.service;

import com.company.customernetwork.dto.LoginRequestDTO;
import com.company.customernetwork.dto.LoginResponseDTO;
import com.company.customernetwork.dto.UserDTO;
import com.company.customernetwork.model.User;
import com.company.customernetwork.repository.UserRepository;
import com.company.customernetwork.security.JwtUtil;
import com.company.customernetwork.util.EntityMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service for handling authentication operations.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class AuthService {

  private final UserRepository userRepository;
  private final AuthenticationManager authenticationManager;
  private final JwtUtil jwtUtil;
  private final PasswordEncoder passwordEncoder;
  private final EntityMapper entityMapper;

  /**
   * Authenticate user and generate JWT token
   */
  @Transactional(readOnly = true)
  public LoginResponseDTO login(LoginRequestDTO loginRequest) {
    log.info("Attempting login for user: {}", loginRequest.getUsername());
    
    // Authenticate user
    Authentication authentication = authenticationManager.authenticate(
        new UsernamePasswordAuthenticationToken(
            loginRequest.getUsername(),
            loginRequest.getPassword()
        )
    );

    SecurityContextHolder.getContext().setAuthentication(authentication);

    // Generate JWT token
    String token = jwtUtil.generateToken(loginRequest.getUsername());

    // Get user details
    User user = userRepository.findByUsername(loginRequest.getUsername())
        .orElseThrow(() -> new RuntimeException("User not found"));

    UserDTO userDTO = entityMapper.toUserDTO(user);

    log.info("User {} logged in successfully", loginRequest.getUsername());

    return LoginResponseDTO.builder()
        .token(token)
        .type("Bearer")
        .user(userDTO)
        .build();
  }

  /**
   * Get current authenticated user
   */
  @Transactional(readOnly = true)
  public UserDTO getCurrentUser() {
    Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
    String username = authentication.getName();
    
    User user = userRepository.findByUsername(username)
        .orElseThrow(() -> new RuntimeException("User not found"));

    return entityMapper.toUserDTO(user);
  }

  /**
   * Register new user (admin only)
   */
  @Transactional
  public UserDTO registerUser(UserDTO userDTO, String password) {
    log.info("Registering new user: {}", userDTO.getUsername());
    
    // Check if username already exists
    if (userRepository.existsByUsername(userDTO.getUsername())) {
      throw new IllegalArgumentException("Username already exists");
    }

    // Check if email already exists
    if (userRepository.existsByEmail(userDTO.getEmail())) {
      throw new IllegalArgumentException("Email already exists");
    }

    // Create new user
    User user = User.builder()
        .username(userDTO.getUsername())
        .email(userDTO.getEmail())
        .password(passwordEncoder.encode(password))
        .fullName(userDTO.getFullName())
        .role(User.UserRole.valueOf(userDTO.getRole()))
        .isActive(true)
        .build();

    user = userRepository.save(user);
    log.info("User {} registered successfully", user.getUsername());

    return entityMapper.toUserDTO(user);
  }
}
