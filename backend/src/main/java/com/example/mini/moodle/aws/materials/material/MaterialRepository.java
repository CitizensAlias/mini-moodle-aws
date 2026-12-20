package com.example.mini.moodle.aws.materials.material;

import com.example.mini.moodle.aws.materials.models.ImageMaterial;
import com.example.mini.moodle.aws.materials.models.Material;
import com.example.mini.moodle.aws.materials.models.MaterialType;
import com.example.mini.moodle.aws.materials.models.TextMaterial;
import java.sql.Timestamp;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import org.springframework.beans.BeanUtils;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

/** Provides operations for saving and retrieving materials. */
@Repository
public class MaterialRepository {

  private static final String MATERIAL_ID = "material_id";
  private static final String MATERIAL_TEXT_ID = "text_id";
  private static final String MATERIAL_IMAGE_ID = "image_id";
  private static final String MATERIAL_TYPE = "type";
  private static final String MATERIAL_DISPLAY_NAME = "display_name";
  private static final String MATERIAL_DESCRIPTION = "description";
  private static final String MATERIAL_CREATED_AT = "created_at";
  private static final String MATERIAL_CONTENT = "content";
  private static final String MATERIAL_S3_OBJECT_KEY = "s3_object_key";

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
    return jdbcTemplate.queryForObject(
        "INSERT INTO materials (type, display_name, description, created_at) "
            + "VALUES (?, ?, ?, ?) RETURNING material_id",
        (rs, unused) -> rs.getObject(MATERIAL_ID, UUID.class),
        material.getType().name(),
        material.getDisplayName(),
        material.getDescription(),
        Timestamp.from(material.getCreatedAt()));
  }

  /**
   * Saves the provided text material and returns its unique identifier.
   *
   * @param textMaterial the text material to save
   * @return the UUID of the saved text material
   */
  public UUID saveText(TextMaterial textMaterial) {
    UUID materialId = save(textMaterial);
    jdbcTemplate.update(
        "INSERT INTO text_materials (text_id, content) VALUES (?, ?)",
        materialId,
        textMaterial.getContent());

    return materialId;
  }

  /**
   * Saves the provided image material and returns its unique identifier.
   *
   * @param imageMaterial the image material to save
   * @return the UUID of the saved image material
   */
  public UUID saveImage(ImageMaterial imageMaterial) {
    UUID materialId = save(imageMaterial);
    jdbcTemplate.update(
        "INSERT INTO image_materials (image_id, s3_object_key) VALUES (?, ?)",
        materialId,
        imageMaterial.getS3ObjectKey());

    return materialId;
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
   * Updates the provided text material.
   *
   * @param textMaterial the text material to update
   */
  public void updateText(TextMaterial textMaterial) {
    update(textMaterial);
    jdbcTemplate.update(
        "UPDATE text_materials SET content = ? WHERE text_id = ?",
        textMaterial.getContent(),
        textMaterial.getMaterialId());
  }

  /**
   * Updates the provided image material.
   *
   * @param imageMaterial the image material to update
   */
  public void updateImage(ImageMaterial imageMaterial) {
    update(imageMaterial);
    jdbcTemplate.update(
        "UPDATE image_materials SET s3_object_key = ? WHERE image_id = ?",
        imageMaterial.getS3ObjectKey(),
        imageMaterial.getMaterialId());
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
   * Finds and returns all text materials associated with the given materials.
   *
   * @param materials the list of materials to search for
   * @return a list of matching text materials
   */
  public List<TextMaterial> findTextMaterialsByMaterials(List<Material> materials) {
    Map<UUID, String> result =
        jdbcTemplate.query(
            "SELECT text_id, content FROM text_materials",
            resultSet -> {
              Map<UUID, String> map = new HashMap<>();

              while (resultSet.next()) {
                map.put(
                    UUID.fromString(resultSet.getString(MATERIAL_TEXT_ID)),
                    resultSet.getString(MATERIAL_CONTENT));
              }

              return map;
            });

    return materials.stream()
        .map(parent -> {
          TextMaterial child = new TextMaterial();
          BeanUtils.copyProperties(parent, child);
          child.setContent(result.get(child.getMaterialId()));
          return child;
        })
        .toList();
  }

  /**
   * Finds and returns all image materials associated with the given materials.
   *
   * @param materials the list of materials to search for
   * @return a list of matching image materials
   */
  public List<ImageMaterial> findImageMaterialsByMaterials(List<Material> materials) {
    Map<UUID, String> result =
        jdbcTemplate.query(
            "SELECT image_id, s3_object_key FROM image_materials",
            resultSet -> {
              Map<UUID, String> map = new HashMap<>();

              while (resultSet.next()) {
                map.put(
                    UUID.fromString(resultSet.getString(MATERIAL_IMAGE_ID)),
                    resultSet.getString(MATERIAL_S3_OBJECT_KEY));
              }

              return map;
            });

    return materials.stream()
        .map(parent -> {
          ImageMaterial child = new ImageMaterial();
          BeanUtils.copyProperties(parent, child);
          child.setS3ObjectKey(result.get(child.getMaterialId()));
          return child;
        })
        .toList();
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
    if (material.getType().equals(MaterialType.TEXT)) {
      jdbcTemplate.update("DELETE FROM text_materials WHERE text_id = ?", material.getMaterialId());
    } else {
      jdbcTemplate.update(
          "DELETE FROM image_materials WHERE image_id = ?", material.getMaterialId());
    }
    jdbcTemplate.update("DELETE FROM materials WHERE material_id = ?", material.getMaterialId());
  }

  /** Deletes all materials. */
  public void deleteAll() {
    jdbcTemplate.update("DELETE FROM text_materials");
    jdbcTemplate.update("DELETE FROM image_materials");
    jdbcTemplate.update("DELETE FROM materials");
  }
}
