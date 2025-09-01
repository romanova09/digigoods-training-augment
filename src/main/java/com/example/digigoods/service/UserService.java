package com.example.digigoods.service;

import com.example.digigoods.dto.CreateUserRequest;
import com.example.digigoods.dto.UpdateUserRequest;
import com.example.digigoods.dto.UserResponse;
import com.example.digigoods.exception.DuplicateUserException;
import com.example.digigoods.exception.UserNotFoundException;
import com.example.digigoods.model.User;
import com.example.digigoods.repository.UserRepository;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service for user operations.
 */
@Service
@Transactional
public class UserService {

  private final UserRepository userRepository;
  private final PasswordEncoder passwordEncoder;

  public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
    this.userRepository = userRepository;
    this.passwordEncoder = passwordEncoder;
  }

  /**
   * Create a new user.
   *
   * @param request the create user request
   * @return the created user response
   * @throws DuplicateUserException if username or email already exists
   */
  public UserResponse createUser(CreateUserRequest request) {
    // Check for duplicate username
    if (userRepository.existsByUsername(request.getUsername())) {
      throw new DuplicateUserException("username", request.getUsername());
    }

    // Check for duplicate email
    if (userRepository.existsByEmail(request.getEmail())) {
      throw new DuplicateUserException("email", request.getEmail());
    }

    // Create new user
    User user = new User();
    user.setUsername(request.getUsername());
    user.setEmail(request.getEmail());
    user.setPassword(passwordEncoder.encode(request.getPassword()));
    user.setFirstName(request.getFirstName());
    user.setLastName(request.getLastName());
    user.setActive(true);

    User savedUser = userRepository.save(user);
    return mapToUserResponse(savedUser);
  }

  /**
   * Get user by ID.
   *
   * @param id the user ID
   * @return the user response
   * @throws UserNotFoundException if user not found
   */
  @Transactional(readOnly = true)
  public UserResponse getUserById(Long id) {
    User user = userRepository.findById(id)
        .orElseThrow(() -> new UserNotFoundException(id));
    return mapToUserResponse(user);
  }

  /**
   * Get all users.
   *
   * @return list of all users
   */
  @Transactional(readOnly = true)
  public List<UserResponse> getAllUsers() {
    return userRepository.findAll().stream()
        .map(this::mapToUserResponse)
        .collect(Collectors.toList());
  }

  /**
   * Get all active users.
   *
   * @return list of active users
   */
  @Transactional(readOnly = true)
  public List<UserResponse> getActiveUsers() {
    return userRepository.findByActiveTrue().stream()
        .map(this::mapToUserResponse)
        .collect(Collectors.toList());
  }

  /**
   * Update an existing user.
   *
   * @param id the user ID
   * @param request the update user request
   * @return the updated user response
   * @throws UserNotFoundException if user not found
   * @throws DuplicateUserException if username or email already exists for another user
   */
  public UserResponse updateUser(Long id, UpdateUserRequest request) {
    User existingUser = userRepository.findById(id)
        .orElseThrow(() -> new UserNotFoundException(id));

    // Check for duplicate username (if changed)
    if (request.getUsername() != null 
        && !request.getUsername().equals(existingUser.getUsername())) {
      if (userRepository.existsByUsername(request.getUsername())) {
        throw new DuplicateUserException("username", request.getUsername());
      }
      existingUser.setUsername(request.getUsername());
    }

    // Check for duplicate email (if changed)
    if (request.getEmail() != null 
        && !request.getEmail().equals(existingUser.getEmail())) {
      if (userRepository.existsByEmail(request.getEmail())) {
        throw new DuplicateUserException("email", request.getEmail());
      }
      existingUser.setEmail(request.getEmail());
    }

    // Update password if provided
    if (request.getPassword() != null && !request.getPassword().trim().isEmpty()) {
      existingUser.setPassword(passwordEncoder.encode(request.getPassword()));
    }

    // Update other fields
    if (request.getFirstName() != null) {
      existingUser.setFirstName(request.getFirstName());
    }
    if (request.getLastName() != null) {
      existingUser.setLastName(request.getLastName());
    }
    if (request.getActive() != null) {
      existingUser.setActive(request.getActive());
    }

    User updatedUser = userRepository.save(existingUser);
    return mapToUserResponse(updatedUser);
  }

  /**
   * Delete a user by ID.
   *
   * @param id the user ID
   * @throws UserNotFoundException if user not found
   */
  public void deleteUser(Long id) {
    if (!userRepository.existsById(id)) {
      throw new UserNotFoundException(id);
    }
    userRepository.deleteById(id);
  }

  /**
   * Get user by username.
   *
   * @param username the username
   * @return the user response
   * @throws UserNotFoundException if user not found
   */
  @Transactional(readOnly = true)
  public UserResponse getUserByUsername(String username) {
    User user = userRepository.findByUsername(username)
        .orElseThrow(() -> new UserNotFoundException("username", username));
    return mapToUserResponse(user);
  }

  /**
   * Get user by email.
   *
   * @param email the email
   * @return the user response
   * @throws UserNotFoundException if user not found
   */
  @Transactional(readOnly = true)
  public UserResponse getUserByEmail(String email) {
    User user = userRepository.findByEmail(email)
        .orElseThrow(() -> new UserNotFoundException("email", email));
    return mapToUserResponse(user);
  }

  /**
   * Search users by first name and last name.
   *
   * @param firstName the first name (can be null)
   * @param lastName the last name (can be null)
   * @return list of users matching the criteria
   */
  @Transactional(readOnly = true)
  public List<UserResponse> searchUsers(String firstName, String lastName) {
    return userRepository.findByFirstNameContainingIgnoreCaseAndLastNameContainingIgnoreCase(
        firstName, lastName).stream()
        .map(this::mapToUserResponse)
        .collect(Collectors.toList());
  }

  /**
   * Deactivate a user (soft delete).
   *
   * @param id the user ID
   * @throws UserNotFoundException if user not found
   */
  public void deactivateUser(Long id) {
    User user = userRepository.findById(id)
        .orElseThrow(() -> new UserNotFoundException(id));
    user.setActive(false);
    userRepository.save(user);
  }

  /**
   * Activate a user.
   *
   * @param id the user ID
   * @throws UserNotFoundException if user not found
   */
  public void activateUser(Long id) {
    User user = userRepository.findById(id)
        .orElseThrow(() -> new UserNotFoundException(id));
    user.setActive(true);
    userRepository.save(user);
  }

  /**
   * Map User entity to UserResponse DTO.
   *
   * @param user the user entity
   * @return the user response DTO
   */
  private UserResponse mapToUserResponse(User user) {
    UserResponse response = new UserResponse();
    response.setId(user.getId());
    response.setUsername(user.getUsername());
    response.setEmail(user.getEmail());
    response.setFirstName(user.getFirstName());
    response.setLastName(user.getLastName());
    response.setActive(user.getActive());
    response.setCreatedAt(user.getCreatedAt());
    response.setUpdatedAt(user.getUpdatedAt());
    return response;
  }
}
