package com.example.mini.moodle.aws.materials.material.dto.response;

import com.example.mini.moodle.aws.dto.ApiResponse;
import java.time.Instant;
import java.util.UUID;

/** Response with material data. */
public record MaterialResponse(
    UUID materialId, String type, String displayName, String description, Instant createdAt)
    implements ApiResponse {}
