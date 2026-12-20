package com.example.mini.moodle.aws.materials.access;

import java.util.UUID;
import lombok.Builder;
import lombok.Data;

/** Represents a user's access to a material. */
@Data
@Builder
public class UserMaterialAccess {

  private UUID userId;
  private UUID materialId;
}
