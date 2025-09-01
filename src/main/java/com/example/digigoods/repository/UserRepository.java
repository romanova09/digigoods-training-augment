package com.example.digigoods.repository;

import com.example.digigoods.model.User;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

/**
 * Repository interface for User entity.
 */
@Repository
public interface UserRepository extends JpaRepository<User, Long> {

  /**
   * Find a user by username.
   *
   * @param username the username to search for
   * @return an Optional containing the user if found
   */
  Optional<User> findByUsername(String username);

  /**
   * Find a user by email.
   *
   * @param email the email to search for
   * @return an Optional containing the user if found
   */
  Optional<User> findByEmail(String email);

  /**
   * Check if a user exists by username.
   *
   * @param username the username to check
   * @return true if user exists, false otherwise
   */
  boolean existsByUsername(String username);

  /**
   * Check if a user exists by email.
   *
   * @param email the email to check
   * @return true if user exists, false otherwise
   */
  boolean existsByEmail(String email);

  /**
   * Find all active users.
   *
   * @return list of active users
   */
  List<User> findByActiveTrue();

  /**
   * Find users by first name and last name.
   *
   * @param firstName the first name
   * @param lastName the last name
   * @return list of users matching the criteria
   */
  @Query("SELECT u FROM User u WHERE "
      + "(:firstName IS NULL OR LOWER(u.firstName) LIKE LOWER(CONCAT('%', :firstName, '%'))) AND "
      + "(:lastName IS NULL OR LOWER(u.lastName) LIKE LOWER(CONCAT('%', :lastName, '%')))")
  List<User> findByFirstNameContainingIgnoreCaseAndLastNameContainingIgnoreCase(
      @Param("firstName") String firstName, @Param("lastName") String lastName);
}
