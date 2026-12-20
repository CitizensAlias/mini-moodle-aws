package com.example.mini.moodle.aws.materials.models;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.SuperBuilder;

/** Represents an image material. */
@Data
@EqualsAndHashCode(callSuper = true)
@SuperBuilder
@NoArgsConstructor
public class ImageMaterial extends Material {

  private String s3ObjectKey;
}
