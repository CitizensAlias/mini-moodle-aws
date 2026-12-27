package com.example.mini.moodle.aws.user.models;

import java.time.Instant;
import java.util.UUID;
import lombok.Builder;
import lombok.Data;

/** Represents a user of the application. */
@Data
@Builder
public class User {
  private UUID userId;
  private String username;
  private String password;
  private Boolean admin;
  private Instant createdAt;
}
