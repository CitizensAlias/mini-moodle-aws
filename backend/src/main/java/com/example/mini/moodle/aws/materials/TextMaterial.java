package com.example.mini.moodle.aws.materials;

import com.example.mini.moodle.aws.materials.material.Material;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.SuperBuilder;

/** Represents a text material. */
@Data
@EqualsAndHashCode(callSuper = true)
@SuperBuilder
public class TextMaterial extends Material {

  private String content;
}
