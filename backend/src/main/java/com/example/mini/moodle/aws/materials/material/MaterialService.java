package com.example.mini.moodle.aws.materials.material;

import jakarta.validation.ValidationException;
import java.time.Instant;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.util.ObjectUtils;

/** Provides operations for saving, deleting, and finding materials. */
@Service
public class MaterialService {

  private final MaterialRepository materialRepository;

  public MaterialService(MaterialRepository materialRepository) {
    this.materialRepository = materialRepository;
  }

  /**
   * Saves the specified material.
   *
   * @param material the material to save
   * @return the UUID of the saved material
   */
  public UUID save(Material material) {
    Objects.requireNonNull(material, "Material can not be null");

    if (ObjectUtils.isEmpty(material.getDisplayName())) {
      throw new ValidationException("Material must have a display name");
    }

    if (ObjectUtils.isEmpty(material.getType())) {
      throw new ValidationException("Material must have a type");
    }

    if (material.getCreatedAt() == null) {
      material.setCreatedAt(Instant.now());
    }

    if (ObjectUtils.isEmpty(material.getMaterialId())) {
      return materialRepository.save(material);
    } else {
      materialRepository.update(material);
      return material.getMaterialId();
    }
  }

  /**
   * Finds a material by their material ID.
   *
   * @param materialId the ID of the material to find
   * @return an {@link Optional} containing the material if one is found, or empty otherwise
   */
  public Optional<Material> findByMaterialId(UUID materialId) {
    if (ObjectUtils.isEmpty(materialId)) {
      return Optional.empty();
    }
    return materialRepository.findByMaterialId(materialId);
  }

  /**
   * Retrieves all materials.
   *
   * @return a list containing all materials; may be empty if none are found
   */
  public List<Material> findAll() {
    return materialRepository.findAll();
  }

  /**
   * Deletes the specified material.
   *
   * @param material the material to delete
   * @return {@code true} if the material was deleted; {@code false} otherwise
   */
  public boolean delete(Material material) {
    Objects.requireNonNull(material, "Material can not be null");
    Objects.requireNonNull(material.getMaterialId(), "Material can not be null");

    if (findByMaterialId(material.getMaterialId()).isEmpty()) {
      return false;
    }

    materialRepository.delete(material);
    return true;
  }

  /** Deletes all materials. */
  public void deleteAll() {
    materialRepository.deleteAll();
  }
}
