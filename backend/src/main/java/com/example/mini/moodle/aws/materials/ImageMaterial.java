package com.example.mini.moodle.aws.materials;

import com.example.mini.moodle.aws.materials.material.Material;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.SuperBuilder;

/** Represents an image material. */
@Data
@EqualsAndHashCode(callSuper = true)
@SuperBuilder
public class ImageMaterial extends Material {

  private String s3ObjectKey;
}
