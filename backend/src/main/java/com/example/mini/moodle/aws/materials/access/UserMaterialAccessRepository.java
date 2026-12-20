package com.example.mini.moodle.aws.materials.access;

import java.util.List;
import java.util.UUID;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

/** Provides operations for saving and retrieving user-material-access. */
@Repository
public class UserMaterialAccessRepository {

  private static final String USER_ID = "user_id";
  private static final String MATERIAL_ID = "material_id";

  private final JdbcTemplate jdbcTemplate;

  public UserMaterialAccessRepository(JdbcTemplate jdbcTemplate) {
    this.jdbcTemplate = jdbcTemplate;
  }

  /**
   * Saves the specified user material access record.
   *
   * @param userMaterialAccess the user material access record to save
   */
  public void save(UserMaterialAccess userMaterialAccess) {
    jdbcTemplate.update(
        "INSERT INTO user_material_access (user_id, material_id) VALUES (?, ?)",
        userMaterialAccess.getUserId(),
        userMaterialAccess.getMaterialId());
  }

  /**
   * Finds all material access records for the specified user.
   *
   * @param userId the ID of the user
   * @return the material access records associated with the user
   */
  public List<UserMaterialAccess> findByUserId(UUID userId) {
    return jdbcTemplate
        .query(
            "SELECT user_id, material_id FROM user_material_access " + "WHERE user_id = ?",
            (resultSet, unused) ->
                UserMaterialAccess.builder()
                    .userId(resultSet.getObject(USER_ID, UUID.class))
                    .materialId(resultSet.getObject(MATERIAL_ID, UUID.class))
                    .build(),
            userId)
        .stream()
        .toList();
  }

  /**
   * Finds all material access records for the specified material.
   *
   * @param materialId the ID of the material
   * @return the material access records associated with the user
   */
  public List<UserMaterialAccess> findByMaterialId(UUID materialId) {
    return jdbcTemplate
        .query(
            "SELECT user_id, material_id FROM user_material_access " + "WHERE material_id = ?",
            (resultSet, unused) ->
                UserMaterialAccess.builder()
                    .userId(resultSet.getObject(USER_ID, UUID.class))
                    .materialId(resultSet.getObject(MATERIAL_ID, UUID.class))
                    .build(),
            materialId)
        .stream()
        .toList();
  }

  /**
   * Checks whether the specified user has access to the specified material.
   *
   * @param userId the UUID of the user
   * @param materialId the UUID of the material
   * @return {@code true} if the user has access to the material; {@code false} otherwise
   */
  public boolean hasAccess(UUID userId, UUID materialId) {
    String sql = "SELECT 1 FROM user_material_access WHERE user_id = ? AND material_id = ?";
    return !jdbcTemplate.queryForList(sql, userId, materialId).isEmpty();
  }

  /**
   * Retrieves all user material access records.
   *
   * @return a list of all user material access records
   */
  public List<UserMaterialAccess> findAll() {
    return jdbcTemplate
        .query(
            "SELECT user_id, material_id FROM user_material_access ",
            (resultSet, unused) -> {
              return UserMaterialAccess.builder()
                  .userId(resultSet.getObject(USER_ID, UUID.class))
                  .materialId(resultSet.getObject(MATERIAL_ID, UUID.class))
                  .build();
            })
        .stream()
        .toList();
  }

  /**
   * Deletes the specified user material access record.
   *
   * @param userMaterialAccess the user material access record to delete
   */
  public void delete(UserMaterialAccess userMaterialAccess) {
    jdbcTemplate.update(
        "DELETE FROM user_material_access WHERE user_id = ? AND material_id = ?",
        userMaterialAccess.getUserId(),
        userMaterialAccess.getMaterialId());
  }

  /** Deletes all user material access records. */
  public void deleteAll() {
    jdbcTemplate.update("DELETE FROM user_material_access");
  }
}
