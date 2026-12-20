package com.example.mini.moodle.aws.materials.dto.transformer;

import com.example.mini.moodle.aws.materials.dto.response.MaterialResponse;
import com.example.mini.moodle.aws.materials.models.TextMaterial;

/** Transforms {@link TextMaterial} instances into {@link MaterialResponse} objects. */
public class TextMaterialResponseTransformer {

  private TextMaterialResponseTransformer() {}

  /**
   * Transforms the supplied text material into a material response.
   *
   * @param material the text material to transform
   * @return the resulting material response
   */
  public static MaterialResponse transform(TextMaterial material) {
    return new MaterialResponse(
        material.getMaterialId(),
        material.getType().name(),
        material.getDisplayName(),
        material.getDescription(),
        material.getContent(),
        material.getCreatedAt());
  }
}
