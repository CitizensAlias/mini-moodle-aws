package com.example.mini.moodle.aws.user;

import com.example.mini.moodle.aws.user.models.User;
import java.sql.Timestamp;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

/** Provides operations for saving and retrieving users. */
@Repository
public class UserRepository {

  private static final String USER_ID = "user_id";
  private static final String USER_NAME = "user_name";
  private static final String USER_PASSWORD = "password_hash";
  private static final String USER_CREATED_AT = "created_at";
  private static final String USER_IS_ADMIN = "is_admin";

  private final JdbcTemplate jdbcTemplate;

  public UserRepository(JdbcTemplate jdbcTemplate) {
    this.jdbcTemplate = jdbcTemplate;
  }

  /**
   * Saves the specified user.
   *
   * @param user the user to save
   * @return the UUID of the saved user
   */
  public UUID save(User user) {
    return jdbcTemplate.queryForObject(
        "INSERT INTO users (user_name, password_hash, is_admin, created_at)"
            + " VALUES (?, ?, ?, ?) RETURNING user_id",
        (rs, unused) -> rs.getObject(USER_ID, UUID.class),
        user.getUsername(),
        user.getPassword(),
        user.getAdmin(),
        Timestamp.from(user.getCreatedAt()));
  }

  /**
   * Updates the specified user.
   *
   * @param user the user to update
   */
  public void update(User user) {
    jdbcTemplate.update(
        "UPDATE users SET user_name = ?, password_hash = ?, "
            + "is_admin = ?, created_at = ? WHERE user_id = ?",
        user.getUsername(),
        user.getPassword(),
        user.getAdmin(),
        Timestamp.from(user.getCreatedAt()),
        user.getUserId());
  }

  /**
   * Finds a user by username.
   *
   * @param username the username to search for
   * @return an {@code Optional} containing the matching user, or empty if none is found
   */
  public Optional<User> findByUsername(String username) {
    return jdbcTemplate
        .query(
            "SELECT user_id, user_name, password_hash, is_admin, created_at FROM users "
                + "WHERE user_name = ?",
            (resultSet, unused) -> {
              Instant createdAt =
                  resultSet.getObject(USER_CREATED_AT, OffsetDateTime.class).toInstant();

              return User.builder()
                  .userId(resultSet.getObject(USER_ID, UUID.class))
                  .username(resultSet.getString(USER_NAME))
                  .password(resultSet.getString(USER_PASSWORD))
                  .admin(resultSet.getBoolean(USER_IS_ADMIN))
                  .createdAt(createdAt)
                  .build();
            },
            username)
        .stream()
        .findFirst();
  }

  /**
   * Finds a user by their user ID.
   *
   * @param userId the ID of the user to find
   * @return an {@link Optional} containing the user if one is found, or empty otherwise
   */
  public Optional<User> findByUserId(UUID userId) {
    return jdbcTemplate
        .query(
            "SELECT user_id, user_name, password_hash, is_admin, created_at FROM users "
                + "WHERE user_id = ?",
            (resultSet, unused) -> {
              Instant createdAt =
                  resultSet.getObject(USER_CREATED_AT, OffsetDateTime.class).toInstant();

              return User.builder()
                  .userId(resultSet.getObject(USER_ID, UUID.class))
                  .username(resultSet.getString(USER_NAME))
                  .password(resultSet.getString(USER_PASSWORD))
                  .admin(resultSet.getBoolean(USER_IS_ADMIN))
                  .createdAt(createdAt)
                  .build();
            },
            userId)
        .stream()
        .findFirst();
  }

  /**
   * Retrieves all users.
   *
   * @return a list containing all users; may be empty if none are found
   */
  public List<User> findAll() {
    return jdbcTemplate
        .query(
            "SELECT user_id, user_name, password_hash, is_admin, created_at FROM users ",
            (resultSet, unused) -> {
              Instant createdAt =
                  resultSet.getObject(USER_CREATED_AT, OffsetDateTime.class).toInstant();

              return User.builder()
                  .userId(resultSet.getObject(USER_ID, UUID.class))
                  .username(resultSet.getString(USER_NAME))
                  .password(resultSet.getString(USER_PASSWORD))
                  .admin(resultSet.getBoolean(USER_IS_ADMIN))
                  .createdAt(createdAt)
                  .build();
            })
        .stream()
        .toList();
  }

  /**
   * Deletes the specified user.
   *
   * @param user the user to delete
   */
  public void delete(User user) {
    jdbcTemplate.update("DELETE FROM users WHERE user_id = ?", user.getUserId());
  }

  /** Deletes all users. */
  public void deleteAll() {
    jdbcTemplate.update("DELETE FROM users");
  }
}
