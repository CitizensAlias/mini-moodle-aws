package com.example.mini.moodle.aws.materials.dto.response;

import com.example.mini.moodle.aws.dto.ApiResponse;
import java.time.Instant;
import java.util.UUID;

/** Response with material data. */
public record MaterialResponse(
    UUID materialId,
    String materialType,
    String displayName,
    String description,
    String content,
    Instant createdAt)
    implements ApiResponse {}
