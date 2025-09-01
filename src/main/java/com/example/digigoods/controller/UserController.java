package com.example.digigoods.controller;

import com.example.digigoods.dto.CreateUserRequest;
import com.example.digigoods.dto.UpdateUserRequest;
import com.example.digigoods.dto.UserResponse;
import com.example.digigoods.service.UserService;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

/**
 * Controller for user endpoints.
 */
@RestController
@RequestMapping("/users")
public class UserController {

  private final UserService userService;

  public UserController(UserService userService) {
    this.userService = userService;
  }

  /**
   * Create a new user.
   *
   * @param request the create user request
   * @return the created user response
   */
  @PostMapping
  public ResponseEntity<UserResponse> createUser(@Valid @RequestBody CreateUserRequest request) {
    UserResponse createdUser = userService.createUser(request);
    
    URI location = ServletUriComponentsBuilder
        .fromCurrentRequest()
        .path("/{id}")
        .buildAndExpand(createdUser.getId())
        .toUri();
    
    return ResponseEntity.created(location).body(createdUser);
  }

  /**
   * Get user by ID.
   *
   * @param id the user ID
   * @return the user response
   */
  @GetMapping("/{id}")
  public ResponseEntity<UserResponse> getUserById(@PathVariable Long id) {
    UserResponse user = userService.getUserById(id);
    return ResponseEntity.ok(user);
  }

  /**
   * Get all users.
   *
   * @param activeOnly whether to return only active users
   * @return list of users
   */
  @GetMapping
  public ResponseEntity<List<UserResponse>> getAllUsers(
      @RequestParam(defaultValue = "false") boolean activeOnly) {
    List<UserResponse> users = activeOnly 
        ? userService.getActiveUsers() 
        : userService.getAllUsers();
    return ResponseEntity.ok(users);
  }

  /**
   * Update an existing user.
   *
   * @param id the user ID
   * @param request the update user request
   * @return the updated user response
   */
  @PutMapping("/{id}")
  public ResponseEntity<UserResponse> updateUser(
      @PathVariable Long id, 
      @Valid @RequestBody UpdateUserRequest request) {
    UserResponse updatedUser = userService.updateUser(id, request);
    return ResponseEntity.ok(updatedUser);
  }

  /**
   * Delete a user.
   *
   * @param id the user ID
   * @return no content response
   */
  @DeleteMapping("/{id}")
  public ResponseEntity<Void> deleteUser(@PathVariable Long id) {
    userService.deleteUser(id);
    return ResponseEntity.noContent().build();
  }

  /**
   * Get user by username.
   *
   * @param username the username
   * @return the user response
   */
  @GetMapping("/username/{username}")
  public ResponseEntity<UserResponse> getUserByUsername(@PathVariable String username) {
    UserResponse user = userService.getUserByUsername(username);
    return ResponseEntity.ok(user);
  }

  /**
   * Get user by email.
   *
   * @param email the email
   * @return the user response
   */
  @GetMapping("/email/{email}")
  public ResponseEntity<UserResponse> getUserByEmail(@PathVariable String email) {
    UserResponse user = userService.getUserByEmail(email);
    return ResponseEntity.ok(user);
  }

  /**
   * Search users by first name and/or last name.
   *
   * @param firstName the first name (optional)
   * @param lastName the last name (optional)
   * @return list of users matching the criteria
   */
  @GetMapping("/search")
  public ResponseEntity<List<UserResponse>> searchUsers(
      @RequestParam(required = false) String firstName,
      @RequestParam(required = false) String lastName) {
    List<UserResponse> users = userService.searchUsers(firstName, lastName);
    return ResponseEntity.ok(users);
  }

  /**
   * Deactivate a user (soft delete).
   *
   * @param id the user ID
   * @return no content response
   */
  @PatchMapping("/{id}/deactivate")
  public ResponseEntity<Void> deactivateUser(@PathVariable Long id) {
    userService.deactivateUser(id);
    return ResponseEntity.noContent().build();
  }

  /**
   * Activate a user.
   *
   * @param id the user ID
   * @return no content response
   */
  @PatchMapping("/{id}/activate")
  public ResponseEntity<Void> activateUser(@PathVariable Long id) {
    userService.activateUser(id);
    return ResponseEntity.noContent().build();
  }
}
