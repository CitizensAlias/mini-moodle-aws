package com.example.mini.moodle.aws.materials.dto.transformer;

import com.example.mini.moodle.aws.materials.dto.response.MaterialResponse;
import com.example.mini.moodle.aws.materials.models.ImageMaterial;

/** Transforms {@link ImageMaterial} instances into {@link MaterialResponse} objects. */
public class ImageMaterialResponseTransformer {

  private ImageMaterialResponseTransformer() {}

  /**
   * Transforms the supplied image material into a material response.
   *
   * @param material the image material to transform
   * @return the resulting material response
   */
  public static MaterialResponse transform(ImageMaterial material) {
    return new MaterialResponse(
        material.getMaterialId(),
        material.getType().name(),
        material.getDisplayName(),
        material.getDescription(),
        material.getS3ObjectKey(),
        material.getCreatedAt());
  }
}
