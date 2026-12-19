package com.example.mini.moodle.aws.materials.material;

import com.example.mini.moodle.aws.materials.MaterialType;
import java.sql.PreparedStatement;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

/** Provides operations for saving and retrieving materials. */
@Repository
public class MaterialRepository {

  private static final String MATERIAL_ID = "material_id";
  private static final String MATERIAL_TYPE = "type";
  private static final String MATERIAL_DISPLAY_NAME = "display_name";
  private static final String MATERIAL_DESCRIPTION = "description";
  private static final String MATERIAL_CREATED_AT = "created_at";

  private final JdbcTemplate jdbcTemplate;

  public MaterialRepository(JdbcTemplate jdbcTemplate) {
    this.jdbcTemplate = jdbcTemplate;
  }

  /**
   * Saves the specified material.
   *
   * @param material the material to save
   * @return the UUID of the saved material
   */
  public UUID save(Material material) {
    KeyHolder keyHolder = new GeneratedKeyHolder();

    jdbcTemplate.update(
        connection -> {
          PreparedStatement preparedStatement =
              connection.prepareStatement(
                  "INSERT INTO materials (type, display_name, description, created_at) VALUES (?, ?, ?, ?)",
                  Statement.RETURN_GENERATED_KEYS);
          preparedStatement.setString(1, material.getType().name());
          preparedStatement.setString(2, material.getDisplayName());
          preparedStatement.setString(3, material.getDescription());
          preparedStatement.setTimestamp(4, Timestamp.from(material.getCreatedAt()));
          return preparedStatement;
        },
        keyHolder);

    Map<String, Object> keys = keyHolder.getKeys();
    Objects.requireNonNull(keys);
    return (UUID) keys.get(MATERIAL_ID);
  }

  /**
   * Updates the specified material.
   *
   * @param material the material to update
   */
  public void update(Material material) {
    jdbcTemplate.update(
        "UPDATE materials SET type = ?, display_name = ?, "
            + "description = ?, created_at = ? WHERE material_id = ?",
        material.getType().name(),
        material.getDisplayName(),
        material.getDescription(),
        Timestamp.from(material.getCreatedAt()),
        material.getMaterialId());
  }

  /**
   * Finds a material by its unique identifier.
   *
   * @param materialId the UUID of the material to find
   * @return an {@link Optional} containing the material if found, or empty if no material exists
   *     with the specified identifier
   */
  public Optional<Material> findByMaterialId(UUID materialId) {
    return jdbcTemplate
        .query(
            "SELECT material_id, type, display_name, description, created_at FROM materials "
                + "WHERE material_id = ?",
            (resultSet, unused) -> {
              Instant createdAt =
                  resultSet.getObject(MATERIAL_CREATED_AT, OffsetDateTime.class).toInstant();

              return (Material)
                  Material.builder()
                      .materialId(resultSet.getObject(MATERIAL_ID, UUID.class))
                      .type(MaterialType.valueOf(resultSet.getString(MATERIAL_TYPE)))
                      .displayName(resultSet.getString(MATERIAL_DISPLAY_NAME))
                      .description(resultSet.getString(MATERIAL_DESCRIPTION))
                      .createdAt(createdAt)
                      .build();
            },
            materialId)
        .stream()
        .findFirst();
  }

  /**
   * Retrieves all materials.
   *
   * @return a list of all materials, or an empty list if no materials are found
   */
  public List<Material> findAll() {
    return jdbcTemplate
        .query(
            "SELECT material_id, type, display_name, description, created_at FROM materials",
            (resultSet, unused) -> {
              Instant createdAt =
                  resultSet.getObject(MATERIAL_CREATED_AT, OffsetDateTime.class).toInstant();

              return (Material)
                  Material.builder()
                      .materialId(resultSet.getObject(MATERIAL_ID, UUID.class))
                      .type(MaterialType.valueOf(resultSet.getString(MATERIAL_TYPE)))
                      .displayName(resultSet.getString(MATERIAL_DISPLAY_NAME))
                      .description(resultSet.getString(MATERIAL_DESCRIPTION))
                      .createdAt(createdAt)
                      .build();
            })
        .stream()
        .toList();
  }

  /**
   * Deletes the specified material.
   *
   * @param material the material to delete
   */
  public void delete(Material material) {
    jdbcTemplate.update("DELETE FROM materials WHERE material_id = ?", material.getMaterialId());
  }

  /** Deletes all materials. */
  public void deleteAll() {
    jdbcTemplate.update("DELETE FROM materials");
  }
}
