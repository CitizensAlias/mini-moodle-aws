package com.example.mini.moodle.aws.user;

import com.example.mini.moodle.aws.jwt.JwtUtil;
import jakarta.validation.ValidationException;
import java.time.Instant;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import org.apache.logging.log4j.internal.annotation.SuppressFBWarnings;
import org.springframework.stereotype.Service;
import org.springframework.util.ObjectUtils;

/** Provides operations for saving, deleting, and finding users. */
@Service
public class UserService {

  private final UserRepository userRepository;
  private final JwtUtil jwtUtil;

  @SuppressFBWarnings(
      value = "EI_EXPOSE_REP2",
      justification =
          "Intentional reference to a Spring-managed collaborator; "
              + "the container owns and manages this bean.")
  public UserService(UserRepository userRepository, JwtUtil jwtUtil) {
    this.userRepository = userRepository;
    this.jwtUtil = jwtUtil;
  }

  /**
   * Saves the specified user.
   *
   * @param user the user to save
   */
  public void save(User user) {
    Objects.requireNonNull(user, "User can not be null");

    if (ObjectUtils.isEmpty(user.getUsername())) {
      throw new ValidationException("User must have a username");
    }

    if (ObjectUtils.isEmpty(user.getPassword())) {
      throw new ValidationException("User must have a password");
    }

    if (user.getAdmin() == null) {
      user.setAdmin(Boolean.FALSE);
    }

    if (user.getCreateAt() == null) {
      user.setCreateAt(Instant.now());
    }

    userRepository.save(user);
  }

  /**
   * Finds a user by username.
   *
   * @param username the username to search for
   * @return an {@code Optional} containing the matching user, or empty if none is found
   */
  public Optional<User> findByUsername(String username) {
    if (ObjectUtils.isEmpty(username)) {
      return Optional.empty();
    }

    return userRepository.findByUsername(username);
  }

  /**
   * Finds a user by their user ID.
   *
   * @param userId the ID of the user to find
   * @return an {@link Optional} containing the user if one is found, or empty otherwise
   */
  public Optional<User> findByUserId(String userId) {
    if (ObjectUtils.isEmpty(userId)) {
      return Optional.empty();
    }

    UUID uuid;
    try {
      uuid = UUID.fromString(userId);
    } catch (IllegalArgumentException unused) {
      return Optional.empty();
    }

    return userRepository.findByUserId(uuid);
  }

  /**
   * Retrieves all users.
   *
   * @return a list containing all users; may be empty if none are found
   */
  public List<User> findAll() {
    return userRepository.findAll();
  }

  /**
   * Deletes the specified user.
   *
   * @param user the user to delete
   * @return {@code true} if the user was deleted; {@code false} otherwise
   */
  public boolean delete(User user) {
    Objects.requireNonNull(user, "User can not be null");
    Objects.requireNonNull(user.getUserId(), "User can not be null");

    if (findByUserId(user.getUserId().toString()).isEmpty()) {
      return false;
    }

    userRepository.delete(user);
    return true;
  }

  /** Deletes all users. */
  public void deleteAll() {
    userRepository.deleteAll();
  }

  /**
   * Finds a user associated with the specified authorization value.
   *
   * @param authorization the authorization value used to identify the user
   * @return an {@link Optional} containing the user if found, or {@link Optional#empty()} if no
   *     matching user exists
   */
  public Optional<User> findUserByAuthorization(String authorization) {
    if (ObjectUtils.isEmpty(authorization)) {
      return Optional.empty();
    }

    String token = jwtUtil.extractToken(authorization);
    return findByUsername(jwtUtil.extractUsername(token));
  }
}
