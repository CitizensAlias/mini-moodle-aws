package com.example.mini.moodle.aws.materials.models;

import java.time.Instant;
import java.util.UUID;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.SuperBuilder;

/** Represents a material. */
@Data
@NoArgsConstructor
@SuperBuilder
public class Material {

  private UUID materialId;
  private MaterialType type;
  private String displayName;
  private String description;
  private Instant createdAt;
}
