package com.example.mini.moodle.aws.materials.material;

import com.example.mini.moodle.aws.materials.models.ImageMaterial;
import com.example.mini.moodle.aws.materials.models.Material;
import com.example.mini.moodle.aws.materials.models.TextMaterial;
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
    validateMaterial(material);

    if (ObjectUtils.isEmpty(material.getMaterialId())) {
      return materialRepository.save(material);
    } else {
      materialRepository.update(material);
      return material.getMaterialId();
    }
  }

  /**
   * Saves the specified text material.
   *
   * @param textMaterial the text material to save
   * @return the UUID of the saved text material
   */
  public UUID saveText(TextMaterial textMaterial) {
    validateMaterial(textMaterial);

    if (ObjectUtils.isEmpty(textMaterial.getMaterialId())) {
      return materialRepository.saveText(textMaterial);
    } else {
      materialRepository.updateText(textMaterial);
      return textMaterial.getMaterialId();
    }
  }

  /**
   * Saves the specified text material.
   *
   * @param imageMaterial the image material to save
   * @return the UUID of the saved image material
   */
  public UUID saveImage(ImageMaterial imageMaterial) {
    validateMaterial(imageMaterial);

    if (ObjectUtils.isEmpty(imageMaterial.getMaterialId())) {
      return materialRepository.saveImage(imageMaterial);
    } else {
      materialRepository.updateImage(imageMaterial);
      return imageMaterial.getMaterialId();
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
   * Finds and returns all text materials associated with the given materials.
   *
   * @param materials the list of materials to search for
   * @return a list of matching text materials
   */
  public List<TextMaterial> findTextMaterialsByMaterials(List<Material> materials) {
    return materialRepository.findTextMaterialsByMaterials(materials);
  }

  /**
   * Finds and returns all image materials associated with the given materials.
   *
   * @param materials the list of materials to search for
   * @return a list of matching image materials
   */
  public List<ImageMaterial> findImageMaterialsByMaterials(List<Material> materials) {
    return materialRepository.findImageMaterialsByMaterials(materials);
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

  /**
   * Validates the supplied material and its required attributes.
   *
   * @param material the material to validate
   * @throws NullPointerException if {@code material} or any required attribute is {@code null}
   * @throws IllegalArgumentException if the material or any of its attributes is invalid
   */
  private void validateMaterial(Material material) {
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
  }
}
