package com.example.mini.moodle.aws.user;

import jakarta.validation.ValidationException;
import java.sql.Timestamp;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.util.Optional;
import java.util.UUID;
import org.apache.logging.log4j.internal.annotation.SuppressFBWarnings;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import org.springframework.util.ObjectUtils;

/** Provides operations for saving and retrieving users. */
@Repository
public class UserRepository {

  private final JdbcTemplate jdbcTemplate;

  @SuppressFBWarnings(
      value = "EI_EXPOSE_REP2",
      justification =
          "JdbcTemplate is a trusted, configured Spring collaborator shared by repositories.")
  public UserRepository(JdbcTemplate jdbcTemplate) {
    this.jdbcTemplate = jdbcTemplate;
  }

  /**
   * Saves the specified user.
   *
   * @param user the user to save
   */
  public void save(User user) {
    if (user == null) {
      throw new NullPointerException("User can not be null");
    }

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

    jdbcTemplate.update(
        "INSERT INTO users (user_name, password_hash, is_admin, created_at) VALUES (?, ?, ?, ?)",
        user.getUsername(),
        user.getPassword(),
        user.getAdmin(),
        Timestamp.from(user.getCreateAt()));
  }

  /**
   * Finds a user by username.
   *
   * @param username the username to search for
   * @return an {@code Optional} containing the matching user, or empty if none is found
   */
  public Optional<User> findByUserName(String username) {
    if (ObjectUtils.isEmpty(username)) {
      return Optional.empty();
    }

    return jdbcTemplate
        .query(
            "SELECT user_id, user_name, password_hash, is_admin, created_at FROM users "
                + "WHERE user_name = ?",
            (resultSet, unused) -> {
              Instant createdAt =
                  resultSet.getObject("created_at", OffsetDateTime.class).toInstant();

              return User.builder()
                  .userId(resultSet.getObject("user_id", UUID.class))
                  .username(resultSet.getString("user_name"))
                  .password(resultSet.getString("password_hash"))
                  .admin(resultSet.getBoolean("is_admin"))
                  .createAt(createdAt)
                  .build();
            },
            username)
        .stream()
        .findFirst();
  }
}
